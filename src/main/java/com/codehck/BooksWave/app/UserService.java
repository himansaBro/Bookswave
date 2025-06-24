package com.codehck.BooksWave.app;

import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.Entities.User;
import com.codehck.BooksWave.Repositories.UserRepository;
import com.codehck.BooksWave.Utils.Bus;
import com.codehck.BooksWave.Utils.PasswordHasher;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    /***
     * @Return sets last Login, Look About Bans, Suspends and returns User if passed
     * 1 - No user Found : null
     * 2 - Wrong Password : null
     * 3 - Banned : BannedUntil
     * 4 - suspended : SuspendedAt
     */
    public Bus<User,LocalDateTime> login(ReqestDTO.LoginRequest request){
        /*
         * Username not found
         * Wrong password
         * -found and correct pass
         * --Banned
         * --Suspended
         */
        Optional<User> userOption = userRepository.findByUsername(request.userName());
        //check is valid UserName
        if (userOption.isEmpty()) return new Bus<User,LocalDateTime>().withError(null,1);
        User user = userOption.get();
        //check Password
        if (!user.getPasswordHash().equals(PasswordHasher.hashPassword(request.password(), user.getNonce()))) return new Bus<User,LocalDateTime>().withError(null,2); //No pass
        //Code Banned-Suspended
        if (isBanned(user)) return new Bus<User,LocalDateTime>().withError(user.getBannedUntil(),3);
        if (user.getSuspendedAt()!=null) return new Bus<User,LocalDateTime>().withError(user.getSuspendedAt(),4);
        //return Logged in
        user.setLastLogin(LocalDateTime.now());
        return new Bus<User,LocalDateTime>().of(user);
    }

    /***
     *
     * @param user user Object.
     * @return true if user still banned, False if user not banned
     */
    public boolean isBanned(User user){
        LocalDateTime bannedUntilDate = user.getBannedUntil();
        if (bannedUntilDate==null) return false;
        if (bannedUntilDate.isBefore(LocalDateTime.now())){
            user.setBannedUntil(null);
            userRepository.save(user);
            return false;
        }else {return true;}
    }

    public boolean checkPermission(HttpSession session, String permission, boolean invalidate){
        Integer userID =(Integer) session.getAttribute("me");
        if (userID==null) if (invalidate) {session.invalidate(); return false;} else {return false;}
        Optional<User> userOp = userRepository.findById(userID);
        if (userOp.isEmpty()) if (invalidate) {session.invalidate(); return false;} else {return false;}

        User user = userOp.get();
        String[] permissions = user.getUserLevel().getPermissions().split(",");
        return Arrays.stream(permissions).toList().contains(permission) || user.getUserLevel().getAdmin();
    }

    public String[] SplitPermissions(String permissions) {
        if (permissions!= null){
            if (!permissions.contains(",")) return new String[]{permissions};
            return permissions.split(",");
        }
        return new String[0];
    }
    public String joinPermissions(String[] permissions){
        String out = "";
        for (String perm:permissions){
            out+= perm+",";
        }
        out = out.substring(0,out.length()-1);
        return out;
    }
}
