package com.hieu.order_tracking_system.service;

import com.hieu.order_tracking_system.dto.request.CreateReturnReq;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.dto.response.ReturnRes;

import java.util.List;

public interface ReturnService {

    ReturnRes createReturnRequest(String userEmail, CreateReturnReq request);
    List<ReturnRes> getReturnsByUserId(String userEmail, String userId);
    List<ReturnRes> getReturnsByOrderId(String userEmail, String orderId);
    PageResponse<ReturnRes> getAllReturns(int page,int size);
    ReturnRes updateReturnStatus(String returnId, String status);
    ReturnRes getReturnById(String userEmail, String returnId);
}
