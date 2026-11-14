package com.hieu.order_tracking_system.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.hieu.order_tracking_system.component.PricingEngine;
import com.hieu.order_tracking_system.dto.PricingResult;
import com.hieu.order_tracking_system.dto.request.DeliveryConfirmReq;
import com.hieu.order_tracking_system.dto.request.DeliveryStatusReq;
import com.hieu.order_tracking_system.dto.request.OrderSummaryReq;
import com.hieu.order_tracking_system.dto.request.PlaceOrderReq;
import com.hieu.order_tracking_system.dto.response.*;
import com.hieu.order_tracking_system.entity.*;
import com.hieu.order_tracking_system.enums.OrderStatus;
import com.hieu.order_tracking_system.enums.PaymentMethod;
import com.hieu.order_tracking_system.enums.PaymentStatus;
import com.hieu.order_tracking_system.exception.AppException;
import com.hieu.order_tracking_system.exception.ErrorCode;
import com.hieu.order_tracking_system.mapper.*;
import com.hieu.order_tracking_system.respository.*;
import com.hieu.order_tracking_system.service.OrderService;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final UserRepo userRepo;
    private final AddressRepo addressRepo;
    private final CartItemRepo cartItemRepo;
    private final CouponRepo couponRepo;
    private final InventoryRepo inventoryRepo;
    private final OrderRepo orderRepo;
    private final OrderItemRepo orderItemRepo;
    private final PaymentRepo paymentRepo;
    private final TrackingLogRepo trackingLogRepo;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final PricingEngine pricingEngine;
    private final OrderTrackingMapper orderTrackingMapper;
    private final OrderAdminMapper orderAdminMapper;
    private final OrderConfirmMapper orderConfirmMapper;
    private final ShipperOrderMapper shipperOrderMapper;
    private final EntityManager entityManager;

    // api tính toán order summary(tạm tính)
    @Override
    public OrderSummaryRes calculateOrderSummary(String email, OrderSummaryReq request) {
        // Xác thực địa chỉ
        Optional<Address> addressOpt = addressRepo.findByIdAndUserEmail(request.getAddressId(), email);
        if (addressOpt.isEmpty()) throw new AppException(ErrorCode.NOT_FOUND);

        // Lấy giỏ hàng
        List<CartItem> selectedItems = cartItemRepo.findByIdItemsAndUserEmail(request.getCartItemIds(), email);
        if (selectedItems.isEmpty() || selectedItems.size() != request.getCartItemIds().size()) {
            throw new AppException(ErrorCode.BAD_REQUEST);
        }

        // Gọi hàm tính tiền
        PricingResult result = pricingEngine.calculatePricing(selectedItems, request.getDiscountCode(), request.getFreeshipCode());

        // mapper
        return orderMapper.toOrderSummaryRes(result);
    }

    // api:place 0rder
    @Override
    @Transactional(rollbackFor = Exception.class)
    public PlaceOrderRes placeOrder(String email, PlaceOrderReq request) {

        Optional<User> userOpt = userRepo.findByEmail(email);
        if (userOpt.isEmpty()) throw new AppException(ErrorCode.USER_NOT_FOUND);
        User user = userOpt.get();

        Optional<Address> addressOpt = addressRepo.findByIdAndUserEmail(request.getAddressId(), email);
        if (addressOpt.isEmpty()) throw new AppException(ErrorCode.NOT_FOUND);
        Address address = addressOpt.get();

        List<CartItem> selectedItems = cartItemRepo.findByIdItemsAndUserEmail(request.getCartItemIds(), email);
        if (selectedItems.isEmpty() || selectedItems.size() != request.getCartItemIds().size()) {
            throw new AppException(ErrorCode.BAD_REQUEST);
        }

        // Trừ tồn kho
        List<Inventory> inventoriesToUpdate = new ArrayList<>();
        // xử lý trace condition
        // C1: ATOMIC UPDATE
        for (CartItem item : selectedItems) {
            String inventoryId = item.getProductVariant().getInventory().getId();
            int updatedRows = inventoryRepo.deductStockAtomic(inventoryId, item.getQuantity());
            if (updatedRows == 0) {
                throw new AppException(ErrorCode.OUT_OF_STOCK);
            }
        }
        // C2: PESSIMISTIC LOCK

//        for (CartItem item : selectedItems) {
//            Inventory lockedInventory = inventoryRepo.findByIdWithPessimisticLock(item.getProductVariant().getInventory().getId())
//                    .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND));
//
//            if (lockedInventory.getQuantityInStock() < item.getQuantity()) {
//                throw new AppException(ErrorCode.OUT_OF_STOCK);
//            }
//            lockedInventory.setQuantityInStock(lockedInventory.getQuantityInStock() - item.getQuantity());
//            inventoriesToUpdate.add(lockedInventory);
//        }
//        inventoryRepo.saveAll(inventoriesToUpdate);

        // C3: OPTIMISTIC LOCK

//        for (CartItem item : selectedItems) {
//            Inventory inventory = item.getProductVariant().getInventory();
//
//            if (inventory.getQuantityInStock() < item.getQuantity()) {
//                throw new AppException(ErrorCode.OUT_OF_STOCK);
//            }
//            inventory.setQuantityInStock(inventory.getQuantityInStock() - item.getQuantity());
//            inventoriesToUpdate.add(inventory);
//        }
//
//        try {
//            inventoryRepo.saveAll(inventoriesToUpdate);
//            inventoryRepo.flush();
//        } catch (org.springframework.orm.ObjectOptimisticLockingFailureException e) {
//            throw new AppException(ErrorCode.SYSTEM_BUSY_PLEASE_TRY_AGAIN);
//        }

        //Tính toán tổng tiền
        PricingResult pricing = pricingEngine.calculatePricing(selectedItems, request.getDiscountCode(), request.getFreeshipCode());

        // Khởi tạo và lưu Hóa đơn
        OrderEntity order = new OrderEntity();
        order.setOrderCode("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setUser(user);
        order.setOrderStatus(OrderStatus.PENDING);
        order.setSubtotal(pricing.getSubtotal());
        order.setDiscountAmount(pricing.getDiscountAmount());
        order.setShippingFee(pricing.getShippingFee());
        order.setGrandTotal(pricing.getGrandTotal());
        // Snapshot địa chỉ
        order.setRecipientName(address.getRecipientName());
        order.setRecipientPhone(address.getRecipientPhone());
        order.setShippingProvinceCity(address.getProvinceCity());
        order.setShippingWardCommune(address.getWardCommune());
        order.setShippingDetail(address.getDetail());
        order.setNote(request.getNote());

        if (pricing.getUsedDiscountCoupon() != null) order.setDiscountCoupon(pricing.getUsedDiscountCoupon());
        if (pricing.getUsedFreeshipCoupon() != null) order.setFreeshipCoupon(pricing.getUsedFreeshipCoupon());

        order = orderRepo.save(order);

        // Tạo OrderItem và Xóa CartItem
        List<OrderItem> orderItemsToSave = new ArrayList<>();
        for (CartItem cartItem : selectedItems) {
            orderItemsToSave.add(orderItemMapper.toOrderItem(cartItem, order));
            cartItem.setDeleted(true);
        }

        orderItemRepo.saveAll(orderItemsToSave);
        cartItemRepo.saveAll(selectedItems);
        inventoryRepo.saveAll(inventoriesToUpdate);

        // Cập nhật lượt sử dụng
        if (pricing.getUsedDiscountCoupon() != null) {
            pricing.getUsedDiscountCoupon().setUsedCount(pricing.getUsedDiscountCoupon().getUsedCount() + 1);
            couponRepo.save(pricing.getUsedDiscountCoupon());
        }
        if (pricing.getUsedFreeshipCoupon() != null) {
            pricing.getUsedFreeshipCoupon().setUsedCount(pricing.getUsedFreeshipCoupon().getUsedCount() + 1);
            couponRepo.save(pricing.getUsedFreeshipCoupon());
        }

        // Lưu giao dịch thanh toán
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(pricing.getGrandTotal());
        if (request.getPaymentMethod().equalsIgnoreCase("COD")) {
            payment.setPaymentMethod(PaymentMethod.COD);
            payment.setPaymentStatus(PaymentStatus.UNPAID);
        } else {
            payment.setPaymentMethod(PaymentMethod.ONLINE);
            payment.setPaymentStatus(PaymentStatus.PENDING);
        }
        paymentRepo.save(payment);

        // Lưu Tracking Log
        TrackingLog log = new TrackingLog();
        log.setOrder(order);
        log.setOldStatus(null);
        log.setNewStatus(OrderStatus.PENDING);
        log.setDescription("Đơn hàng mới được tạo");
        log.setUpdateBy(user);
        trackingLogRepo.save(log);

        return orderMapper.toPlaceOrderRes(order);
    }

    @Override
    public OrderTrackingDetailRes getOrderTrackingDetails(String orderId, String userEmail) {
        Optional<User> userOpt = userRepo.findByEmail(userEmail);
        if (userOpt.isEmpty()) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }
        User user = userOpt.get();
        Optional<OrderEntity> orderOpt = orderRepo.findByIdWithDetails(orderId);
        if (orderOpt.isEmpty()) {
            throw new AppException(ErrorCode.ORDER_NOT_FOUND);
        }
        OrderEntity order = orderOpt.get();

        // kiểm tra quyền
        if (user.getRole().name().equals("BUYER")) {
            if (!order.getUser().getId().equals(user.getId())) {
                throw new AppException(ErrorCode.FORBIDDEN);
            }
        }

        List<OrderItem> items = orderItemRepo.findByOrderId(order.getId());
        List<TrackingLog> logs = trackingLogRepo.findByOrderIdOrderByCreatedAtDesc(order.getId());

        return orderTrackingMapper.toDetailRes(order, items, logs);
    }


    @Override
    public OrderDashboardStatRes getDashboardStats() {
        OrderDashboardStatRes stats = new OrderDashboardStatRes();

        BigDecimal revenue = orderRepo.sumTotalRevenue();
        stats.setTotalRevenue(Objects.requireNonNullElse(revenue, BigDecimal.ZERO));

        stats.setTotalOrders(orderRepo.count());
        stats.setPendingOrders(orderRepo.countPendingOrders());
        stats.setShippingOrders(orderRepo.countShippingOrders());
        stats.setFailedOrders(orderRepo.countFailedOrders());

        return stats;
    }


    @Override
    public PageResponse<OrderAdminListRes> getAdminOrders(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<OrderEntity> entityPage = orderRepo.findAllOrdersForAdmin(pageable);

        List<OrderAdminListRes> dtoList = orderAdminMapper.toAdminListResList(entityPage.getContent());

        PageResponse<OrderAdminListRes> pageResponse = new PageResponse<>();
        pageResponse.setItems(dtoList);
        pageResponse.setCurrentPage(entityPage.getNumber());
        pageResponse.setTotalPages(entityPage.getTotalPages());
        pageResponse.setTotalElements(entityPage.getTotalElements());
        pageResponse.setHasNext(entityPage.hasNext());

        return pageResponse;
    }

    @Override
    @Transactional(readOnly = true)
    public void exportOrdersToExcel(HttpServletResponse response) {
        try (ExcelWriter excelWriter = EasyExcel.write(response.getOutputStream(), OrderExport.class).build()) {

            WriteSheet writeSheet = EasyExcel.writerSheet("Danh sách đơn hàng").build();

            int page = 0;
            int batchSize = 5000;
            Slice<OrderEntity> sliceResult;

            do {
                sliceResult = orderRepo.findAllOrdersForExport(PageRequest.of(page, batchSize));
                List<OrderExport> exportList = new ArrayList<>();
                for (OrderEntity order : sliceResult.getContent()) {
                    exportList.add(orderAdminMapper.toExportDto(order));
                }
                excelWriter.write(exportList, writeSheet);
                page++;
                entityManager.clear();
            } while (sliceResult.hasNext());

        } catch (IOException e) {
            log.error("Lỗi I/O khi xuất file Excel: ", e);
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }


    @Override
    public OrderConfirmStatRes getConfirmationStats() {
        LocalDateTime startOfToday = LocalDateTime.now().toLocalDate().atStartOfDay();
        OrderConfirmStatRes stats = new OrderConfirmStatRes();

        stats.setTotalOrdersToday(orderRepo.countOrdersToday(startOfToday));
        stats.setSuccessfulOrdersToday(orderRepo.countSuccessfulOrdersToday(startOfToday));
        stats.setPendingOrders(orderRepo.countPendingOrders());

        return stats;
    }

    @Override
    public PageResponse<OrderConfirmListRes> getPendingOrders(int page, int size) {

        int pageIndex = (page > 0) ? (page - 1) : 0;
        Pageable pageable = PageRequest.of(pageIndex, size, Sort.by(Sort.Direction.ASC, "createdAt"));
        Page<OrderEntity> orderPage = orderRepo.findPendingOrders(pageable);

        List<OrderConfirmListRes> dtoList = new ArrayList<>();
        for (OrderEntity order : orderPage.getContent()) {
            List<OrderItem> items = orderItemRepo.findByOrderIdWithInventory(order.getId());
            List<Payment> payments = paymentRepo.findByOrderId(order.getId());

            dtoList.add(orderConfirmMapper.toRes(order, items, payments));
        }

        PageResponse<OrderConfirmListRes> response = new PageResponse<>();
        response.setItems(dtoList);
        response.setCurrentPage(orderPage.getNumber());
        response.setTotalPages(orderPage.getTotalPages());
        response.setTotalElements(orderPage.getTotalElements());
        response.setHasNext(orderPage.hasNext());
        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmOrder(String orderId, String actionByUserId) {
        Optional<OrderEntity> opt = orderRepo.findById(orderId);
        if (opt.isEmpty()) throw new AppException(ErrorCode.ORDER_NOT_FOUND);

        OrderEntity order = opt.get();
        if (order.getOrderStatus() != OrderStatus.PENDING) {
            throw new AppException(ErrorCode.BAD_REQUEST);
        }

        // Cập nhật trạng thái thành CONFIRMED (Đã trừ kho từ lúc placeOrder nên không trừ thêm)
        order.setOrderStatus(OrderStatus.CONFIRMED);
        orderRepo.save(order);

        // Lưu lịch sử
        TrackingLog log = new TrackingLog();
        log.setOrder(order);
        log.setOldStatus(OrderStatus.PENDING);
        log.setNewStatus(OrderStatus.CONFIRMED);
        log.setDescription("Đơn hàng đã được xác nhận.");

        Optional<User> actionUser = userRepo.findByEmail(actionByUserId);
        if (actionUser.isPresent()) {
            log.setUpdateBy(actionUser.get());
        }
        trackingLogRepo.save(log);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectOrder(String orderId, String actionByUserId) {
        Optional<OrderEntity> opt = orderRepo.findById(orderId);
        if (opt.isEmpty()) throw new AppException(ErrorCode.ORDER_NOT_FOUND);

        OrderEntity order = opt.get();
        if (order.getOrderStatus() != OrderStatus.PENDING) {
            throw new AppException(ErrorCode.BAD_REQUEST);
        }

        //hoàn kho
        List<OrderItem> items = orderItemRepo.findByOrderIdWithInventory(orderId);
        List<Inventory> inventoriesToUpdate = new ArrayList<>();

        for (OrderItem item : items) {
            if (item.getProductVariant() != null && item.getProductVariant().getInventory() != null) {
                Inventory inv = item.getProductVariant().getInventory();
                inv.setQuantityInStock(inv.getQuantityInStock() + item.getQuantity());
                inventoriesToUpdate.add(inv);
            }
        }

        for (Inventory inv : inventoriesToUpdate) {
            inventoryRepo.save(inv);
        }

        // cập nhật trạng thái
        order.setOrderStatus(OrderStatus.FAILED);
        orderRepo.save(order);

        // lưu log tracking
        TrackingLog log = new TrackingLog();
        log.setOrder(order);
        log.setOldStatus(OrderStatus.PENDING);
        log.setNewStatus(OrderStatus.FAILED);
        log.setDescription("Đơn hàng bị từ chối và đã hoàn lại tồn kho.");

        Optional<User> actionUser = userRepo.findByEmail(actionByUserId);
        if (actionUser.isPresent()) {
            log.setUpdateBy(actionUser.get());
        }

        trackingLogRepo.save(log);
    }

    @Override
    public ShipperOrderRes getOrderForShipper(String scanCode) {
        Optional<OrderEntity> opt = orderRepo.findByOrderCodeOrTrackingNumber(scanCode);
        if (opt.isEmpty()) throw new AppException(ErrorCode.ORDER_NOT_FOUND);

        OrderEntity order = opt.get();
        List<Payment> payments = paymentRepo.findByOrderId(order.getId());
        return shipperOrderMapper.toRes(order, payments);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDeliveryStatus(String orderId, DeliveryStatusReq req, String shipperEmail) {
        Optional<OrderEntity> opt = orderRepo.findById(orderId);
        if (opt.isEmpty()) throw new AppException(ErrorCode.ORDER_NOT_FOUND);
        OrderEntity order = opt.get();

        OrderStatus oldStatus = order.getOrderStatus();
        order.setOrderStatus(req.getStatus());
        orderRepo.save(order);

        TrackingLog log = new TrackingLog();
        log.setOrder(order);
        log.setOldStatus(oldStatus);
        log.setNewStatus(req.getStatus());
        log.setLocation(req.getLocation());

        String desc = "Shipper cập nhật trạng thái giao hàng.";
        if (req.getReason() != null && !req.getReason().isEmpty()) {
            desc = desc + " Lý do: " + req.getReason();
        }
        log.setDescription(desc);

        Optional<User> actionUser = userRepo.findByEmail(shipperEmail);
        if (actionUser.isPresent()) {
            log.setUpdateBy(actionUser.get());
        }

        trackingLogRepo.save(log);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeDelivery(String orderId, DeliveryConfirmReq req, String shipperEmail) {
        Optional<OrderEntity> opt = orderRepo.findById(orderId);
        if (opt.isEmpty()) throw new AppException(ErrorCode.ORDER_NOT_FOUND);
        OrderEntity order = opt.get();

        OrderStatus oldStatus = order.getOrderStatus();
        order.setOrderStatus(OrderStatus.DELIVERED);
        orderRepo.save(order);

        List<Payment> payments = paymentRepo.findByOrderId(order.getId());
        if (payments != null && !payments.isEmpty()) {
            Payment payment = payments.get(0);
            if (payment.getPaymentMethod() == PaymentMethod.COD && payment.getPaymentStatus() == PaymentStatus.UNPAID) {
                payment.setPaymentStatus(PaymentStatus.PAID);
                paymentRepo.save(payment);
            }
        }

        TrackingLog log = new TrackingLog();
        log.setOrder(order);
        log.setOldStatus(oldStatus);
        log.setNewStatus(OrderStatus.DELIVERED);
        log.setLocation(req.getLocation());

        StringBuilder desc = new StringBuilder("Giao hàng thành công.");
        if (req.getProofImageUrl() != null && !req.getProofImageUrl().isEmpty()) {
            desc.append(" [Ảnh đồng kiểm: ").append(req.getProofImageUrl()).append("]");
        }
        if (req.getSignatureImageUrl() != null && !req.getSignatureImageUrl().isEmpty()) {
            desc.append(" [Chữ ký: ").append(req.getSignatureImageUrl()).append("]");
        }
        if (req.getNote() != null && !req.getNote().isEmpty()) {
            desc.append(" Ghi chú: ").append(req.getNote());
        }
        log.setDescription(desc.toString());

        Optional<User> actionUser = userRepo.findByEmail(shipperEmail);
        if (actionUser.isPresent()) {
            log.setUpdateBy(actionUser.get());
        }

        trackingLogRepo.save(log);
    }
}
