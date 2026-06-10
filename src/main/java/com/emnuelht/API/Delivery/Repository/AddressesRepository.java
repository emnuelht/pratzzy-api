package com.emnuelht.API.Delivery.Repository;

import com.emnuelht.API.Delivery.Entity.AddressesEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AddressesRepository extends JpaRepository<AddressesEntity, String> {
    @Query("SELECT a FROM AddressesEntity a WHERE a.ownerId = ?1")
    List<AddressesEntity> addressesByOwnerId(String ownerId);
}
