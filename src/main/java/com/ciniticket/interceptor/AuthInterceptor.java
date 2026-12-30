package com.ciniticket.interceptor;

import com.ciniticket.dto.UserSessionDto;
import com.ciniticket.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String SESSION_USER_KEY = "LOGGED_IN_USER";

    @Autowired
    private UserRepository userRepository;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        UserSessionDto user = (session != null) ? (UserSessionDto) session.getAttribute(SESSION_USER_KEY) : null;

        if (user == null) {
            String requestUri = request.getRequestURI();
            String queryString = request.getQueryString();
            String redirectUrl = queryString != null ? requestUri + "?" + queryString : requestUri;

            if (session == null) {
                session = request.getSession(true);
            }
            session.setAttribute("REDIRECT_AFTER_LOGIN", redirectUrl);
            response.sendRedirect("/login?error=auth_required");
            return false;
        }

        // Detect stale sessions after server restarts
        if (!userRepository.existsById(user.getUserId())) {
            session.invalidate();
            response.sendRedirect("/login?error=session_expired");
            return false;
        }

        return true;
    }
}
