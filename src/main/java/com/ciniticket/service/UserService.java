package com.ciniticket.service;

import com.ciniticket.dto.LoginDto;
import com.ciniticket.dto.UserRegisterDto;
import com.ciniticket.dto.UserSessionDto;
import com.ciniticket.entity.User;

import java.util.List;

public interface UserService {
    User registerCustomer(UserRegisterDto registerDto);
    UserSessionDto authenticate(LoginDto loginDto);
    User getUserById(Long userId);
    List<User> getAllCustomers();
    List<User> searchCustomers(String keyword);
    void toggleUserBlockStatus(Long userId, boolean block);
    void toggleUserActiveStatus(Long userId, boolean active);
    void requestPasswordResetOtp(String email);
    void resetPasswordWithOtp(String email, String otp, String newPassword);
}
