package com.hieu.order_tracking_system.service.impl;


import com.hieu.order_tracking_system.dto.request.CreateReturnReq;
import com.hieu.order_tracking_system.dto.response.PageResponse;
import com.hieu.order_tracking_system.dto.response.ReturnRes;
import com.hieu.order_tracking_system.entity.OrderEntity;
import com.hieu.order_tracking_system.entity.ReturnEntity;
import com.hieu.order_tracking_system.entity.User;
import com.hieu.order_tracking_system.enums.ReturnOrigin;
import com.hieu.order_tracking_system.enums.ReturnReason;
import com.hieu.order_tracking_system.enums.ReturnStatus;
import com.hieu.order_tracking_system.exception.AppException;
import com.hieu.order_tracking_system.exception.ErrorCode;
import com.hieu.order_tracking_system.mapper.ReturnMapper;
import com.hieu.order_tracking_system.respository.OrderRepo;
import com.hieu.order_tracking_system.respository.ReturnRepo;
import com.hieu.order_tracking_system.respository.UserRepo;
import com.hieu.order_tracking_system.service.ReturnService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReturnServiceImp implements ReturnService {

    private final ReturnRepo returnRepo;
    private final OrderRepo orderRepo;
    private final UserRepo userRepo;
    private final ReturnMapper returnMapper;

    // API : Tạo yêu cầu trả hàng
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReturnRes createReturnRequest(String userEmail, CreateReturnReq request) {
        Optional<User> userOpt = userRepo.findByEmail(userEmail);
        if (userOpt.isEmpty()) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }
        User user = userOpt.get();

        Optional<OrderEntity> orderOpt = orderRepo.findById(request.getOrderId());
        if (orderOpt.isEmpty()) {
            throw new AppException(ErrorCode.ORDER_NOT_FOUND);
        }
        OrderEntity order = orderOpt.get();

        if (!order.getUser().getId().equals(user.getId())) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }

        ReturnEntity returnEntity = new ReturnEntity();
        returnEntity.setOrder(order);
        returnEntity.setUser(user);

        try {
            returnEntity.setReason(ReturnReason.valueOf(request.getReason()));
        } catch (IllegalArgumentException e) {
            throw new AppException(ErrorCode.BAD_REQUEST);
        }

        returnEntity.setOriginType(ReturnOrigin.CUSTOMER);
        returnEntity.setStatus(ReturnStatus.REQUESTED);
        returnEntity.setNotes(request.getNotes());
        returnEntity.setRefundAmount(BigDecimal.ZERO);

        returnEntity = returnRepo.save(returnEntity);

        return returnMapper.toReturnRes(returnEntity);
    }

    @Override
    public List<ReturnRes> getReturnsByUserId(String userEmail, String userId) {
        Optional<User> userOpt = userRepo.findByEmail(userEmail);
        if (userOpt.isEmpty()) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }
        User user = userOpt.get();

        if (!user.getId().equals(userId)) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }

        List<ReturnEntity> entities = returnRepo.findByUserId(userId);
        return returnMapper.toReturnResList(entities);
    }

    @Override
    public List<ReturnRes> getReturnsByOrderId(String userEmail, String orderId) {
        List<ReturnEntity> entities = returnRepo.findByOrderId(orderId);
        return returnMapper.toReturnResList(entities);
    }

    @Override
    public PageResponse<ReturnRes> getAllReturns(int page,int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ReturnEntity> entityPage = returnRepo.findAllReturns(pageable);
        List<ReturnRes> dtoList = returnMapper.toReturnResList(entityPage.getContent());

        PageResponse<ReturnRes> pageResponse = new PageResponse<>();
        pageResponse.setItems(dtoList);
        pageResponse.setCurrentPage(entityPage.getNumber());
        pageResponse.setTotalPages(entityPage.getTotalPages());
        pageResponse.setTotalElements(entityPage.getTotalElements());
        pageResponse.setHasNext(entityPage.hasNext());

        return pageResponse;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReturnRes updateReturnStatus(String returnId, String status) {
        Optional<ReturnEntity> returnOpt = returnRepo.findByIdWithDetails(returnId);
        if (returnOpt.isEmpty()) {
            throw new AppException(ErrorCode.NOT_FOUND);
        }
        ReturnEntity returnEntity = returnOpt.get();

        try {
            returnEntity.setStatus(ReturnStatus.valueOf(status));
        } catch (IllegalArgumentException e) {
            throw new AppException(ErrorCode.BAD_REQUEST);
        }

        returnEntity = returnRepo.save(returnEntity);
        return returnMapper.toReturnRes(returnEntity);
    }

    @Override
    public ReturnRes getReturnById(String userEmail, String returnId) {
        Optional<User> userOpt = userRepo.findByEmail(userEmail);
        if (userOpt.isEmpty()) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }
        User user = userOpt.get();

        Optional<ReturnEntity> returnOpt = returnRepo.findByIdWithDetails(returnId);
        if (returnOpt.isEmpty()) {
            throw new AppException(ErrorCode.NOT_FOUND);
        }
        ReturnEntity returnEntity = returnOpt.get();

        if (user.getRole().name().equals("BUYER")) {
            if (!returnEntity.getUser().getId().equals(user.getId())) {
                throw new AppException(ErrorCode.FORBIDDEN);
            }
        }

        return returnMapper.toReturnRes(returnEntity);
    }
}
