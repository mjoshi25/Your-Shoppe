package com.asmj.marketplace.mobile.dto;

import com.asmj.marketplace.model.UserAccount;
import java.time.Instant;

public class MobileAuthResponse {
    private final String accessToken; private final String tokenType="Bearer"; private final long expiresIn;
    private final String userId,email,fullName,role,vendorStatus; private final Instant issuedAt;
    public MobileAuthResponse(String token,long expiresIn,UserAccount u){
        this.accessToken=token; this.expiresIn=expiresIn; this.userId=u.getId(); this.email=u.getEmail();
        this.fullName=u.getFullName(); this.role=u.getRole().name();
        this.vendorStatus=u.getVendorStatus()==null?null:u.getVendorStatus().name(); this.issuedAt=Instant.now();
    }
    public String getAccessToken(){return accessToken;} public String getTokenType(){return tokenType;}
    public long getExpiresIn(){return expiresIn;} public String getUserId(){return userId;}
    public String getEmail(){return email;} public String getFullName(){return fullName;}
    public String getRole(){return role;} public String getVendorStatus(){return vendorStatus;} public Instant getIssuedAt(){return issuedAt;}
}
