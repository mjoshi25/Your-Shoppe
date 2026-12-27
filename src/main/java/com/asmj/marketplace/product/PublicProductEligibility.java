package com.asmj.marketplace.product;
import com.asmj.marketplace.repository.UserAccountRepository;
import com.asmj.marketplace.model.Role;
import com.asmj.marketplace.model.VendorStatus;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
@Service
public class PublicProductEligibility {
 private final UserAccountRepository users;
 private final org.springframework.data.mongodb.core.MongoTemplate mongo;
 public PublicProductEligibility(UserAccountRepository users,org.springframework.data.mongodb.core.MongoTemplate mongo){this.users=users;this.mongo=mongo;}
 public Set<String> vendorIds(){
  var criteria=org.springframework.data.mongodb.core.query.Criteria.where("role").is(Role.ROLE_VENDOR)
   .and("vendorStatus").is(VendorStatus.APPROVED).and("enabled").is(true);
  var query=org.springframework.data.mongodb.core.query.Query.query(criteria);
  return mongo.find(query,com.asmj.marketplace.model.UserAccount.class).stream()
   .filter(u->u.getRole()==Role.ROLE_VENDOR&&u.getVendorStatus()==VendorStatus.APPROVED&&u.isEnabled())
   .map(u->u.getId()).filter(java.util.Objects::nonNull).collect(Collectors.toSet());
 }
 public boolean allowed(Product p){
  if(p==null||p.getStatus()!=ProductStatus.ACTIVE||p.getVendorUserId()==null)return false;
  return users.findById(p.getVendorUserId()).filter(u->u.getRole()==Role.ROLE_VENDOR)
   .filter(u->u.getVendorStatus()==VendorStatus.APPROVED&&u.isEnabled()).isPresent();
 }
}
