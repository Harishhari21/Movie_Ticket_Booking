package com.ciniticket.service.impl;

import com.ciniticket.dto.VendorRegisterDto;
import com.ciniticket.entity.Role;
import com.ciniticket.entity.User;
import com.ciniticket.entity.Vendor;
import com.ciniticket.enums.RoleName;
import com.ciniticket.enums.VendorStatus;
import com.ciniticket.exception.VendorNotFoundException;
import com.ciniticket.repository.RoleRepository;
import com.ciniticket.repository.UserRepository;
import com.ciniticket.repository.VendorRepository;
import com.ciniticket.service.VendorService;
import com.ciniticket.util.PasswordEncoderUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
@Transactional
public class VendorServiceImpl implements VendorService {

    @Autowired
    private VendorRepository vendorRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Override
    public Vendor registerVendor(VendorRegisterDto dto) {
        if (userRepository.existsByEmail(dto.getEmail().trim().toLowerCase())) {
            throw new IllegalArgumentException("Email is already registered. Please login or use a different email.");
        }

        Role vendorRole = roleRepository.findByName(RoleName.ROLE_VENDOR)
                .orElseGet(() -> roleRepository.save(new Role(RoleName.ROLE_VENDOR)));

        User user = User.builder()
                .fullName(dto.getFullName().trim())
                .email(dto.getEmail().trim().toLowerCase())
                .passwordHash(PasswordEncoderUtil.encode(dto.getPassword()))
                .phoneNumber(dto.getPhoneNumber().trim())
                .active(true)
                .blocked(false)
                .roles(Collections.singleton(vendorRole))
                .build();

        User savedUser = userRepository.save(user);

        Vendor vendor = Vendor.builder()
                .user(savedUser)
                .businessName(dto.getBusinessName().trim())
                .businessRegistrationNo(dto.getBusinessRegistrationNo().trim())
                .contactPersonPhone(dto.getPhoneNumber().trim())
                .businessAddress(dto.getBusinessAddress().trim())
                .approvalStatus(VendorStatus.PENDING)
                .build();

        return vendorRepository.save(vendor);
    }

    @Override
    @Transactional(readOnly = true)
    public Vendor getVendorById(Long vendorId) {
        return vendorRepository.findById(vendorId)
                .orElseThrow(() -> new VendorNotFoundException("Vendor not found with id: " + vendorId));
    }

    @Override
    @Transactional(readOnly = true)
    public Vendor getVendorByUserId(Long userId) {
        return vendorRepository.findByUserId(userId)
                .orElseThrow(() -> new VendorNotFoundException("No vendor profile associated with user id: " + userId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vendor> getAllVendors() {
        return vendorRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vendor> getPendingVendors() {
        return vendorRepository.findByApprovalStatus(VendorStatus.PENDING);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vendor> searchVendors(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllVendors();
        }
        return vendorRepository.searchVendors(keyword.trim());
    }

    @Override
    public void updateVendorStatus(Long vendorId, VendorStatus status, String adminRemarks) {
        Vendor vendor = getVendorById(vendorId);
        vendor.setApprovalStatus(status);
        if (adminRemarks != null && !adminRemarks.trim().isEmpty()) {
            vendor.setAdminRemarks(adminRemarks.trim());
        }
        vendorRepository.save(vendor);
    }
}
