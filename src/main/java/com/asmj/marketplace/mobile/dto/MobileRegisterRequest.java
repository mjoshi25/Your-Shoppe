package com.asmj.marketplace.mobile.dto;

import jakarta.validation.constraints.*;

public class MobileRegisterRequest {
    @NotBlank @Size(max=100) private String fullName;
    @NotBlank @Email @Size(max=160) private String email;
    @NotBlank @Size(min=8,max=72) private String password;
    @Size(max=20) private String mobile;
    @NotBlank private String role;
    @AssertTrue private boolean termsAccepted;
    @Size(max=24) private String referralCode;
    @Size(max=120) private String businessName;
    @Size(max=500) private String businessDescription;
    @Size(max=200) private String addressLine;
    @Size(max=80) private String city;
    @Size(max=80) private String state;
    @Size(max=10) private String pinCode;
    public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getPassword(){return password;} public void setPassword(String v){password=v;}
    public String getMobile(){return mobile;} public void setMobile(String v){mobile=v;}
    public String getRole(){return role;} public void setRole(String v){role=v;}
    public boolean isTermsAccepted(){return termsAccepted;} public void setTermsAccepted(boolean v){termsAccepted=v;}
    public String getReferralCode(){return referralCode;} public void setReferralCode(String v){referralCode=v;}
    public String getBusinessName(){return businessName;} public void setBusinessName(String v){businessName=v;}
    public String getBusinessDescription(){return businessDescription;} public void setBusinessDescription(String v){businessDescription=v;}
    public String getAddressLine(){return addressLine;} public void setAddressLine(String v){addressLine=v;}
    public String getCity(){return city;} public void setCity(String v){city=v;}
    public String getState(){return state;} public void setState(String v){state=v;}
    public String getPinCode(){return pinCode;} public void setPinCode(String v){pinCode=v;}
}
