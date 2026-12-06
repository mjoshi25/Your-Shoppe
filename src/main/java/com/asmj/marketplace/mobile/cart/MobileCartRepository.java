package com.asmj.marketplace.mobile.cart;

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MobileCartRepository extends MongoRepository<MobileCart, String> {
    Optional<MobileCart> findByCustomerUserId(String customerUserId);
    void deleteByCustomerUserId(String customerUserId);
}
