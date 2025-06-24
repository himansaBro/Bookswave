package com.codehck.BooksWave.Utils;

import com.codehck.BooksWave.Rest.AuditContext;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Optional;
@Component("httpSessionAuditorAware")
public class AuditBean implements AuditorAware<Integer> {
    @Override
    public Optional<Integer> getCurrentAuditor() {
        System.out.println("-------------------------------AuditerManager Called-----------------------------");
        return Optional.ofNullable(AuditContext.getCurrentUser());
    }
}