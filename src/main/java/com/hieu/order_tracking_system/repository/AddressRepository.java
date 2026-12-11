package com.hieu.order_tracking_system.repository;

import com.hieu.order_tracking_system.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, String> {

    Optional<Address> findByIdAndUserIdAndDeletedFalse(String id, String userId);

    Optional<Address> findFirstByUserIdAndIsDefaultTrueAndDeletedFalse(String userId);

    Optional<Address> findFirstByUserIdAndIdNotAndDeletedFalseOrderByCreatedAtDesc(String userId, String excludeId);

    List<Address> findAllByUserIdAndDeletedFalseOrderByIsDefaultDescCreatedAtDesc(String userId);

    boolean existsByUserIdAndDeletedFalse(String userId);

    @Modifying
    @Query("""
            UPDATE Address a
            SET a.isDefault = false,
                a.updatedAt = :now,
                a.updatedBy = :updatedBy
            WHERE a.user.id = :userId
              AND a.isDefault = true
              AND a.deleted = false
            """)
    int clearDefaultByUserId(@Param("userId") String userId,
                             @Param("now") LocalDateTime now,
                             @Param("updatedBy") String updatedBy);
}
