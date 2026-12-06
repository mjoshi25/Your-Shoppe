package com.asmj.marketplace.mobile.service;

import com.asmj.marketplace.dto.RegistrationForm;
import com.asmj.marketplace.mobile.dto.*;
import com.asmj.marketplace.mobile.security.MobileJwtService;
import com.asmj.marketplace.model.*;
import com.asmj.marketplace.repository.UserAccountRepository;
import com.asmj.marketplace.service.RegistrationService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;

@Service
public class MobileAuthService {
 private final UserAccountRepository users; private final PasswordEncoder passwords; private final RegistrationService registrations; private final MobileJwtService jwt;
 public MobileAuthService(UserAccountRepository users,PasswordEncoder passwords,RegistrationService registrations,MobileJwtService jwt){this.users=users;this.passwords=passwords;this.registrations=registrations;this.jwt=jwt;}
 public MobileAuthResponse login(MobileLoginRequest request){UserAccount u=users.findByEmailIgnoreCase(request.getEmail().trim()).orElseThrow(()->new IllegalArgumentException("Invalid email or password."));if(!u.isEnabled()||!passwords.matches(request.getPassword(),u.getPassword()))throw new IllegalArgumentException("Invalid email or password.");if(u.getRole()==Role.ROLE_ADMIN)throw new IllegalArgumentException("Admin access is available through the web dashboard.");return new MobileAuthResponse(jwt.createToken(u),jwt.getExpirySeconds(),u);}
 public void register(MobileRegisterRequest r){RegistrationForm f=new RegistrationForm();f.setRegistrationSource("ANDROID");f.setFullName(r.getFullName());f.setEmail(r.getEmail());f.setPassword(r.getPassword());f.setMobile(r.getMobile());f.setTermsAccepted(r.isTermsAccepted());f.setReferralCode(r.getReferralCode());f.setBusinessName(r.getBusinessName());f.setBusinessDescription(r.getBusinessDescription());f.setAddressLine(r.getAddressLine());f.setCity(r.getCity());f.setState(r.getState());f.setPinCode(r.getPinCode());String role=r.getRole().trim().toUpperCase();if("CUSTOMER".equals(role))registrations.registerCustomer(f);else if("VENDOR".equals(role))registrations.registerVendor(f);else throw new IllegalArgumentException("Choose Customer or Vendor registration.");}
 public MobileUserResponse current(String email){UserAccount u=users.findByEmailIgnoreCase(email).orElseThrow(()->new IllegalArgumentException("Account not found."));return new MobileUserResponse(u);}
}
