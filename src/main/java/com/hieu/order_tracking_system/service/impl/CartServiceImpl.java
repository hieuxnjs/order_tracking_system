package com.hieu.order_tracking_system.service.impl;

import com.hieu.order_tracking_system.dto.request.AddToCartRequest;
import com.hieu.order_tracking_system.dto.request.CheckoutPreviewRequest;
import com.hieu.order_tracking_system.dto.request.UpdateCartItemRequest;
import com.hieu.order_tracking_system.dto.response.*;
import com.hieu.order_tracking_system.entity.*;
import com.hieu.order_tracking_system.enums.CarrierCode;
import com.hieu.order_tracking_system.enums.CouponCategory;
import com.hieu.order_tracking_system.enums.DiscountType;
import com.hieu.order_tracking_system.exception.ApplicationException;
import com.hieu.order_tracking_system.exception.ErrorCode;
import com.hieu.order_tracking_system.mapper.CartMapper;
import com.hieu.order_tracking_system.repository.*;
import com.hieu.order_tracking_system.security.SecurityUtils;
import com.hieu.order_tracking_system.service.CartService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.math3.analysis.function.Add;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductVariantRepository productVariantRepository;
    private final UserRepository userRepository;
    private final CartMapper cartMapper;
    private final AddressRepository addressRepository;
    private final CouponRepository couponRepository;

    @Override
    @Transactional
    public CartResponse getMyCart() {
        Cart cart = getOrCreateCurrentUserCart();
        return buildCartResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse addToCart(AddToCartRequest request) {
        Cart cart = getOrCreateCurrentUserCart();

        ProductVariant variant = productVariantRepository
                .findActiveByIdWithProduct(request.getProductVariantId())
                .orElseThrow(() -> new ApplicationException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Biến thể sản phẩm không tồn tại hoặc đã ngừng kinh doanh"
                ));

        Optional<CartItem> existingOpt = cartItemRepository
                .findByCartIdAndProductVariantId(cart.getId(), variant.getId());

        if (existingOpt.isPresent()) {
            CartItem item = existingOpt.get();
            int newQuantity = Boolean.TRUE.equals(item.getDeleted())
                    ? request.getQuantity()
                    : item.getQuantity() + request.getQuantity();

            validateStock(variant, newQuantity);

            // Khôi phục bản ghi nếu trước đó đã xóa mềm (tránh lỗi Duplicate entry uk_cart_variant)
            item.setDeleted(false);
            item.setQuantity(newQuantity);
            cartItemRepository.save(item);
        } else {
            validateStock(variant, request.getQuantity());

            CartItem newItem = CartItem.builder()
                    .cart(cart)
                    .productVariant(variant)
                    .quantity(request.getQuantity())
                    .build();
            cartItemRepository.save(newItem);
        }

        return buildCartResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse updateCartItemQuantity(String cartItemId, UpdateCartItemRequest request) {
        String userId = SecurityUtils.getCurrentUserId();

        CartItem item = cartItemRepository.findActiveByIdAndUserIdWithProduct(cartItemId, userId)
                .orElseThrow(() -> new ApplicationException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Không tìm thấy sản phẩm này trong giỏ hàng của bạn"
                ));

        ProductVariant variant = item.getProductVariant();
        if (Boolean.TRUE.equals(variant.getDeleted()) || Boolean.TRUE.equals(variant.getProduct().getDeleted())) {
            throw new ApplicationException(
                    ErrorCode.RESOURCE_NOT_FOUND,
                    "Sản phẩm đã ngừng kinh doanh, vui lòng xóa khỏi giỏ hàng"
            );
        }

        validateStock(variant, request.getQuantity());

        item.setQuantity(request.getQuantity());
        cartItemRepository.save(item);

        Cart cart = getOrCreateCurrentUserCart();
        return buildCartResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse removeCartItem(String cartItemId) {
        String userId = SecurityUtils.getCurrentUserId();

        CartItem item = cartItemRepository.findActiveByIdAndUserIdWithProduct(cartItemId, userId)
                .orElseThrow(() -> new ApplicationException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Không tìm thấy sản phẩm này trong giỏ hàng của bạn"
                ));

        item.setDeleted(true);
        cartItemRepository.save(item);

        Cart cart = getOrCreateCurrentUserCart();
        return buildCartResponse(cart);
    }

    @Override
    @Transactional
    public void clearMyCart() {
        Cart cart = getOrCreateCurrentUserCart();
        cartItemRepository.softDeleteAllByCartId(
                cart.getId(),
                LocalDateTime.now(),
                SecurityUtils.getCurrentUserEmail()
        );
    }

    private Cart getOrCreateCurrentUserCart() {
        String userId = SecurityUtils.getCurrentUserId();
        return cartRepository.findByUserIdAndDeletedFalse(userId)
                .orElseGet(() -> {
                    User user = userRepository.findByIdAndDeletedFalse(userId)
                            .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Tài khoản không tồn tại"));
                    return cartRepository.save(Cart.builder().user(user).build());
                });
    }

    private void validateStock(ProductVariant variant, int requestedQuantity) {
        if (requestedQuantity > variant.getQuantityInStock()) {
            throw new ApplicationException(
                    ErrorCode.OUT_OF_STOCK,
                    String.format(
                            "Sản phẩm '%s - %s' chỉ còn %d sản phẩm trong kho",
                            variant.getProduct().getName(),
                            variant.getVariantName(),
                            variant.getQuantityInStock()
                    )
            );
        }
    }

    private CartResponse buildCartResponse(Cart cart) {
        List<CartItem> activeItems = cartItemRepository.findActiveItemsWithProductByCartId(cart.getId());

        List<CartItemResponse> itemResponses = activeItems.stream()
                .map(cartMapper::toCartItemResponse)
                .toList();

        int totalQuantity = 0;
        int totalWeightGram = 0;
        BigDecimal subtotal = BigDecimal.ZERO;

        for (CartItemResponse item : itemResponses) {
            totalQuantity += item.getQuantity();
            totalWeightGram += (item.getWeightGram() != null ? item.getWeightGram() : 0) * item.getQuantity();
            subtotal = subtotal.add(item.getLineSubtotal());
        }

        return CartResponse.builder()
                .cartId(cart.getId())
                .items(itemResponses)
                .totalItems(itemResponses.size())
                .totalQuantity(totalQuantity)
                .totalWeightGram(totalWeightGram)
                .subtotal(subtotal)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public CheckoutPreviewResponse previewCheckout(CheckoutPreviewRequest request) {
        String userId = SecurityUtils.getCurrentUserId();

        // 1. Loại bỏ ID trùng lặp và truy vấn đúng các sản phẩm được tick của user hiện tại
        Set<String> uniqueItemIds = new LinkedHashSet<>(request.getCartItemIds());
        List<CartItem> selectedItems = cartItemRepository
                .findActiveItemsByIdsAndUserIdWithProduct(uniqueItemIds, userId);

        if (selectedItems.size() != uniqueItemIds.size()) {
            throw new ApplicationException(
                    ErrorCode.RESOURCE_NOT_FOUND,
                    "Một hoặc nhiều sản phẩm được chọn không tồn tại trong giỏ hàng của bạn"
            );
        }

        // 2. Xác thực trạng thái kinh doanh & tồn kho của từng sản phẩm được chọn
        List<CartItemResponse> itemResponses = new ArrayList<>();
        int totalQuantity = 0;
        int totalWeightGram = 0;
        BigDecimal subtotal = BigDecimal.ZERO;

        for (CartItem item : selectedItems) {
            ProductVariant variant = item.getProductVariant();
            if (Boolean.TRUE.equals(variant.getDeleted()) || Boolean.TRUE.equals(variant.getProduct().getDeleted())) {
                throw new ApplicationException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Sản phẩm '" + variant.getProduct().getName() + "' đã ngừng kinh doanh"
                );
            }
            validateStock(variant, item.getQuantity());

            CartItemResponse response = cartMapper.toCartItemResponse(item);
            itemResponses.add(response);

            totalQuantity += item.getQuantity();
            totalWeightGram += (variant.getWeightGram() != null ? variant.getWeightGram() : 0) * item.getQuantity();
            subtotal = subtotal.add(response.getLineSubtotal());
        }

        // 3. Xác định địa chỉ giao hàng (lấy theo addressId nếu có, ngược lại lấy địa chỉ mặc định)
        Address shippingAddress = resolveShippingAddress(userId, request.getAddressId());

        // 4. Chọn đơn vị vận chuyển (nếu khách chưa chọn thì tự động lấy hãng rẻ nhất theo tổng trọng lượng)
        final int finalWeight = totalWeightGram;
        CarrierCode selectedCarrier = request.getCarrierCode() != null
                ? request.getCarrierCode()
                : Arrays.stream(CarrierCode.values())
                .min(Comparator.comparing(c -> c.calculateShippingFee(finalWeight)))
                .orElse(CarrierCode.GHTK);

        BigDecimal shippingFee = selectedCarrier.calculateShippingFee(finalWeight);
        LocalDate estimatedDeliveryDate = LocalDate.now().plusDays(selectedCarrier.getEstimatedDays());

        List<CarrierOptionResponse> carrierOptions = Arrays.stream(CarrierCode.values())
                .map(c -> CarrierOptionResponse.builder()
                        .carrierCode(c)
                        .displayName(c.getDisplayName())
                        .shippingFee(c.calculateShippingFee(finalWeight))
                        .estimatedDeliveryDate(LocalDate.now().plusDays(c.getEstimatedDays()))
                        .selected(c == selectedCarrier)
                        .build())
                .toList();

        // 5. Tính giảm giá từ coupon (tạm tính - không ghi vào DB)
        BigDecimal discountAmount = BigDecimal.ZERO;
        String appliedDiscountCode = null;
        if (StringUtils.hasText(request.getDiscountCouponCode())) {
            Coupon discountCoupon = validateCouponForPreview(
                    request.getDiscountCouponCode(), CouponCategory.DISCOUNT, subtotal
            );
            discountAmount = calculateCouponDiscount(discountCoupon, subtotal);
            appliedDiscountCode = discountCoupon.getCode();
        }

        BigDecimal shippingDiscountAmount = BigDecimal.ZERO;
        String appliedFreeshipCode = null;
        if (StringUtils.hasText(request.getFreeshipCouponCode())) {
            Coupon freeshipCoupon = validateCouponForPreview(
                    request.getFreeshipCouponCode(), CouponCategory.FREESHIP, subtotal
            );
            shippingDiscountAmount = calculateCouponDiscount(freeshipCoupon, shippingFee);
            appliedFreeshipCode = freeshipCoupon.getCode();
        }

        // 6. Tổng thanh toán = Tiền hàng - Giảm giá + (Phí ship - Giảm phí ship), không âm
        BigDecimal netShippingFee = shippingFee.subtract(shippingDiscountAmount).max(BigDecimal.ZERO);
        BigDecimal grandTotal = subtotal.subtract(discountAmount).add(netShippingFee).max(BigDecimal.ZERO);

        return CheckoutPreviewResponse.builder()
                .selectedItems(itemResponses)
                .shippingAddress(toAddressResponse(shippingAddress))
                .selectedCarrier(selectedCarrier)
                .estimatedDeliveryDate(estimatedDeliveryDate)
                .carrierOptions(carrierOptions)
                .totalQuantity(totalQuantity)
                .totalWeightGram(finalWeight)
                .appliedDiscountCouponCode(appliedDiscountCode)
                .appliedFreeshipCouponCode(appliedFreeshipCode)
                .subtotal(subtotal)
                .discountAmount(discountAmount)
                .shippingFee(shippingFee)
                .shippingDiscountAmount(shippingDiscountAmount)
                .grandTotal(grandTotal)
                .build();
    }

    private Address resolveShippingAddress(String userId, String addressId) {
        if (StringUtils.hasText(addressId)) {
            return addressRepository.findByIdAndUserIdAndDeletedFalse(addressId, userId)
                    .orElseThrow(() -> new ApplicationException(
                            ErrorCode.RESOURCE_NOT_FOUND,
                            "Không tìm thấy địa chỉ giao hàng được chọn"
                    ));
        }
        return addressRepository.findFirstByUserIdAndIsDefaultTrueAndDeletedFalse(userId).orElse(null);
    }

    private AddressResponse toAddressResponse(Address address) {
        if (address == null) {
            return null;
        }
        return AddressResponse.builder()
                .id(address.getId())
                .recipientName(address.getRecipientName())
                .recipientPhone(address.getRecipientPhone())
                .provinceCity(address.getProvinceCity())
                .wardCommune(address.getWardCommune())
                .detail(address.getDetail())
                .isDefault(address.getIsDefault())
                .build();
    }

    private Coupon validateCouponForPreview(String rawCode, CouponCategory expectedCategory, BigDecimal subtotal) {
        Coupon coupon = couponRepository.findByCodeIgnoreCaseAndDeletedFalse(rawCode.trim())
                .orElseThrow(() -> new ApplicationException(
                        ErrorCode.COUPON_NOT_FOUND,
                        "Mã giảm giá '" + rawCode + "' không tồn tại"
                ));

        if (coupon.getCouponCategory() != expectedCategory) {
            throw new ApplicationException(
                    ErrorCode.VALIDATION_FAILED,
                    "Mã '" + coupon.getCode() + "' không thuộc loại " + expectedCategory.name()
            );
        }

        LocalDateTime now = LocalDateTime.now();
        if ((coupon.getStartAt() != null && now.isBefore(coupon.getStartAt()))
                || (coupon.getExpiredAt() != null && now.isAfter(coupon.getExpiredAt()))) {
            throw new ApplicationException(ErrorCode.COUPON_EXPIRED);
        }

        if (coupon.getMaxUsage() > 0 && coupon.getUsedCount() >= coupon.getMaxUsage()) {
            throw new ApplicationException(ErrorCode.COUPON_USAGE_EXCEEDED);
        }

        if (subtotal.compareTo(coupon.getMinOrderValue()) < 0) {
            throw new ApplicationException(
                    ErrorCode.COUPON_MIN_ORDER_NOT_MET,
                    "Đơn hàng cần tối thiểu " + coupon.getMinOrderValue() + " để dùng mã " + coupon.getCode()
            );
        }

        return coupon;
    }

    private BigDecimal calculateCouponDiscount(Coupon coupon, BigDecimal baseAmount) {
        BigDecimal rawDiscount;
        if (coupon.getDiscountType() == DiscountType.PERCENT) {
            rawDiscount = baseAmount
                    .multiply(coupon.getDiscountValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            if (coupon.getMaxDiscountAmount() != null && rawDiscount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
                rawDiscount = coupon.getMaxDiscountAmount();
            }
        } else {
            rawDiscount = coupon.getDiscountValue();
        }
        return rawDiscount.min(baseAmount).max(BigDecimal.ZERO);
    }
}