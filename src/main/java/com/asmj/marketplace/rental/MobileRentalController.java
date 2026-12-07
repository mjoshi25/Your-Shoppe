package com.asmj.marketplace.rental;

import com.asmj.marketplace.discovery.MarketplaceModuleCategoryRepository;
import com.asmj.marketplace.model.Role;
import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.repository.UserAccountRepository;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import java.security.Principal;

/** Read-only mobile rental endpoints. They expose the existing Shoppe rental collections. */
@RestController
@RequestMapping("/api/mobile/rentals")
public class MobileRentalController {
    private final RentalVehicleRepository vehicles;
    private final RentalBookingRepository bookings;
    private final UserAccountRepository users;
    private final MarketplaceModuleCategoryRepository categories;

    public MobileRentalController(RentalVehicleRepository vehicles, RentalBookingRepository bookings,
            UserAccountRepository users, MarketplaceModuleCategoryRepository categories) {
        this.vehicles = vehicles;
        this.bookings = bookings;
        this.users = users;
        this.categories = categories;
    }

    @GetMapping("/categories")
    public List<Map<String, Object>> categories() {
        return categories.findByTypeAndActiveTrueOrderByNameAsc("RENTAL").stream()
                .map(c -> Map.<String, Object>of("id", c.getId(), "name", c.getName(), "subcategories", c.getSubcategories()))
                .toList();
    }

    @GetMapping("/vehicles")
    public List<VehicleCard> vehicles() {
        return vehicles.findByStatusOrderByCreatedAtDesc("APPROVED").stream()
                .filter(RentalVehicle::isEligible).map(VehicleCard::from).toList();
    }

    @GetMapping("/customer/bookings")
    public List<RentalBooking> customerBookings(Principal principal) {
        UserAccount user = current(principal);
        requireRole(user, Role.ROLE_CUSTOMER);
        return bookings.findByCustomerUserIdOrderByCreatedAtDesc(user.getId());
    }

    @GetMapping("/vendor/vehicles")
    public List<VehicleCard> vendorVehicles(Principal principal) {
        UserAccount user = current(principal);
        requireRole(user, Role.ROLE_VENDOR);
        return vehicles.findByOwnerUserIdOrderByCreatedAtDesc(user.getId()).stream().map(VehicleCard::from).toList();
    }

    @GetMapping("/vendor/bookings")
    public List<RentalBooking> vendorBookings(Principal principal) {
        UserAccount user = current(principal);
        requireRole(user, Role.ROLE_VENDOR);
        return bookings.findByOwnerUserIdOrderByCreatedAtDesc(user.getId());
    }

    private UserAccount current(Principal principal) {
        if (principal == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return users.findByEmailIgnoreCase(principal.getName()).filter(UserAccount::isEnabled)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    private void requireRole(UserAccount user, Role role) {
        if (user.getRole() != role) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This account cannot access this rental resource.");
        if (role == Role.ROLE_VENDOR && user.getVendorStatus() != com.asmj.marketplace.model.VendorStatus.APPROVED)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "An approved vendor account is required.");
    }

    public record VehicleCard(String id, String ownerName, String vehicleCategory, String vehicleSubcategory,
            String makeModel, int seatingCapacity, String description, String imageUrl,
            java.math.BigDecimal baseFare, java.math.BigDecimal perKmRate, String status) {
        static VehicleCard from(RentalVehicle v) {
            return new VehicleCard(v.getId(), v.getOwnerName(), v.getVehicleCategory(), v.getVehicleSubcategory(),
                    v.getMakeModel(), v.getSeatingCapacity(), v.getDescription(), v.getImageUrl(),
                    v.getBaseFare(), v.getPerKmRate(), v.getStatus());
        }
    }
}
