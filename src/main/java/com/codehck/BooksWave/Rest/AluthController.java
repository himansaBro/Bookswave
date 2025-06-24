package com.codehck.BooksWave.Rest;

import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.DTO.ResponseDTO;
import com.codehck.BooksWave.DTO.UserDTO;
import com.codehck.BooksWave.Entities.User;
import com.codehck.BooksWave.Repositories.UserRepository;
import com.codehck.BooksWave.Utils.Bus;
import com.codehck.BooksWave.Utils.CONSTENT;
import com.codehck.BooksWave.Utils.EndpointService;
import com.codehck.BooksWave.Utils.PasswordHasher;
import com.codehck.BooksWave.app.MemberLevelService;
import com.codehck.BooksWave.app.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("api/v1/Session")
public class AluthController {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserService userService;
    @Autowired
    private MemberLevelService memberLevelController;

    @Operation(summary = "Login", description = "Login Endpoint takes 'LoginRequest' as input and Log user in")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Logged in Successfully"),
            @ApiResponse(responseCode = "429", description = "false Login Attempts > MAX_LOGIN_ATTEMPTS"),
            @ApiResponse(responseCode = "401", description = "Invalid Username or password"),
            @ApiResponse(responseCode = "403", description = "Account Banned temporally by Admin"),
            @ApiResponse(responseCode = "410", description = "Permenetly Suspended Account"),
            @ApiResponse(responseCode = "500", description = "server internal Error")
    })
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

    @Operation(summary = "Get Current User", description = "returns current User")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successful"),
            @ApiResponse(responseCode = "401", description = "user have not Active Logged in Session"),
            @ApiResponse(responseCode = "403", description = "Account Banned temporally by Admin"),
            @ApiResponse(responseCode = "410", description = "User Account not found, this logs out current user")
    })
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

    @Operation(summary = "Logs out current User", description = "logs out current user and sends 'redirect:/login' on success")
    @DeleteMapping
    public String logout(HttpSession session){
        session.invalidate();
        return "redirect:/login";
    }
    public record accountUpdate(@NotBlank String AluthPass, String username, String password, String passHint, String recoveryEmail){}
    @Operation(summary = "Update Account Information",description = "this Allow users to update their Account Info. null fields ignore and notNull fields updates in database")
    @PutMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> Login(HttpSession session, @RequestBody @Valid accountUpdate accountUpdate){
        Integer userID = (Integer) session.getAttribute("me");
        Optional<User> userOptional = userRepository.findById(userID);
        if (userOptional.isEmpty()){logout(session);return ReqestDTO.ApiResponse.ERROR(HttpStatus.UNAUTHORIZED,"Account Not Found");}
        User user = userOptional.get();

        if (session.getAttribute("attempts")!=null) if ((Integer) session.getAttribute("attempts")>=CONSTENT.MAX_LOGIN_ATTEMPTS) return ReqestDTO.ApiResponse.ERROR(HttpStatus.TOO_MANY_REQUESTS,"TOO_MANY_LOGIN_ATTEMPTS");
        String hashPass = PasswordHasher.hashPassword(accountUpdate.AluthPass,user.getNonce());
        if (!hashPass.equals(user.getPasswordHash())){
            session.setAttribute("attempts",((session.getAttribute("attempts")!=null)?(Integer) session.getAttribute("attempts"):0)+1);
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.UNAUTHORIZED,"Wrong Password");}

        if (accountUpdate.password!=null) if (!accountUpdate.password.isBlank())
            if (accountUpdate.password.length()<8) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"Password Must contain 8 digits");

        if (accountUpdate.username!=null) if (!accountUpdate.username.isBlank()) user.setUsername(accountUpdate.username);
        if (accountUpdate.password!=null) if (!accountUpdate.password.isBlank()){
            String nonce = PasswordHasher.generateNonce();
            String passHash = PasswordHasher.hashPassword(accountUpdate.password,nonce);
            user.setPasswordHash(passHash);
            user.setNonce(nonce);
        }
        if (accountUpdate.passHint()!=null) if (!accountUpdate.passHint().isBlank()) user.setPassHint(accountUpdate.passHint);
        if (accountUpdate.recoveryEmail!=null) if (!accountUpdate.recoveryEmail.contains("@")) user.setRecoveryEmail(accountUpdate.recoveryEmail);
        userRepository.save(user);
        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(true,"SUCCESS", ResponseDTO.UserDTO.toPrivateDTO(user),0,0,1));
    }
}
