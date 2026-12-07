package com.asmj.marketplace.rental;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface RentalDriverProfileRepository extends MongoRepository<RentalDriverProfile,String> {
 Optional<RentalDriverProfile> findByUserId(String userId);
 List<RentalDriverProfile> findByOwnerUserIdOrderByCreatedAtDesc(String ownerUserId);
}
