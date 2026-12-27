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
 public PublicProductEligibility(UserAccountRepository users){this.users=users;}
 public Set<String> vendorIds(){return users.findByRoleAndVendorStatusAndEnabledTrue(Role.ROLE_VENDOR,VendorStatus.APPROVED).stream().map(u->u.getId()).collect(Collectors.toSet());}
 public boolean allowed(Product p){return p!=null&&p.getStatus()==ProductStatus.ACTIVE&&vendorIds().contains(p.getVendorUserId());}
}
