package com.emnuelht.API.Delivery.Repository;

import com.emnuelht.API.Delivery.Entity.CategoriesEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoriesRepository extends JpaRepository<CategoriesEntity, String> {
    Optional<CategoriesEntity> findByStoreId(String storeId);
}
