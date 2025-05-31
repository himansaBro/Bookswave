package com.codehck.BooksWave.app;

import com.codehck.BooksWave.Entities.User;
import com.codehck.BooksWave.Entities.UserLevel;
import com.codehck.BooksWave.Repositories.UserLevelRepository;
import com.codehck.BooksWave.Repositories.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class MemberLevelService {

    @Autowired
    private UserLevelRepository userLevelRepository;
    @Autowired
    private UserRepository userRepository;
    public boolean hasPermission(HttpSession session,String permission){
        Optional<User> user= userRepository.findById((Integer) session.getAttribute("me"));
        if (user.isEmpty()) return false;
        UserLevel userLevel = user.get().getUserLevel();
        String[] permissons = userLevel.getPermissions().split(",");
        List<String> per = Arrays.stream(permissons).toList();
        return per.contains(permission.toUpperCase());
    }

}
