package com.asmj.marketplace.tutor.workspace;

import com.asmj.marketplace.model.Role;
import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.repository.UserAccountRepository;
import com.asmj.marketplace.tutor.TutorProfile;
import com.asmj.marketplace.tutor.TutorProfileRepository;
import com.asmj.marketplace.tutor.TutorStudentProfileRepository;
import com.asmj.marketplace.tutor.TutorClassSessionRepository;
import com.asmj.marketplace.tutor.TutorLearningTaskRepository;
import com.asmj.marketplace.tutor.TutorMonthlyBillRepository;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Role-aware education dashboard router. Legacy CUSTOMER accounts remain supported. */
@Controller
public class TutorWorkspaceDashboardController {
    private final UserAccountRepository users;
    private final TutorProfileRepository tutors;
    private final TutorStudentProfileRepository students;
    private final TutorClassSessionRepository sessions;
    private final TutorLearningTaskRepository tasks;
    private final TutorMonthlyBillRepository bills;

    public TutorWorkspaceDashboardController(UserAccountRepository users, TutorProfileRepository tutors,
            TutorStudentProfileRepository students, TutorClassSessionRepository sessions,
            TutorLearningTaskRepository tasks, TutorMonthlyBillRepository bills) {
        this.users = users; this.tutors = tutors; this.students = students;
        this.sessions = sessions; this.tasks = tasks; this.bills = bills;
    }

    @GetMapping("/tutor-workspace/dashboard")
    public String dashboard(Principal principal, Model model) {
        UserAccount account = users.findByEmailIgnoreCase(principal.getName()).orElseThrow();
        model.addAttribute("displayName", account.getFullName());
        model.addAttribute("accountEmail", account.getEmail());

        if (account.getRole() == Role.ROLE_ADMIN || account.getRole() == Role.ROLE_SUPER_ADMIN) {
            model.addAttribute("totalTeachers", tutors.count());
            model.addAttribute("totalParents", users.countByRole(Role.ROLE_PARENT) + users.countByRole(Role.ROLE_CUSTOMER));
            model.addAttribute("totalStudents", students.count());
            model.addAttribute("totalSessions", sessions.count());
            model.addAttribute("pendingTeacherApplications", tutors.findTop300ByOrderByUpdatedAtDesc().stream()
                    .filter(t -> !"APPROVED".equalsIgnoreCase(t.getApplicationStatus())).count());
            return "tutor-workspace/dashboard-admin";
        }

        if (account.getRole() == Role.ROLE_STUDENT) {
            model.addAttribute("workspaceRole", "Student");
            return "tutor-workspace/dashboard-student";
        }

        TutorProfile tutor = tutors.findByUserId(account.getId()).orElse(null);
        if (account.getRole() == Role.ROLE_TEACHER || tutor != null) {
            model.addAttribute("workspaceRole", "Teacher");
            model.addAttribute("teacherProfile", tutor);
            model.addAttribute("teacherApplicationStatus", tutor == null ? "NOT_STARTED" : tutor.getApplicationStatus());
            model.addAttribute("classCount", sessions.findByParentUserIdOrTutorUserIdOrderByStartsAtDesc("", account.getId()).size());
            model.addAttribute("taskCount", tasks.findByParentUserIdOrTutorUserIdOrderByCreatedAtDesc("", account.getId()).size());
            model.addAttribute("billCount", bills.findByTutorUserIdOrderByBillingPeriodDesc(account.getId()).size());
            return "tutor-workspace/dashboard-teacher";
        }

        // Existing ROLE_CUSTOMER accounts are treated as parent accounts until the user explicitly
        // opts into a new role. This avoids a destructive or ambiguous migration of legacy accounts.
        model.addAttribute("workspaceRole", "Parent");
        model.addAttribute("children", students.findByGuardianUserIdOrderByCreatedAtDesc(account.getId()));
        model.addAttribute("classCount", sessions.findByParentUserIdOrTutorUserIdOrderByStartsAtDesc(account.getId(), "").size());
        model.addAttribute("taskCount", tasks.findByParentUserIdOrTutorUserIdOrderByCreatedAtDesc(account.getId(), "").size());
        model.addAttribute("billCount", bills.findByParentUserIdOrderByBillingPeriodDesc(account.getId()).size());
        return "tutor-workspace/dashboard-parent";
    }
}
