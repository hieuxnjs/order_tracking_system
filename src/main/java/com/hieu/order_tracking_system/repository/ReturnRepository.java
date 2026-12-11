package com.hieu.order_tracking_system.repository;

import com.hieu.order_tracking_system.entity.Return;
import com.hieu.order_tracking_system.enums.ReturnOriginType;
import com.hieu.order_tracking_system.enums.ReturnReason;
import com.hieu.order_tracking_system.enums.ReturnStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ReturnRepository extends JpaRepository<Return, String> {

    boolean existsByOrderIdAndDeletedFalse(String orderId);

    @Query("""
            SELECT r FROM Return r
            JOIN FETCH r.order o
            JOIN FETCH o.user
            JOIN FETCH r.user
            LEFT JOIN FETCH o.items
            WHERE r.id = :id
              AND r.deleted = false
            """)
    Optional<Return> findActiveByIdWithOrderAndItems(@Param("id") String id);

    @Query(
            value = """
                    SELECT r FROM Return r
                    JOIN FETCH r.order o
                    JOIN FETCH r.user
                    WHERE r.user.id = :userId
                      AND r.deleted = false
                    """,
            countQuery = """
                    SELECT COUNT(r) FROM Return r
                    WHERE r.user.id = :userId
                      AND r.deleted = false
                    """
    )
    Page<Return> findActiveByUserId(@Param("userId") String userId, Pageable pageable);

    @Query(
            value = """
                    SELECT r FROM Return r
                    JOIN FETCH r.order o
                    JOIN FETCH r.user
                    WHERE r.deleted = false
                      AND (:status IS NULL OR r.status = :status)
                      AND (:originType IS NULL OR r.originType = :originType)
                      AND (:reason IS NULL OR r.reason = :reason)
                    """,
            countQuery = """
                    SELECT COUNT(r) FROM Return r
                    WHERE r.deleted = false
                      AND (:status IS NULL OR r.status = :status)
                      AND (:originType IS NULL OR r.originType = :originType)
                      AND (:reason IS NULL OR r.reason = :reason)
                    """
    )
    Page<Return> searchActiveReturns(@Param("status") ReturnStatus status,
                                     @Param("originType") ReturnOriginType originType,
                                     @Param("reason") ReturnReason reason,
                                     Pageable pageable);
}