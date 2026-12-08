package com.asmj.marketplace.rental;

import com.asmj.marketplace.audit.AuditService;
import com.asmj.marketplace.model.Role;
import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.notification.NotificationService;
import com.asmj.marketplace.repository.UserAccountRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.Principal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** Separate driver identity and assigned-trip APIs. Drivers never inherit vendor permissions. */
@RestController
@RequestMapping("/api/mobile/rentals")
public class MobileRentalDriverController {
    private final UserAccountRepository users;
    private final RentalDriverProfileRepository profiles;
    private final RentalVehicleRepository vehicles;
    private final RentalBookingRepository bookings;
    private final RentalSettingsRepository settings;
    private final PasswordEncoder passwords;
    private final AuditService audit;
    private final NotificationService notifications;

    public MobileRentalDriverController(UserAccountRepository users, RentalDriverProfileRepository profiles,
            RentalVehicleRepository vehicles, RentalBookingRepository bookings, RentalSettingsRepository settings,
            PasswordEncoder passwords, AuditService audit, NotificationService notifications) {
        this.users=users; this.profiles=profiles; this.vehicles=vehicles; this.bookings=bookings;
        this.settings=settings; this.passwords=passwords; this.audit=audit; this.notifications=notifications;
    }
    public record CreateDriver(String ownerUserId, String fullName, String email, String mobile,
            String temporaryPassword, String licenceNumber, LocalDate licenceValidUntil, String licenceDocumentUrl) {}
    public record AssignDriver(String driverUserId) {}
    public record Odometer(Integer km) {}
    public record DriverSummary(String userId,String fullName,String mobile,LocalDate licenceValidUntil,String status) {}
    private ResponseStatusException bad(String message){return new ResponseStatusException(HttpStatus.BAD_REQUEST,message);}
    private UserAccount account(Principal p, Role role){
        if(p==null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        UserAccount u=users.findByEmailIgnoreCase(p.getName()).filter(UserAccount::isEnabled)
            .orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        if(u.getRole()!=role) throw new ResponseStatusException(HttpStatus.FORBIDDEN); return u;
    }

    /** Admin provisions a driver login after verifying identity documents outside this API. */
    @PostMapping("/admin/drivers")
    public RentalDriverProfile createDriver(@RequestBody CreateDriver r, Principal principal){
        UserAccount admin=account(principal,Role.ROLE_ADMIN);
        if(r==null||r.ownerUserId()==null||r.fullName()==null||r.fullName().isBlank()||r.email()==null||
           !r.email().matches("(?i)^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$")||r.mobile()==null||
           r.mobile().replaceAll("\\D","").length()<10||r.temporaryPassword()==null||r.temporaryPassword().length()<10||
           r.licenceNumber()==null||r.licenceNumber().isBlank()||r.licenceValidUntil()==null||
           !r.licenceValidUntil().isAfter(LocalDate.now())||r.licenceDocumentUrl()==null||r.licenceDocumentUrl().isBlank()) throw bad("Complete all driver identity, login and valid licence fields.");
        UserAccount owner=users.findById(r.ownerUserId()).filter(u->u.getRole()==Role.ROLE_VENDOR&&u.isEnabled())
            .orElseThrow(()->bad("Select an active vendor account as driver employer."));
        if(users.existsByEmailIgnoreCase(r.email())) throw bad("Email is already registered.");
        UserAccount driver=new UserAccount(); driver.setFullName(r.fullName().trim()); driver.setEmail(r.email().trim().toLowerCase());
        driver.setMobile(r.mobile().trim()); driver.setPassword(passwords.encode(r.temporaryPassword())); driver.setRole(Role.ROLE_DRIVER);
        driver.setEnabled(true); driver.setCreatedAt(Instant.now()); driver=users.save(driver);
        RentalDriverProfile profile=new RentalDriverProfile(); profile.setUserId(driver.getId()); profile.setOwnerUserId(owner.getId());
        profile.setFullName(driver.getFullName()); profile.setMobile(driver.getMobile()); profile.setLicenceNumber(r.licenceNumber().trim());
        profile.setLicenceValidUntil(r.licenceValidUntil()); profile.setLicenceDocumentUrl(r.licenceDocumentUrl()); profile.setStatus("APPROVED");
        RentalDriverProfile saved=profiles.save(profile);
        audit.record(admin.getEmail(),"ADMIN","RENTAL_DRIVER_CREATED","RENTAL_DRIVER",saved.getId(),"Driver account provisioned for vendor "+owner.getId());
        notifications.notifyUser(driver.getId(),"Driver account created","Your ASMJ Shoppe driver account is ready. Sign in and review assigned trips.","RENTAL_DRIVER",saved.getId());
        return saved;
    }

    /** Return only the authenticated vendor's approved drivers; never expose other vendors' staff. */
    @GetMapping("/vendor/drivers")
    public List<DriverSummary> vendorDrivers(Principal principal) {
        UserAccount owner=account(principal,Role.ROLE_VENDOR);
        return profiles.findByOwnerUserIdOrderByCreatedAtDesc(owner.getId()).stream()
            .filter(p -> "APPROVED".equals(p.getStatus()))
            .filter(p -> p.getLicenceValidUntil()!=null && !p.getLicenceValidUntil().isBefore(LocalDate.now()))
            .map(p -> new DriverSummary(p.getUserId(),p.getFullName(),p.getMobile(),p.getLicenceValidUntil(),p.getStatus()))
            .toList();
    }

    /** Vendor can assign only a driver profile belonging to that vendor. */
    @PostMapping("/vendor/vehicles/{vehicleId}/driver")
    public RentalVehicle assignDriver(@PathVariable String vehicleId,@RequestBody AssignDriver r,Principal principal){
        UserAccount owner=account(principal,Role.ROLE_VENDOR);
        RentalVehicle v=vehicles.findById(vehicleId).filter(x->owner.getId().equals(x.getOwnerUserId()))
            .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        RentalDriverProfile profile=profiles.findByUserId(r==null?null:r.driverUserId())
            .filter(x->owner.getId().equals(x.getOwnerUserId())&&"APPROVED".equals(x.getStatus()))
            .orElseThrow(()->bad("Driver is not approved for this vendor."));
        if(profile.getLicenceValidUntil()==null||profile.getLicenceValidUntil().isBefore(LocalDate.now())) throw bad("Driver licence has expired.");
        v.setAssignedDriverUserId(profile.getUserId()); v.setDriverName(profile.getFullName()); v.setDriverMobile(profile.getMobile());
        v.setDriverLicenceNumber(profile.getLicenceNumber()); v.setDriverLicenceValidUntil(profile.getLicenceValidUntil());
        v.setUpdatedAt(Instant.now()); RentalVehicle saved=vehicles.save(v);
        for (RentalBooking booking : bookings.findByVehicleIdOrderByCreatedAtDesc(vehicleId)) {
            if (booking.getDriverUserId()==null && java.util.Set.of("REQUESTED","QUOTED","CONFIRMED").contains(booking.getStatus())) {
                booking.setDriverUserId(profile.getUserId()); booking.setUpdatedAt(Instant.now()); bookings.save(booking);
                notifications.notifyUser(profile.getUserId(),"Rental trip assigned","You have been assigned booking "+booking.getBookingNumber()+".","RENTAL_BOOKING",booking.getId());
            }
        }
        audit.record(owner.getEmail(),"VENDOR","RENTAL_DRIVER_ASSIGNED","RENTAL_VEHICLE",vehicleId,profile.getUserId());
        return saved;
    }

    @GetMapping("/driver/bookings")
    public List<RentalBooking> assignedBookings(Principal principal){
        UserAccount driver=account(principal,Role.ROLE_DRIVER);
        return bookings.findAll().stream().filter(b->driver.getId().equals(b.getDriverUserId()))
            .sorted((a,b)->b.getCreatedAt().compareTo(a.getCreatedAt())).toList();
    }

    @PostMapping("/driver/bookings/{id}/trip/start")
    public RentalBooking start(@PathVariable String id,@RequestBody Odometer r,Principal principal){
        UserAccount driver=account(principal,Role.ROLE_DRIVER); RentalBooking b=assigned(id,driver);
        if(!"CONFIRMED".equals(b.getStatus())||r==null||r.km()==null||r.km()<1) throw bad("Booking is not ready for trip start or odometer is invalid.");
        if("UPI".equals(b.getPaymentMethod())&& !"VERIFIED".equals(b.getPaymentStatus())) throw bad("Vendor must verify UPI payment before trip start.");
        b.setStartOdometerKm(r.km()); b.setStatus("IN_PROGRESS"); b.setUpdatedAt(Instant.now());
        RentalBooking saved=bookings.save(b); audit.record(driver.getEmail(),"DRIVER","RENTAL_TRIP_STARTED","RENTAL_BOOKING",id,"Odometer "+r.km());
        notifications.notifyUser(b.getCustomerUserId(),"Your rental trip started","Your driver has started the trip.","RENTAL_BOOKING",id); return saved;
    }

    @PostMapping("/driver/bookings/{id}/trip/complete")
    public RentalBooking complete(@PathVariable String id,@RequestBody Odometer r,Principal principal){
        UserAccount driver=account(principal,Role.ROLE_DRIVER); RentalBooking b=assigned(id,driver);
        if(!"IN_PROGRESS".equals(b.getStatus())||b.getStartOdometerKm()==null||r==null||r.km()==null||r.km()<=b.getStartOdometerKm()) throw bad("Final odometer must be greater than start odometer.");
        if("CASH".equals(b.getPaymentMethod())&& !"VERIFIED".equals(b.getPaymentStatus())) throw bad("Vendor must confirm cash collection before completing the trip.");
        if(!"VERIFIED".equals(b.getPaymentStatus())) throw bad("Payment must be verified before trip completion.");
        RentalSettings cfg=settings.findById("default").orElseGet(RentalSettings::new);
        BigDecimal rate=cfg.getCommissionRatePercent()==null?new BigDecimal("5.00"):cfg.getCommissionRatePercent();
        BigDecimal paid=b.getAmountPaid()==null?BigDecimal.ZERO:b.getAmountPaid();
        b.setEndOdometerKm(r.km()); b.setPlatformCommissionRate(rate);
        b.setPlatformCommissionAmount(paid.multiply(rate).divide(new BigDecimal("100"),2,RoundingMode.HALF_UP));
        b.setCommissionStatus(b.getPlatformCommissionAmount().signum()>0?"DUE":"NOT_DUE");
        b.setStatus("COMPLETED"); b.setCompletedAt(Instant.now()); b.setUpdatedAt(Instant.now());
        RentalBooking saved=bookings.save(b); audit.record(driver.getEmail(),"DRIVER","RENTAL_TRIP_COMPLETED","RENTAL_BOOKING",id,"Odometer "+b.getStartOdometerKm()+" to "+r.km());
        notifications.notifyUser(b.getOwnerUserId(),"Rental trip completed","Trip completed for booking "+b.getBookingNumber()+".","RENTAL_BOOKING",id);
        notifications.notifyUser(b.getCustomerUserId(),"Rental trip completed","Your rental trip is complete.","RENTAL_BOOKING",id); return saved;
    }
    private RentalBooking assigned(String id,UserAccount driver){
        return bookings.findById(id).filter(b->driver.getId().equals(b.getDriverUserId()))
            .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
