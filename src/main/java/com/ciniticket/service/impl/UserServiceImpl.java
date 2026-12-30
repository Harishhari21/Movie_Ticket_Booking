package com.ciniticket.service.impl;

import com.ciniticket.dto.LoginDto;
import com.ciniticket.dto.UserRegisterDto;
import com.ciniticket.dto.UserSessionDto;
import com.ciniticket.entity.Role;
import com.ciniticket.entity.User;
import com.ciniticket.entity.Vendor;
import com.ciniticket.enums.RoleName;
import com.ciniticket.exception.UnauthorizedAccessException;
import com.ciniticket.exception.UserNotFoundException;
import com.ciniticket.repository.RoleRepository;
import com.ciniticket.repository.UserRepository;
import com.ciniticket.repository.VendorRepository;
import com.ciniticket.service.UserService;
import com.ciniticket.util.PasswordEncoderUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private VendorRepository vendorRepository;

    @Override
    public User registerCustomer(UserRegisterDto registerDto) {
        if (userRepository.existsByEmail(registerDto.getEmail().trim().toLowerCase())) {
            throw new IllegalArgumentException("Email is already registered. Please login or use a different email.");
        }

        Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseGet(() -> roleRepository.save(new Role(RoleName.ROLE_USER)));

        User user = User.builder()
                .fullName(registerDto.getFullName().trim())
                .email(registerDto.getEmail().trim().toLowerCase())
                .passwordHash(PasswordEncoderUtil.encode(registerDto.getPassword()))
                .phoneNumber(registerDto.getPhoneNumber().trim())
                .cityName(registerDto.getCityName().trim())
                .active(true)
                .blocked(false)
                .roles(Collections.singleton(userRole))
                .build();

        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserSessionDto authenticate(LoginDto loginDto) {
        String email = loginDto.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedAccessException("Invalid email or password."));

        if (!user.isActive()) {
            throw new UnauthorizedAccessException("Your account is deactivated. Please contact support.");
        }

        if (user.isBlocked()) {
            throw new UnauthorizedAccessException("Your account has been blocked by the administrator.");
        }

        if (!PasswordEncoderUtil.matches(loginDto.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedAccessException("Invalid email or password.");
        }

        // Determine primary role
        RoleName primaryRole = RoleName.ROLE_USER;
        if (user.getRoles().stream().anyMatch(r -> r.getName() == RoleName.ROLE_ADMIN)) {
            primaryRole = RoleName.ROLE_ADMIN;
        } else if (user.getRoles().stream().anyMatch(r -> r.getName() == RoleName.ROLE_VENDOR)) {
            primaryRole = RoleName.ROLE_VENDOR;
        }

        UserSessionDto.UserSessionDtoBuilder sessionBuilder = UserSessionDto.builder()
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(primaryRole)
                .selectedCity(user.getCityName());

        if (primaryRole == RoleName.ROLE_VENDOR) {
            vendorRepository.findByUserId(user.getId()).ifPresent(vendor -> {
                sessionBuilder.vendorId(vendor.getId())
                              .businessName(vendor.getBusinessName())
                              .vendorStatus(vendor.getApprovalStatus());
            });
        }

        return sessionBuilder.build();
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllCustomers() {
        return userRepository.findAllCustomers();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> searchCustomers(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllCustomers();
        }
        return userRepository.searchCustomers(keyword.trim());
    }

    @Override
    public void toggleUserBlockStatus(Long userId, boolean block) {
        User user = getUserById(userId);
        user.setBlocked(block);
        userRepository.save(user);
    }

    @Override
    public void toggleUserActiveStatus(Long userId, boolean active) {
        User user = getUserById(userId);
        user.setActive(active);
        userRepository.save(user);
    }
}
