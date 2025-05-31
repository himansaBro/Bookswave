package com.codehck.BooksWave.Rest;

import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.DTO.UserDTO;
import com.codehck.BooksWave.Entities.User;
import com.codehck.BooksWave.Repositories.UserRepository;
import com.codehck.BooksWave.Utils.Bus;
import com.codehck.BooksWave.Utils.CONSTENT;
import com.codehck.BooksWave.app.MemberLevelService;
import com.codehck.BooksWave.app.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@RestController("api/v1/Session")
public class AluthController {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserService userService;
    @Autowired
    private MemberLevelService memberLevelController;
    @PostMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> Login(HttpSession session, @RequestBody @Valid ReqestDTO.LoginRequest request){
        /**
         * Attempts
         * Get User
         * return Cases+Add Attempt
         * Validate Session
         * return DTO
         */
        //checks for too many attempts
        if ((Integer) session.getAttribute("attempts")!=null) if ((Integer) session.getAttribute("attempts")> CONSTENT.MAX_LOGIN_ATTEMPTS)
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(new ReqestDTO.ApiResponse<>(false,"TOO_MANY_REQUESTS",null,0,0,0));
        //Get User
        Bus<User,LocalDateTime> userBus = userService.login(request);
        //Handle Error
        if (userBus.isError()){
            session.setAttribute("attempts",(Integer)session.getAttribute("attempts")+1);
            if (userBus.getErrCode() == 1 || userBus.getErrCode()==2){
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new ReqestDTO.ApiResponse<>(false,"INVALID_USERNAME_OR_PASSWORD",
                                null,0,0,0));
            }
            //Banned
            if (userBus.getErrCode()==3) return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ReqestDTO.ApiResponse<>(false,"BANNED_ACCOUNT",
                            Map.of("bannedUntil",userBus.getErr()),0,0,0));
            //suspended
            if (userBus.getErrCode()==4) return ResponseEntity.status(HttpStatus.GONE)
                    .body(new ReqestDTO.ApiResponse<>(false,"SUSPENDED_ACCOUNT",
                            Map.of("suspendedOn",userBus.getErr()),0,0,0));
            //Unexpected behavior of UserService.LoginMethod
            return ResponseEntity.internalServerError()
                    .body(new ReqestDTO.ApiResponse<>(false,"Unexpected_Login_Code",
                            userBus.getErrCode(),0,0,0));
        }else if (userBus.isPresent()){
            User user = userBus.getData();
            //<Code>Logging
            session.setAttribute("me",user.getId());
            return ResponseEntity.status(HttpStatus.OK).body(new ReqestDTO.ApiResponse<>(
                    true,
                    "SUCCESS",
                    UserDTO.toDTO(user),
                    0,
                    0,
                    1
            ));
        }
        return ResponseEntity.internalServerError().body(new ReqestDTO.ApiResponse<>(
                false,
                "Unxpected Login Entropy",
                null,
                0,0,0
        ));
    }

    @GetMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> me(HttpSession session){
        Integer userID = (Integer) session.getAttribute("me");
        if (userID == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ReqestDTO.ApiResponse<>(
                    false,
                    "NOT_LOGGED_IN",
                    null,
                    0,0,0
            ));
        }
        Optional<User> user = userRepository.findById(userID);
        if (user.isEmpty()){
            logout(session);
            return ResponseEntity.status(HttpStatus.GONE).body(new ReqestDTO.ApiResponse<>(
                    false,
                    "USER_ACCOUNT_NOT_FOUND",
                    null,
                    0,0,0
            ));
        }
        return ResponseEntity.ok().body(new ReqestDTO.ApiResponse<>(
                true,
                "SUCCESS",
                UserDTO.toDTO(user.get()),
                0,0,1
        ));

    }
    @DeleteMapping
    public String logout(HttpSession session){
        session.invalidate();
        return "redirect:/login";
    }
}
