package com.emnuelht.API.Delivery.Repository;

import com.emnuelht.API.Delivery.Entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<ProductEntity, String> {
    @Query("SELECT p FROM ProductEntity p WHERE p.store.id = ?1")
    List<ProductEntity> findProductsByStoreId(String storeId);

    Optional<ProductEntity> findByIdAndStoreId(String id, String storeId);
}
