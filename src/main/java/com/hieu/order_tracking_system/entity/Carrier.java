package com.hieu.order_tracking_system.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "carriers")
public class Carrier extends BaseEntity {

    @Column(name = "carrier_code", nullable = false, unique = true, length = 100)
    private String carrierCode;

    @Column(name = "carrier_name", nullable = false)
    private String carrierName;
}
