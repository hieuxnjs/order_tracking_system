package com.hieu.order_tracking_system.service;

import com.hieu.order_tracking_system.dto.request.AddressRequest;
import com.hieu.order_tracking_system.dto.response.AddressResponse;

import java.util.List;

public interface AddressService {
    List<AddressResponse> getMyAddresses();
    AddressResponse getMyAddressById(String id);
    AddressResponse createAddress(AddressRequest request);
    AddressResponse updateAddress(String id, AddressRequest request);
    AddressResponse setDefaultAddress(String id);
    void deleteAddress(String id);
}