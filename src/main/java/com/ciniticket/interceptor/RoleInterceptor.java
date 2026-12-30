package com.ciniticket.interceptor;

import com.ciniticket.dto.UserSessionDto;
import com.ciniticket.enums.RoleName;
import com.ciniticket.enums.VendorStatus;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RoleInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect("/login?error=auth_required");
            return false;
        }

        UserSessionDto user = (UserSessionDto) session.getAttribute(AuthInterceptor.SESSION_USER_KEY);
        if (user == null) {
            response.sendRedirect("/login?error=auth_required");
            return false;
        }

        String uri = request.getRequestURI();

        // 1. Admin path check
        if (uri.startsWith("/admin")) {
            if (!RoleName.ROLE_ADMIN.equals(user.getRole())) {
                response.sendRedirect("/login?error=unauthorized_admin");
                return false;
            }
        }

        // 2. Vendor path check
        if (uri.startsWith("/vendor")) {
            // Allow access to the vendor pending status page
            if (uri.equals("/vendor/pending") || uri.equals("/vendor/register")) {
                return true;
            }

            if (!RoleName.ROLE_VENDOR.equals(user.getRole())) {
                response.sendRedirect("/login?error=unauthorized_vendor");
                return false;
            }

            // Check vendor approval status
            if (VendorStatus.PENDING.equals(user.getVendorStatus())) {
                response.sendRedirect("/vendor/pending");
                return false;
            } else if (VendorStatus.REJECTED.equals(user.getVendorStatus())) {
                response.sendRedirect("/login?error=vendor_rejected");
                return false;
            } else if (VendorStatus.BLOCKED.equals(user.getVendorStatus())) {
                response.sendRedirect("/login?error=vendor_blocked");
                return false;
            }
        }

        // 3. User / Customer path check
        if (uri.startsWith("/user")) {
            if (!RoleName.ROLE_USER.equals(user.getRole()) && !RoleName.ROLE_ADMIN.equals(user.getRole())) {
                response.sendRedirect("/login?error=unauthorized_user");
                return false;
            }
        }

        return true;
    }
}
