package com.asmj.marketplace.mobile.cart;

import com.asmj.marketplace.mobile.cart.dto.MobileCartResponse;
import com.asmj.marketplace.mobile.cart.dto.UpdateCartItemRequest;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mobile/cart")
public class MobileCartController {
    private final MobileCartService service;
    public MobileCartController(MobileCartService service) { this.service = service; }

    @GetMapping
    public MobileCartResponse get(Principal principal) { return service.get(principal.getName()); }

    @PostMapping("/items/{productId}")
    public ResponseEntity<?> add(Principal principal, @PathVariable String productId,
                                 @RequestParam(defaultValue = "1") int quantity) {
        try { return ResponseEntity.ok(service.add(principal.getName(), productId, quantity)); }
        catch (IllegalArgumentException ex) { return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage())); }
    }

    @PutMapping("/items/{productId}")
    public ResponseEntity<?> update(Principal principal, @PathVariable String productId,
                                    @Valid @RequestBody UpdateCartItemRequest request) {
        try { return ResponseEntity.ok(service.update(principal.getName(), productId, request.quantity())); }
        catch (IllegalArgumentException ex) { return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage())); }
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<?> remove(Principal principal, @PathVariable String productId) {
        try { return ResponseEntity.ok(service.remove(principal.getName(), productId)); }
        catch (IllegalArgumentException ex) { return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage())); }
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clear(Principal principal) { service.clear(principal.getName()); }
}
