package com.cdrc.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

import com.cdrc.model.NGO;

public class SecurityConfig implements Filter {
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false);
        String path = httpRequest.getRequestURI();
        
        // Public routes that don't need authentication
        if (path.startsWith("/login") || 
            path.startsWith("/register") ||
            path.startsWith("/static/") ||
            path.startsWith("/css/") ||
            path.startsWith("/js/") ||
            path.equals("/")) {
            chain.doFilter(request, response);
            return;
        }
        
        // Admin routes protection
        if (path.startsWith("/admin") || path.contains("admindashboard")) {
            if (session == null || session.getAttribute("admin") == null) {
                httpResponse.sendRedirect("/login.html?error=admin_required");
                return;
            }
        }
        
        // NGO routes protection
        if (path.startsWith("/ngo")) {
            if (session == null || session.getAttribute("ngo") == null) {
                httpResponse.sendRedirect("/ngo/login?error=login_required");
                return;
            }
            
            // Additional check for NGO approval status
            if (path.startsWith("/ngo/dashboard") && 
                session.getAttribute("ngo") != null) {
                NGO ngo = (NGO) session.getAttribute("ngo");
                if (ngo.getStatus() != NGO.ApprovalStatus.APPROVED) {
                    httpResponse.sendRedirect("/ngo/login?error=not_approved");
                    return;
                }
            }
        }
        
        chain.doFilter(request, response);
    }
}