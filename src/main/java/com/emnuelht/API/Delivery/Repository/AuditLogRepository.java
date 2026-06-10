package com.emnuelht.API.Delivery.Repository;

import com.emnuelht.API.Delivery.Entity.AuditLogEntity;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLogEntity, String> {
    @Query("""
            SELECT a
            FROM AuditLogEntity a
            WHERE (a.details = CONCAT('Pedido ID: ', :id) AND a.action = 'ORDER_CANCEL') OR
                  (a.action = 'ORDER_STATUS_UPDATE' AND a.details LIKE "%CANCELLED%"
                        AND (
                                a.details = CONCAT('Pedido: ', :id)
                                OR a.details LIKE CONCAT('Pedido: ', :id, ',%')
                        )
                  )
            """)
    Optional<AuditLogEntity> findIdOrderInDetails(@Param("id") String id);
}
