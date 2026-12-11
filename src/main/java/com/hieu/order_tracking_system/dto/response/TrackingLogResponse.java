package com.hieu.order_tracking_system.dto.response;

import com.hieu.order_tracking_system.enums.OrderStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrackingLogResponse {
    private String id;
    private OrderStatus oldStatus;
    private OrderStatus newStatus;
    private String location;
    private String description;
    private String actorName;
    private String actorRole;
    private LocalDateTime createdAt;
}
