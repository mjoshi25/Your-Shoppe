package com.asmj.marketplace.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.AssertTrue;

public class RegistrationForm {
    @NotBlank @Size(max = 100)
    private String fullName;
    @NotBlank @Email @Size(max = 160)
    private String email;
    @NotBlank @Size(min = 8, max = 72)
    private String password;
    @Size(max = 20)
    private String mobile;

    @jakarta.validation.constraints.AssertTrue(message="You must agree to the Privacy Policy")
    private boolean privacyAccepted;
    public boolean isPrivacyAccepted(){return privacyAccepted;} public void setPrivacyAccepted(boolean v){privacyAccepted=v;}
    private boolean termsAccepted;
    @Size(max = 24) private String referralCode;

    public String getReferralCode() { return referralCode; }
    public void setReferralCode(String referralCode) { this.referralCode = referralCode; }
    @AssertTrue(message = "You must agree to the Terms & Conditions before registering.")
    public boolean isTermsAccepted() { return termsAccepted; }
    public void setTermsAccepted(boolean termsAccepted) { this.termsAccepted = termsAccepted; }

    @Size(max = 120)
    private String businessName;
    @Size(max = 500)
    private String businessDescription;
    @Size(max = 200)
    private String addressLine;
    @Size(max = 80)
    private String city;
    @Size(max = 80)
    private String state;
    @Size(max = 10)
    private String pinCode;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    public String getBusinessName() { return businessName; }
    public void setBusinessName(String businessName) { this.businessName = businessName; }
    public String getBusinessDescription() { return businessDescription; }
    public void setBusinessDescription(String businessDescription) { this.businessDescription = businessDescription; }
    public String getAddressLine() { return addressLine; }
    public void setAddressLine(String addressLine) { this.addressLine = addressLine; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getPinCode() { return pinCode; }
    public void setPinCode(String pinCode) { this.pinCode = pinCode; }
}
