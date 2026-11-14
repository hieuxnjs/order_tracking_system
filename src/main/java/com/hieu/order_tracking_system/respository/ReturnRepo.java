package com.hieu.order_tracking_system.respository;

import com.hieu.order_tracking_system.entity.ReturnEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReturnRepo extends JpaRepository<ReturnEntity, String> {
    @Query("SELECT r FROM ReturnEntity r " +
            "JOIN FETCH r.order o " +
            "JOIN FETCH r.user u " +
            "WHERE r.id = :id AND r.deleted = false")
    Optional<ReturnEntity> findByIdWithDetails(@Param("id") String id);

    @Query("SELECT r FROM ReturnEntity r " +
            "JOIN FETCH r.order o " +
            "JOIN FETCH r.user u " +
            "WHERE u.id = :userId AND r.deleted = false " +
            "ORDER BY r.createdAt DESC")
    List<ReturnEntity> findByUserId(@Param("userId") String userId);

    @Query("SELECT r FROM ReturnEntity r " +
            "JOIN FETCH r.order o " +
            "JOIN FETCH r.user u " +
            "WHERE o.id = :orderId AND r.deleted = false " +
            "ORDER BY r.createdAt DESC")
    List<ReturnEntity> findByOrderId(@Param("orderId") String orderId);

    @Query(value = "SELECT r FROM ReturnEntity r " +
            "JOIN FETCH r.order o " +
            "JOIN FETCH r.user u " +
            "WHERE r.deleted = false",
            countQuery = "SELECT COUNT(r) FROM ReturnEntity r WHERE r.deleted = false")
    Page<ReturnEntity> findAllReturns(Pageable pageable);
}
