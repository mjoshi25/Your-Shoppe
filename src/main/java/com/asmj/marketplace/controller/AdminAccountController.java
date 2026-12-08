package com.asmj.marketplace.controller;

import com.asmj.marketplace.audit.AuditService;
import com.asmj.marketplace.model.Role;
import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.repository.UserAccountRepository;
import java.security.Principal;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/accounts")
public class AdminAccountController {
    private final UserAccountRepository users;
    private final AuditService audit;

    public AdminAccountController(UserAccountRepository users, AuditService audit) {
        this.users = users;
        this.audit = audit;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "ALL") String role,
                       @RequestParam(defaultValue = "ALL") String status,
                       @RequestParam(defaultValue = "") String q,
                       Model model) {
        List<UserAccount> all = users.findAllByOrderByCreatedAtDesc();
        List<UserAccount> filtered = all.stream()
                .filter(u -> u.getRole() != Role.ROLE_ADMIN)
                .filter(u -> "ALL".equalsIgnoreCase(role) || (u.getRole() != null && u.getRole().name().equalsIgnoreCase(role.startsWith("ROLE_") ? role : "ROLE_" + role)))
                .filter(u -> "ALL".equalsIgnoreCase(status) || ("ACTIVE".equalsIgnoreCase(status) == u.isEnabled()))
                .filter(u -> q == null || q.isBlank() || contains(u.getFullName(), q) || contains(u.getEmail(), q) || contains(u.getMobile(), q))
                .toList();
        model.addAttribute("accounts", filtered);
        model.addAttribute("totalCount", all.stream().filter(u -> u.getRole() != Role.ROLE_ADMIN).count());
        model.addAttribute("customerCount", all.stream().filter(u -> u.getRole() == Role.ROLE_CUSTOMER).count());
        model.addAttribute("vendorCount", all.stream().filter(u -> u.getRole() == Role.ROLE_VENDOR).count());
        model.addAttribute("selectedRole", role.toUpperCase(Locale.ROOT));
        model.addAttribute("selectedStatus", status.toUpperCase(Locale.ROOT));
        model.addAttribute("query", q == null ? "" : q);
        return "admin/accounts";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable String id, Model model, RedirectAttributes redirect) {
        UserAccount account = users.findById(id).orElse(null);
        if (account == null || account.getRole() == Role.ROLE_ADMIN) {
            redirect.addFlashAttribute("errorMessage", "Account not found.");
            return "redirect:/admin/accounts";
        }
        model.addAttribute("account", account);
        return "admin/account-detail";
    }

    @PostMapping("/{id}/enabled")
    public String updateEnabled(@PathVariable String id, @RequestParam boolean enabled,
                                @RequestParam(required = false) String reason,
                                Principal principal, RedirectAttributes redirect) {
        UserAccount account = users.findById(id).orElse(null);
        if (account == null || (account.getRole() != Role.ROLE_CUSTOMER && account.getRole() != Role.ROLE_DRIVER)) {
            redirect.addFlashAttribute("errorMessage", "Vendor access is managed through Manage Vendors. Only customer and driver account access can be changed here.");
            return "redirect:/admin/accounts";
        }
        if (reason == null || reason.isBlank()) {
            redirect.addFlashAttribute("errorMessage", "Please provide a reason for this account status change.");
            return "redirect:/admin/accounts/" + id;
        }
        account.setEnabled(enabled);
        users.save(account);
        String accountType = account.getRole() == Role.ROLE_DRIVER ? "DRIVER" : "CUSTOMER";
        audit.record(principal.getName(), "ADMIN", accountType + (enabled ? "_ACCOUNT_ENABLED" : "_ACCOUNT_DISABLED"),
                "USER_ACCOUNT", id, reason.trim());
        redirect.addFlashAttribute("successMessage", accountType.substring(0,1) + accountType.substring(1).toLowerCase(Locale.ROOT) + (enabled ? " account activated." : " account deactivated."));
        return "redirect:/admin/accounts/" + id;
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query.trim().toLowerCase(Locale.ROOT));
    }
}
