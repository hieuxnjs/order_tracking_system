package com.hieu.order_tracking_system.respository;

import com.hieu.order_tracking_system.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AddressRepo extends JpaRepository<Address,String> {

    @Query("SELECT a FROM Address a WHERE a.id = :id AND a.user.email = :email AND a.deleted = false")
    Optional<Address> findByIdAndUserEmail(@Param("id") String id, @Param("email") String email);
}
