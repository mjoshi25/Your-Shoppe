package com.asmj.marketplace.rental;

import com.asmj.marketplace.audit.AuditService;
import com.asmj.marketplace.model.Role;
import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.notification.NotificationService;
import com.asmj.marketplace.repository.UserAccountRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/rental-drivers")
public class AdminRentalDriverController {
    private final UserAccountRepository users; private final RentalDriverProfileRepository profiles;
    private final PasswordEncoder passwords; private final AuditService audit; private final NotificationService notifications;
    public AdminRentalDriverController(UserAccountRepository users,RentalDriverProfileRepository profiles,PasswordEncoder passwords,AuditService audit,NotificationService notifications){this.users=users;this.profiles=profiles;this.passwords=passwords;this.audit=audit;this.notifications=notifications;}
    @GetMapping public String page(Model model){model.addAttribute("drivers",profiles.findAll());model.addAttribute("vendors",users.findAll().stream().filter(u->u.getRole()==Role.ROLE_VENDOR&&u.isEnabled()&&u.getVendorStatus()==com.asmj.marketplace.model.VendorStatus.APPROVED).toList());return "admin/rental-drivers";}
    @PostMapping public String create(@RequestParam String ownerUserId,@RequestParam String fullName,@RequestParam String email,@RequestParam String mobile,@RequestParam String temporaryPassword,@RequestParam String licenceNumber,@RequestParam LocalDate licenceValidUntil,@RequestParam String licenceDocumentUrl,RedirectAttributes redirect){
        if(fullName.isBlank()||!email.matches("(?i)^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$")||mobile.replaceAll("\\D","").length()<10||temporaryPassword.length()<10||licenceNumber.isBlank()||!licenceValidUntil.isAfter(LocalDate.now())||licenceDocumentUrl.isBlank()){redirect.addFlashAttribute("errorMessage","Complete all fields. Password must be at least 10 characters and licence must be valid.");return "redirect:/admin/rental-drivers";}
        UserAccount owner=users.findById(ownerUserId).filter(u->u.getRole()==Role.ROLE_VENDOR&&u.isEnabled()&&u.getVendorStatus()==com.asmj.marketplace.model.VendorStatus.APPROVED).orElse(null);if(owner==null){redirect.addFlashAttribute("errorMessage","Select an active vendor owner.");return "redirect:/admin/rental-drivers";}if(users.existsByEmailIgnoreCase(email)){redirect.addFlashAttribute("errorMessage","Email is already registered.");return "redirect:/admin/rental-drivers";}
        UserAccount driver=new UserAccount();driver.setFullName(fullName.trim());driver.setEmail(email.trim().toLowerCase());driver.setMobile(mobile.trim());driver.setPassword(passwords.encode(temporaryPassword));driver.setRole(Role.ROLE_DRIVER);driver.setEnabled(true);driver.setCreatedAt(Instant.now());driver=users.save(driver);
        RentalDriverProfile profile=new RentalDriverProfile();profile.setUserId(driver.getId());profile.setOwnerUserId(owner.getId());profile.setFullName(driver.getFullName());profile.setMobile(driver.getMobile());profile.setLicenceNumber(licenceNumber.trim());profile.setLicenceValidUntil(licenceValidUntil);profile.setLicenceDocumentUrl(licenceDocumentUrl.trim());profile.setStatus("APPROVED");profiles.save(profile);
        audit.record("ADMIN","ADMIN","RENTAL_DRIVER_CREATED","RENTAL_DRIVER",profile.getId(),"Driver provisioned for vendor "+owner.getId());notifications.notifyUser(driver.getId(),"Driver account created","Your ASMJ Shoppe driver account is ready. Sign in using your registered email and temporary password.","RENTAL_DRIVER",profile.getId());redirect.addFlashAttribute("successMessage","Driver account created. Share the temporary password securely and ask the driver to change it after first sign-in.");return "redirect:/admin/rental-drivers";
    }
}
