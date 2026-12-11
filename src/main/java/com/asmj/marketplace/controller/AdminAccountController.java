package com.asmj.marketplace.controller;

import com.asmj.marketplace.audit.AuditService;
import com.asmj.marketplace.model.Role;
import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.model.VendorProfile;
import com.asmj.marketplace.model.VendorStatus;
import com.asmj.marketplace.repository.VendorProfileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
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
    private final VendorProfileRepository vendorProfiles;
    private final PasswordEncoder passwordEncoder;
    private final String superAdminEmail;

    public AdminAccountController(UserAccountRepository users, AuditService audit,
                                  VendorProfileRepository vendorProfiles, PasswordEncoder passwordEncoder,
                                  @Value("${app.super-admin.email:${app.bootstrap-admin.email:}}") String superAdminEmail) {
        this.users = users;
        this.audit = audit;
        this.vendorProfiles = vendorProfiles;
        this.passwordEncoder = passwordEncoder;
        this.superAdminEmail = superAdminEmail == null ? "" : superAdminEmail.trim();
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "ALL") String role,
                       @RequestParam(defaultValue = "ALL") String status,
                       @RequestParam(defaultValue = "") String q,
                       Principal principal, Model model) {
        List<UserAccount> all = users.findAllByOrderByCreatedAtDesc();
        List<UserAccount> filtered = all.stream()
                .filter(u -> u.getRole() != Role.ROLE_ADMIN)
                .filter(u -> "ALL".equalsIgnoreCase(role) || (u.getRole() != null && u.getRole().name().equalsIgnoreCase(role.startsWith("ROLE_") ? role : "ROLE_" + role)))
                .filter(u -> "ALL".equalsIgnoreCase(status) || ("ACTIVE".equalsIgnoreCase(status) == u.isEnabled()))
                .filter(u -> q == null || q.isBlank() || contains(u.getFullName(), q) || contains(u.getEmail(), q) || contains(u.getMobile(), q))
                .toList();
        model.addAttribute("accounts", filtered);
        model.addAttribute("canCreateAdmin", isSuperAdmin(principal));
        model.addAttribute("totalCount", all.stream().filter(u -> u.getRole() != Role.ROLE_ADMIN).count());
        model.addAttribute("customerCount", all.stream().filter(u -> u.getRole() == Role.ROLE_CUSTOMER).count());
        model.addAttribute("vendorCount", all.stream().filter(u -> u.getRole() == Role.ROLE_VENDOR).count());
        model.addAttribute("selectedRole", role.toUpperCase(Locale.ROOT));
        model.addAttribute("selectedStatus", status.toUpperCase(Locale.ROOT));
        model.addAttribute("query", q == null ? "" : q);
        return "admin/accounts";
    }

    @GetMapping("/new")
    public String createForm(Principal principal, Model model) {
        model.addAttribute("canCreateAdmin", isSuperAdmin(principal));
        model.addAttribute("roles", isSuperAdmin(principal)
                ? List.of("CUSTOMER", "VENDOR", "DRIVER", "ADMIN")
                : List.of("CUSTOMER", "VENDOR", "DRIVER"));
        return "admin/account-create";
    }

    @PostMapping
    public String create(@RequestParam String fullName,
                         @RequestParam String email,
                         @RequestParam(required = false) String mobile,
                         @RequestParam String password,
                         @RequestParam String confirmPassword,
                         @RequestParam String role,
                         @RequestParam(required = false) String businessName,
                         @RequestParam(required = false) String addressLine,
                         @RequestParam(required = false) String city,
                         @RequestParam(required = false) String state,
                         @RequestParam(required = false) String pinCode,
                         Principal principal, RedirectAttributes redirect) {
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        String normalizedRole = role == null ? "" : role.trim().toUpperCase(Locale.ROOT);
        if (!StringUtils.hasText(fullName) || !normalizedEmail.matches("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$".toLowerCase(Locale.ROOT))) {
            redirect.addFlashAttribute("errorMessage", "Enter a valid name and email address.");
            return "redirect:/admin/accounts/new";
        }
        if (password == null || password.length() < 8 || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            redirect.addFlashAttribute("errorMessage", "Password must contain at least 8 characters and no more than 72 UTF-8 bytes.");
            return "redirect:/admin/accounts/new";
        }
        if (!password.equals(confirmPassword)) {
            redirect.addFlashAttribute("errorMessage", "Password and confirmation do not match.");
            return "redirect:/admin/accounts/new";
        }
        Role assignedRole;
        try { assignedRole = Role.valueOf("ROLE_" + normalizedRole); }
        catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("errorMessage", "Select a valid account role.");
            return "redirect:/admin/accounts/new";
        }
        if (assignedRole == Role.ROLE_ADMIN && !isSuperAdmin(principal)) {
            redirect.addFlashAttribute("errorMessage", "Only the configured super-admin can create Admin accounts.");
            return "redirect:/admin/accounts/new";
        }
        if (assignedRole == Role.ROLE_VENDOR && (!StringUtils.hasText(businessName) || !StringUtils.hasText(addressLine)
                || !StringUtils.hasText(city) || !StringUtils.hasText(state) || !StringUtils.hasText(pinCode))) {
            redirect.addFlashAttribute("errorMessage", "Complete all business details to create a Vendor account.");
            return "redirect:/admin/accounts/new";
        }
        if (users.existsByEmailIgnoreCase(normalizedEmail)) {
            redirect.addFlashAttribute("errorMessage", "An account with this email already exists.");
            return "redirect:/admin/accounts/new";
        }

        UserAccount account = new UserAccount();
        account.setFullName(fullName.trim());
        account.setEmail(normalizedEmail);
        account.setMobile(mobile == null ? "" : mobile.trim());
        account.setPassword(passwordEncoder.encode(password));
        account.setRole(assignedRole);
        account.setEnabled(true);
        account.setVendorStatus(assignedRole == Role.ROLE_VENDOR ? VendorStatus.PENDING : VendorStatus.NOT_APPLICABLE);
        // Admin-created accounts are not marked as having personally accepted the Terms & Conditions.
        try {
            UserAccount saved = users.save(account);
            if (assignedRole == Role.ROLE_VENDOR) {
                VendorProfile profile = new VendorProfile();
                profile.setUserId(saved.getId());
                profile.setBusinessName(businessName.trim());
                profile.setAddressLine(addressLine.trim());
                profile.setCity(city.trim());
                profile.setState(state.trim());
                profile.setPinCode(pinCode.trim());
                try { vendorProfiles.save(profile); }
                catch (RuntimeException profileError) {
                    users.deleteById(saved.getId());
                    throw profileError;
                }
            }
            audit.record(principal == null ? "system" : principal.getName(), "ADMIN", "USER_ACCOUNT_CREATED",
                    "USER_ACCOUNT", saved.getId(), "Created " + normalizedRole + " account for " + normalizedEmail);
            redirect.addFlashAttribute("successMessage", normalizedRole.substring(0,1) + normalizedRole.substring(1).toLowerCase(Locale.ROOT)
                    + " account created. Share the temporary password securely with the user.");
            return "redirect:/admin/accounts";
        } catch (DuplicateKeyException ex) {
            redirect.addFlashAttribute("errorMessage", "An account with this email already exists.");
            return "redirect:/admin/accounts/new";
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("errorMessage", "The account could not be created. Please check the details and try again.");
            return "redirect:/admin/accounts/new";
        }
    }

    private boolean isSuperAdmin(Principal principal) {
        return principal != null && StringUtils.hasText(superAdminEmail)
                && superAdminEmail.equalsIgnoreCase(principal.getName());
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
