package com.emnuelht.API.Delivery.Repository;

import com.emnuelht.API.Delivery.Entity.EventLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EventLogRepository extends JpaRepository<EventLogEntity, String> {
    // Métodos customizados podem ser adicionados aqui se necessário
}
