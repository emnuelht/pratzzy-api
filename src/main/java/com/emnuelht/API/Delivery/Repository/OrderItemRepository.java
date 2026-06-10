package com.emnuelht.API.Delivery.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.emnuelht.API.Delivery.Entity.OrderItemEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItemEntity, String> {
    @Query("SELECT o FROM OrderItemEntity o WHERE o.order.id = ?1")
    List<OrderItemEntity> findOrdersByOrderId(String orderId);

    @Query("SELECT oi FROM OrderItemEntity oi JOIN oi.order o WHERE o.store.id = :storeId AND o.paymentStatus = 'PAID'")
    List<OrderItemEntity> findAllByStoreId(@Param("storeId") String storeId);
}
