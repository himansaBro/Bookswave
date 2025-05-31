package com.codehck.BooksWave.Entities;

import com.codehck.BooksWave.Repositories.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class beans implements AuditorAware<Integer> {

    private final HttpSession httpSession;

    public beans(HttpSession session){
        httpSession=session;
    }
    @Override
    public Optional<Integer> getCurrentAuditor() {
        return Optional.of((Integer) httpSession.getAttribute("me"));
    }
}
