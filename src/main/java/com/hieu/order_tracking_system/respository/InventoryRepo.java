package com.hieu.order_tracking_system.respository;

import com.hieu.order_tracking_system.entity.Inventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InventoryRepo extends JpaRepository<Inventory, String> {

    //atomic update
    @Modifying
    @Query("UPDATE Inventory i SET i.quantityInStock = i.quantityInStock - :quantity WHERE i.id = :id AND i.quantityInStock >= :quantity")
    int deductStockAtomic(@Param("id") String id, @Param("quantity") Integer quantity);

    //pessimistic lock
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Inventory i WHERE i.id = :id")
    Optional<Inventory> findByIdWithPessimisticLock(@Param("id") String id);
}
