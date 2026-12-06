package com.asmj.marketplace.mobile.checkout;

import com.asmj.marketplace.mobile.checkout.dto.*;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mobile/checkout")
public class MobileCheckoutController {
    private final MobileCheckoutService service;
    public MobileCheckoutController(MobileCheckoutService service){this.service=service;}

    @GetMapping
    public ResponseEntity<?> summary(Principal principal){
        try{return ResponseEntity.ok(service.summary(principal.getName()));}
        catch(IllegalArgumentException ex){return ResponseEntity.badRequest().body(Map.of("message",ex.getMessage()));}
    }
    @PostMapping("/delivery-quote")
    public ResponseEntity<?> quote(Principal principal,@Valid @RequestBody DeliveryQuoteRequest request){
        try{return ResponseEntity.ok(service.quote(principal.getName(),request));}
        catch(IllegalArgumentException|IllegalStateException ex){return ResponseEntity.badRequest().body(Map.of("message",ex.getMessage()));}
    }
    @PostMapping("/place-order")
    public ResponseEntity<?> place(Principal principal,@Valid @RequestBody MobileCheckoutRequest request){
        try{return ResponseEntity.ok(service.place(principal.getName(),request));}
        catch(IllegalArgumentException|IllegalStateException ex){return ResponseEntity.badRequest().body(Map.of("message",ex.getMessage()));}
    }
}
