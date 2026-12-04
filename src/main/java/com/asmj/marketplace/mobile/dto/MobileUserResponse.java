package com.asmj.marketplace.mobile.dto;
import com.asmj.marketplace.model.UserAccount;
public class MobileUserResponse {
 private final String userId,email,fullName,mobile,role,vendorStatus,profileImageUrl;
 public MobileUserResponse(UserAccount u){userId=u.getId();email=u.getEmail();fullName=u.getFullName();mobile=u.getMobile();role=u.getRole().name();vendorStatus=u.getVendorStatus()==null?null:u.getVendorStatus().name();profileImageUrl=u.getProfileImageUrl();}
 public String getUserId(){return userId;} public String getEmail(){return email;} public String getFullName(){return fullName;} public String getMobile(){return mobile;} public String getRole(){return role;} public String getVendorStatus(){return vendorStatus;} public String getProfileImageUrl(){return profileImageUrl;}
}
