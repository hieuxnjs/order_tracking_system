package com.hieu.order_tracking_system.service.impl;

import com.hieu.order_tracking_system.dto.request.AddressRequest;
import com.hieu.order_tracking_system.dto.response.AddressResponse;
import com.hieu.order_tracking_system.entity.Address;
import com.hieu.order_tracking_system.entity.User;
import com.hieu.order_tracking_system.exception.ApplicationException;
import com.hieu.order_tracking_system.exception.ErrorCode;
import com.hieu.order_tracking_system.mapper.AddressMapper;
import com.hieu.order_tracking_system.repository.AddressRepository;
import com.hieu.order_tracking_system.repository.UserRepository;
import com.hieu.order_tracking_system.security.SecurityUtils;
import com.hieu.order_tracking_system.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final AddressMapper addressMapper;

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> getMyAddresses() {
        String userId = SecurityUtils.getCurrentUserId();
        return addressRepository.findAllByUserIdAndDeletedFalseOrderByIsDefaultDescCreatedAtDesc(userId)
                .stream()
                .map(addressMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AddressResponse getMyAddressById(String id) {
        String userId = SecurityUtils.getCurrentUserId();
        Address address = addressRepository.findByIdAndUserIdAndDeletedFalse(id, userId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy địa chỉ"));
        return addressMapper.toResponse(address);
    }

    @Override
    @Transactional
    public AddressResponse createAddress(AddressRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        User user = userRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Tài khoản không tồn tại"));

        boolean hasAnyAddress = addressRepository.existsByUserIdAndDeletedFalse(userId);
        // Địa chỉ đầu tiên của user luôn tự động là mặc định
        boolean shouldBeDefault = !hasAnyAddress || Boolean.TRUE.equals(request.getIsDefault());

        if (shouldBeDefault && hasAnyAddress) {
            addressRepository.clearDefaultByUserId(userId, LocalDateTime.now(), user.getEmail());
        }

        Address address = addressMapper.toEntity(request);
        address.setUser(user);
        address.setIsDefault(shouldBeDefault);

        return addressMapper.toResponse(addressRepository.save(address));
    }

    @Override
    @Transactional
    public AddressResponse updateAddress(String id, AddressRequest request) {
        String userId = SecurityUtils.getCurrentUserId();
        Address address = addressRepository.findByIdAndUserIdAndDeletedFalse(id, userId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy địa chỉ"));

        addressMapper.updateEntity(address, request);

        if (Boolean.TRUE.equals(request.getIsDefault()) && Boolean.FALSE.equals(address.getIsDefault())) {
            addressRepository.clearDefaultByUserId(userId, LocalDateTime.now(), SecurityUtils.getCurrentUserEmail());
            address.setIsDefault(true);
        }

        return addressMapper.toResponse(addressRepository.save(address));
    }

    @Override
    @Transactional
    public AddressResponse setDefaultAddress(String id) {
        String userId = SecurityUtils.getCurrentUserId();
        Address address = addressRepository.findByIdAndUserIdAndDeletedFalse(id, userId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy địa chỉ"));

        if (Boolean.FALSE.equals(address.getIsDefault())) {
            addressRepository.clearDefaultByUserId(userId, LocalDateTime.now(), SecurityUtils.getCurrentUserEmail());
            address.setIsDefault(true);
            address = addressRepository.save(address);
        }

        return addressMapper.toResponse(address);
    }

    @Override
    @Transactional
    public void deleteAddress(String id) {
        String userId = SecurityUtils.getCurrentUserId();
        Address address = addressRepository.findByIdAndUserIdAndDeletedFalse(id, userId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.RESOURCE_NOT_FOUND, "Không tìm thấy địa chỉ"));

        boolean wasDefault = Boolean.TRUE.equals(address.getIsDefault());
        address.setDeleted(true);
        address.setIsDefault(false);
        addressRepository.save(address);

        // Nếu vừa xóa địa chỉ mặc định, tự động chọn địa chỉ mới nhất còn lại làm mặc định
        if (wasDefault) {
            addressRepository.findFirstByUserIdAndIdNotAndDeletedFalseOrderByCreatedAtDesc(userId, id)
                    .ifPresent(nextDefault -> {
                        nextDefault.setIsDefault(true);
                        addressRepository.save(nextDefault);
                    });
        }
    }
}