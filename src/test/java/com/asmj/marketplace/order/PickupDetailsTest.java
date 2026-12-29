package com.asmj.marketplace.order;
import com.asmj.marketplace.model.VendorProfile;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class PickupDetailsTest {
 private VendorProfile profile(String street){VendorProfile p=new VendorProfile();p.setAddressLine(street);p.setCity("Bengaluru");p.setState("Karnataka");p.setPinCode("560001");return p;}
 @Test void snapshotsAddressAndDoesNotOverwriteOnProfileChange(){
  MarketplaceOrder o=new MarketplaceOrder();o.setFulfilmentMethod("PICKUP");VendorProfile p=profile("First shop");p.setLatitude(12.9);p.setLongitude(77.6);
  PickupDetails.fill(o,p,"Shop","9876543210");PickupDetails.fill(o,profile("New shop"),"Renamed","9999999999");
  assertEquals("First shop, Bengaluru, Karnataka, 560001",o.getPickupAddress());assertEquals("Shop",o.getPickupShopName());assertEquals("9876543210",o.getPickupContact());assertTrue(o.getPickupDirectionsUrl().contains("12.9%2C77.6"));
 }
 @Test void legacyOrderFallsBackToProfileAndAddressDirections(){MarketplaceOrder o=new MarketplaceOrder();o.setFulfilmentMethod("PICKUP");PickupDetails.fill(o,profile("Main Road"),"Shop",null);assertTrue(o.getPickupDirectionsUrl().contains("Main+Road"));assertNull(o.getPickupContact());}
 @Test void incompleteAddressIsRejectedByValidation(){VendorProfile p=profile(" ");assertFalse(PickupDetails.complete(p));p=profile("Main Road");p.setPinCode("123");assertFalse(PickupDetails.complete(p));}
 @Test void deliveryDoesNotExposePickupDetails(){MarketplaceOrder o=new MarketplaceOrder();o.setFulfilmentMethod("DELIVERY");PickupDetails.fill(o,profile("Main Road"),"Shop","9876543210");assertNull(o.getPickupAddress());assertNull(o.getPickupDirectionsUrl());}
}
