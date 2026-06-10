package com.emnuelht.API.Delivery.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.emnuelht.API.Delivery.Entity.OrderEntity;

import io.lettuce.core.dynamic.annotation.Param;

import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<OrderEntity, String> {
    @Query("SELECT o FROM OrderEntity o WHERE o.client.id = ?1 ORDER BY o.createdAt DESC")
    List<OrderEntity> findMyOrdersByClientId(String clientId);

    @Query("""
            SELECT o
            FROM OrderEntity o
            WHERE o.store.id = ?1
              AND function('date', o.createdAt) = CURRENT_DATE
              AND (:search IS NULL OR o.transactionId LIKE CONCAT('%', :search, '%'))
            ORDER BY o.createdAt DESC
            """)
    List<OrderEntity> findOrdersTodayByStoreIdAndSearch(String storeId, @Param("search") String search);

    @Query("SELECT o FROM OrderEntity o WHERE o.store.id = ?1 AND function('date', o.createdAt) = CURRENT_DATE ORDER BY o.createdAt DESC")
    List<OrderEntity> findOrdersTodayByStoreId(String storeId);

    @Query("SELECT o FROM OrderEntity o WHERE o.store.id = ?1 ORDER BY o.createdAt DESC")
    List<OrderEntity> findOrdersAllByStoreId(String storeId);

    @Query("""
            SELECT o
            FROM OrderEntity o
            WHERE o.store.id = :storeId
              AND (:search IS NULL OR o.transactionId LIKE CONCAT('%', :search, '%'))
            ORDER BY o.createdAt DESC
            """)
    List<OrderEntity> findOrdersAllByStoreIdAndSearch(@Param("storeId") String storeId, @Param("search") String search);

    @Query("""
            SELECT o
            FROM OrderEntity o
            WHERE o.client.id = :clientId
              AND (:search IS NULL OR o.transactionId LIKE CONCAT('%', :search, '%'))
            ORDER BY o.createdAt DESC
            """)
    List<OrderEntity> findOrdersAllByClientIdAndSearch(@Param("clientId") String clientId, @Param("search") String search);

    @Query("""
            SELECT o
            FROM OrderEntity o
            WHERE o.store.id = :storeId
              AND function('date', o.createdAt) = :searchDate
            ORDER BY o.createdAt DESC
            """)
    List<OrderEntity> findOrdersAllByStoreIdAndDate(
            @Param("storeId") String storeId,
            @Param("searchDate") LocalDate searchDate);

    @Query("""
            SELECT o
            FROM OrderEntity o
            WHERE o.client.id = :clientId
              AND function('date', o.createdAt) = :searchDate
            ORDER BY o.createdAt DESC
            """)
    List<OrderEntity> findOrdersAllByClientIdAndDate(
            @Param("clientId") String clientId,
            @Param("searchDate") LocalDate searchDate);

    @Query("SELECT o FROM OrderEntity o " +
            "WHERE o.client.id = :clientId " +
            "AND function('date', o.createdAt) = CURRENT_DATE " +
            "ORDER BY CASE WHEN o.paymentStatus = 'PENDING' THEN 0 ELSE 1 END, " +
            "o.createdAt DESC")
    List<OrderEntity> findOrdersByClientId(@Param("clientId") String clientId);

    @Query("SELECT o FROM OrderEntity o " +
            "WHERE o.paymentStatus <> 'CANCELLED'" +
            "AND o.store.id = :storeId " +
            "AND o.createdAt >= :startDate " +
            "AND o.createdAt < :endDate " +
            "ORDER BY o.createdAt DESC")
    List<OrderEntity> findOrdersByStoreIdAndDateRange(
            @Param("storeId") String storeId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
}
