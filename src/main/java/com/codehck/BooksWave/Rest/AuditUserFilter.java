package com.codehck.BooksWave.Rest;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class AuditUserFilter implements Filter {
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpSession session = request.getSession(false);

        if (session!=null){
            Integer userID = (Integer) session.getAttribute("me");
            AuditContext.set(userID);
        }
        try {
            filterChain.doFilter(request,servletResponse);
        }finally {
            AuditContext.clear();
        }
    }
}
