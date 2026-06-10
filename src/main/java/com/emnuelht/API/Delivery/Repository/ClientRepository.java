package com.emnuelht.API.Delivery.Repository;

import com.emnuelht.API.Delivery.Entity.ClientEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<ClientEntity, String> {
    Optional<ClientEntity> findByEmailHash(String email);
    boolean existsByEmailHash(String emailHash);
    boolean existsByCpfHash(String emailHash);
}
