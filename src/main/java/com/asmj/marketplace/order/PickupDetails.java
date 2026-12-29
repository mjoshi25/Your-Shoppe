package com.asmj.marketplace.order;

import com.asmj.marketplace.model.VendorProfile;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;

/** Copies the vendor pickup location into an order, preserving any existing snapshot. */
public final class PickupDetails {
 private PickupDetails() {}
 public static String address(VendorProfile profile){
  if(profile==null)return null;
  String address=Arrays.stream(new String[]{profile.getAddressLine(),profile.getCity(),profile.getState(),profile.getPinCode()})
   .filter(Objects::nonNull).map(String::trim).filter(s->!s.isEmpty()).collect(Collectors.joining(", "));
  return address.isBlank()?null:address;
 }
 public static boolean complete(VendorProfile profile){
  return profile!=null&&present(profile.getAddressLine())&&present(profile.getCity())&&present(profile.getState())&&present(profile.getPinCode())&&profile.getPinCode().trim().matches("[0-9]{6}");
 }
 public static void fill(MarketplaceOrder order,VendorProfile profile,String vendorName,String contact){
  if(!"PICKUP".equals(order.getFulfilmentMethod()))return;
  if(!present(order.getPickupAddress())){
   String address=address(profile);
   if(address!=null){
    order.setPickupAddress(address);
    order.setPickupLatitude(profile.getLatitude());
    order.setPickupLongitude(profile.getLongitude());
   }
  }
  if(!present(order.getPickupShopName())){String name=profile!=null&&present(profile.getBusinessName())?profile.getBusinessName():vendorName;if(present(name))order.setPickupShopName(name.trim());}
  if(!present(order.getPickupContact())&&present(contact))order.setPickupContact(contact.trim());
 }
 private static boolean present(String s){return s!=null&&!s.isBlank();}
}
