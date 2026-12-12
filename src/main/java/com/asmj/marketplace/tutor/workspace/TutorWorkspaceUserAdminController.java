package com.asmj.marketplace.tutor.workspace;

import com.asmj.marketplace.audit.AuditService;
import com.asmj.marketplace.model.Role;
import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.repository.UserAccountRepository;
import com.asmj.marketplace.tutor.TutorStudentProfileRepository;
import java.security.Principal;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Education-only account administration. Marketplace roles cannot be assigned here. */
@Controller
@RequestMapping("/admin/tutor-workspace/users")
public class TutorWorkspaceUserAdminController {
    private static final List<Role> EDUCATION_ROLES = List.of(Role.ROLE_TEACHER, Role.ROLE_PARENT, Role.ROLE_STUDENT);
    private final UserAccountRepository users;
    private final PasswordEncoder passwords;
    private final AuditService audit;
    private final TutorStudentProfileRepository studentProfiles;

    public TutorWorkspaceUserAdminController(UserAccountRepository users, PasswordEncoder passwords, AuditService audit, TutorStudentProfileRepository studentProfiles) {
        this.users = users; this.passwords = passwords; this.audit = audit; this.studentProfiles = studentProfiles;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue="ALL") String role, @RequestParam(defaultValue="") String q, Principal principal, Model model) {
        List<UserRow> accountRows = users.findAllByOrderByCreatedAtDesc().stream()
            .filter(u -> u.getRole() != null && (EDUCATION_ROLES.contains(u.getRole()) || u.getRole()==Role.ROLE_CUSTOMER))
            .filter(u -> matchesFilter(u, role))
            .filter(u -> !StringUtils.hasText(q) || contains(u.getFullName(),q) || contains(u.getEmail(),q))
            .map(u -> toUserRow(u, principal))
            .toList();
        model.addAttribute("accountRows", accountRows); model.addAttribute("selectedRole", role); model.addAttribute("query", q);
        return "tutor-workspace/admin-users";
    }

    private boolean matchesFilter(UserAccount user, String requestedRole) {
        if (!StringUtils.hasText(requestedRole) || "ALL".equalsIgnoreCase(requestedRole)) return true;
        String normalized = requestedRole.startsWith("ROLE_") ? requestedRole : "ROLE_" + requestedRole;
        if ("ROLE_PARENT".equalsIgnoreCase(normalized) && user.getRole() == Role.ROLE_CUSTOMER) {
            return !studentProfiles.findByGuardianUserIdOrderByCreatedAtDesc(user.getId()).isEmpty();
        }
        return user.getRole().name().equalsIgnoreCase(normalized);
    }

    private UserRow toUserRow(UserAccount user, Principal principal) {
        boolean legacyCustomer = user.getRole() == Role.ROLE_CUSTOMER;
        boolean hasLearners = legacyCustomer && !studentProfiles.findByGuardianUserIdOrderByCreatedAtDesc(user.getId()).isEmpty();
        String displayRole = switch (user.getRole()) {
            case ROLE_TEACHER -> "Teacher";
            case ROLE_PARENT -> "Parent";
            case ROLE_STUDENT -> "Student";
            case ROLE_CUSTOMER -> hasLearners ? "Parent (legacy account)" : "Legacy customer — review role";
            default -> user.getRole().name();
        };
        boolean protectedRole = user.getRole() == Role.ROLE_ADMIN || user.getRole() == Role.ROLE_SUPER_ADMIN;
        boolean isCurrentUser = principal != null && user.getEmail() != null && user.getEmail().equalsIgnoreCase(principal.getName());
        boolean roleChangeAllowed = !protectedRole && !isCurrentUser;
        return new UserRow(user, displayRole, legacyCustomer, hasLearners, roleChangeAllowed, isCurrentUser);
    }

    public static final class UserRow {
        private final UserAccount account; private final String displayRole;
        private final boolean legacyCustomer, hasLearners, roleChangeAllowed, currentUser;
        public UserRow(UserAccount account, String displayRole, boolean legacyCustomer, boolean hasLearners, boolean roleChangeAllowed, boolean currentUser) {
            this.account=account; this.displayRole=displayRole; this.legacyCustomer=legacyCustomer;
            this.hasLearners=hasLearners; this.roleChangeAllowed=roleChangeAllowed; this.currentUser=currentUser;
        }
        public UserAccount getAccount(){return account;} public String getDisplayRole(){return displayRole;}
        public boolean isLegacyCustomer(){return legacyCustomer;} public boolean isHasLearners(){return hasLearners;}
        public boolean isRoleChangeAllowed(){return roleChangeAllowed;} public boolean isCurrentUser(){return currentUser;}
        public String displayRole(){return displayRole;} public boolean legacyCustomer(){return legacyCustomer;}
        public boolean hasLearners(){return hasLearners;} public boolean roleChangeAllowed(){return roleChangeAllowed;}
    }

    @GetMapping("/new")
    public String createForm(Model model) { model.addAttribute("roles", EDUCATION_ROLES); return "tutor-workspace/admin-user-create"; }

    @PostMapping
    public String create(@RequestParam String fullName, @RequestParam String email, @RequestParam(required=false) String mobile,
                         @RequestParam String password, @RequestParam String confirmPassword, @RequestParam String role,
                         Principal principal, RedirectAttributes flash) {
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (!StringUtils.hasText(fullName) || !normalizedEmail.matches("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$".toLowerCase(Locale.ROOT))) {
            flash.addFlashAttribute("errorMessage", "Enter a valid name and email address."); return "redirect:/admin/tutor-workspace/users/new";
        }
        if (password == null || password.length()<10 || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72 || !password.equals(confirmPassword)) {
            flash.addFlashAttribute("errorMessage", "Use a password of at least 10 characters (maximum 72 UTF-8 bytes) and confirm it correctly."); return "redirect:/admin/tutor-workspace/users/new";
        }
        Role assigned;
        try { assigned = Role.valueOf("ROLE_" + role.trim().toUpperCase(Locale.ROOT).replace("ROLE_", "")); }
        catch (Exception ex) { flash.addFlashAttribute("errorMessage", "Select a valid education role."); return "redirect:/admin/tutor-workspace/users/new"; }
        if (!EDUCATION_ROLES.contains(assigned)) { flash.addFlashAttribute("errorMessage", "Only Teacher, Parent and Student roles can be created here."); return "redirect:/admin/tutor-workspace/users/new"; }
        if (users.existsByEmailIgnoreCase(normalizedEmail)) { flash.addFlashAttribute("errorMessage", "An account with this email already exists."); return "redirect:/admin/tutor-workspace/users/new"; }
        UserAccount account = new UserAccount(); account.setFullName(fullName.trim()); account.setEmail(normalizedEmail);
        account.setMobile(mobile == null ? "" : mobile.trim()); account.setPassword(passwords.encode(password)); account.setRole(assigned); account.setEnabled(true);
        try {
            UserAccount saved=users.save(account);
            audit.record(principal.getName(), "ADMIN", "TUTOR_WORKSPACE_USER_CREATED", "USER_ACCOUNT", saved.getId(), "Created " + assigned.name() + " for " + normalizedEmail);
            flash.addFlashAttribute("successMessage", "Education account created. Share its temporary password securely.");
            return "redirect:/admin/tutor-workspace/users";
        } catch (DuplicateKeyException ex) { flash.addFlashAttribute("errorMessage", "An account with this email already exists."); return "redirect:/admin/tutor-workspace/users/new"; }
    }

    @PostMapping("/{id}/role")
    public String changeRole(@PathVariable String id, @RequestParam String role, Principal principal, RedirectAttributes flash) {
        UserAccount target=users.findById(id).orElse(null);
        if (target==null || target.getRole()==Role.ROLE_ADMIN || target.getRole()==Role.ROLE_SUPER_ADMIN
                || (target.getEmail()!=null && target.getEmail().equalsIgnoreCase(principal.getName()))) {
            flash.addFlashAttribute("errorMessage", "This account cannot be changed from the education user manager."); return "redirect:/admin/tutor-workspace/users";
        }
        Role next;
        try { next=Role.valueOf("ROLE_"+role.trim().toUpperCase(Locale.ROOT).replace("ROLE_", "")); }
        catch(Exception ex) { flash.addFlashAttribute("errorMessage", "Select a valid education role."); return "redirect:/admin/tutor-workspace/users"; }
        if (!EDUCATION_ROLES.contains(next)) { flash.addFlashAttribute("errorMessage", "Only Teacher, Parent and Student roles are allowed."); return "redirect:/admin/tutor-workspace/users"; }
        if (next != Role.ROLE_PARENT && !studentProfiles.findByGuardianUserIdOrderByCreatedAtDesc(target.getId()).isEmpty()) {
            flash.addFlashAttribute("errorMessage", "This account manages learner profiles. Transfer or close those profiles before changing it from Parent.");
            return "redirect:/admin/tutor-workspace/users";
        }
        Role previous=target.getRole(); target.setRole(next); users.save(target);
        audit.record(principal.getName(), "ADMIN", "TUTOR_WORKSPACE_ROLE_CHANGED", "USER_ACCOUNT", id, previous+" -> "+next);
        flash.addFlashAttribute("successMessage", "Account role updated."); return "redirect:/admin/tutor-workspace/users";
    }

    @PostMapping("/{id}/enabled")
    public String changeEnabled(@PathVariable String id, @RequestParam boolean enabled, Principal principal, RedirectAttributes flash) {
        UserAccount target=users.findById(id).orElse(null);
        if (target==null || target.getRole()==Role.ROLE_ADMIN || target.getRole()==Role.ROLE_SUPER_ADMIN || (target.getEmail()!=null && target.getEmail().equalsIgnoreCase(principal.getName()))) {
            flash.addFlashAttribute("errorMessage", "This account cannot be changed here."); return "redirect:/admin/tutor-workspace/users";
        }
        target.setEnabled(enabled); users.save(target);
        audit.record(principal.getName(), "ADMIN", enabled?"TUTOR_WORKSPACE_USER_ENABLED":"TUTOR_WORKSPACE_USER_DISABLED", "USER_ACCOUNT", id, "Account enabled="+enabled);
        flash.addFlashAttribute("successMessage", enabled?"Account activated.":"Account deactivated."); return "redirect:/admin/tutor-workspace/users";
    }
    private boolean contains(String value,String q){return value!=null && value.toLowerCase(Locale.ROOT).contains(q.toLowerCase(Locale.ROOT));}
}
