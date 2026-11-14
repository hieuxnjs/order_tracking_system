package com.hieu.order_tracking_system.respository;

import com.hieu.order_tracking_system.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepo extends JpaRepository<Product, String> {

    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.category c WHERE p.id = :id")
    Optional<Product> findByIdWithCategory(String id);

}
