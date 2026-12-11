package com.hieu.order_tracking_system.service;

import com.hieu.order_tracking_system.dto.request.CreateReturnRequest;
import com.hieu.order_tracking_system.dto.request.UpdateReturnStatusRequest;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.dto.response.ReturnResponse;
import com.hieu.order_tracking_system.enums.ReturnOriginType;
import com.hieu.order_tracking_system.enums.ReturnReason;
import com.hieu.order_tracking_system.enums.ReturnStatus;
import org.springframework.data.domain.Pageable;

public interface ReturnService {
    ReturnResponse createReturnRequest(CreateReturnRequest request);
    PageResponse<ReturnResponse> getMyReturns(Pageable pageable);
    PageResponse<ReturnResponse> searchReturns(
            ReturnStatus status,
            ReturnOriginType originType,
            ReturnReason reason,
            Pageable pageable
    );
    ReturnResponse getReturnById(String id);
    ReturnResponse updateReturnStatus(String id, UpdateReturnStatusRequest request);
}
