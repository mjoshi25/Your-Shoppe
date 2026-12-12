package com.asmj.marketplace.tutor.workspace;

import com.asmj.marketplace.model.Role;
import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.repository.UserAccountRepository;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Transitional role router into the existing, access-controlled Tutor Connect screens. */
@Controller
public class TutorWorkspaceDashboardController {
    private final UserAccountRepository users;

    public TutorWorkspaceDashboardController(UserAccountRepository users) {
        this.users = users;
    }

    @GetMapping("/tutor-workspace/dashboard")
    public String dashboard(Principal principal) {
        UserAccount account = users.findByEmailIgnoreCase(principal.getName()).orElseThrow();
        if (account.getRole() == Role.ROLE_ADMIN) {
            return "redirect:/admin/tutor-connect/settings";
        }
        if (account.getRole() == Role.ROLE_CUSTOMER) {
            return "redirect:/tutor-connect/classroom";
        }
        return "redirect:/tutor-workspace";
    }
}
