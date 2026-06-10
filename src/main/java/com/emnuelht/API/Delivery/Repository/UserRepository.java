package com.emnuelht.API.Delivery.Repository;

import com.emnuelht.API.Delivery.Entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, UUID> {
    Optional<UserEntity> findByEmailHash(String email);
    Optional<UserEntity> findById(String id);
    boolean existsByEmailHash(String emailHash);
    boolean existsByCpfHash(String emailHash);
}
