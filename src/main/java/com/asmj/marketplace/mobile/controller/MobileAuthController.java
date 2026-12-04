package com.asmj.marketplace.mobile.controller;

import com.asmj.marketplace.mobile.dto.*;
import com.asmj.marketplace.mobile.service.MobileAuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.DuplicateKeyException;
import java.util.Map;

@RestController @RequestMapping("/api/mobile/auth")
public class MobileAuthController {
 private final MobileAuthService service; public MobileAuthController(MobileAuthService service){this.service=service;}
 @PostMapping("/login") public ResponseEntity<?> login(@Valid @RequestBody MobileLoginRequest request){try{return ResponseEntity.ok(service.login(request));}catch(IllegalArgumentException ex){return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message",ex.getMessage()));}}
 @PostMapping("/register") public ResponseEntity<?> register(@Valid @RequestBody MobileRegisterRequest request){try{service.register(request);return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message","Registration submitted successfully. Vendor accounts require admin approval before vendor features are enabled."));}catch(IllegalArgumentException ex){return ResponseEntity.badRequest().body(Map.of("message",ex.getMessage()));}catch(DuplicateKeyException ex){return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message","An account with this email already exists."));}}
 @GetMapping("/me") public ResponseEntity<MobileUserResponse> me(Authentication authentication){return ResponseEntity.ok(service.current(authentication.getName()));}
}
