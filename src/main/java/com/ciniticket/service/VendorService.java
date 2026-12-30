package com.ciniticket.service;

import com.ciniticket.dto.VendorRegisterDto;
import com.ciniticket.entity.Vendor;
import com.ciniticket.enums.VendorStatus;

import java.util.List;

public interface VendorService {
    Vendor registerVendor(VendorRegisterDto dto);
    Vendor getVendorById(Long vendorId);
    Vendor getVendorByUserId(Long userId);
    List<Vendor> getAllVendors();
    List<Vendor> getPendingVendors();
    List<Vendor> searchVendors(String keyword);
    void updateVendorStatus(Long vendorId, VendorStatus status, String adminRemarks);
}
