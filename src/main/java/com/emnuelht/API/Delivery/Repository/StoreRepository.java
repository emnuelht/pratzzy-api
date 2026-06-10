package com.emnuelht.API.Delivery.Repository;

import com.emnuelht.API.Delivery.Entity.StoreEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StoreRepository extends JpaRepository<StoreEntity, String> {
    Optional<StoreEntity> findByUserId(String userId);
    Optional<StoreEntity> findByNameAndUserId(String name, String userId);
    Optional<StoreEntity> findByDomain(String name);
}
