package com.codehck.BooksWave.Rest;

import com.codehck.BooksWave.DTO.BeanHolder;
import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.DTO.UserDTO;
import com.codehck.BooksWave.Entities.User;
import com.codehck.BooksWave.Entities.UserLevel;
import com.codehck.BooksWave.Repositories.UserRepository;
import com.codehck.BooksWave.Utils.EndpointService;
import com.codehck.BooksWave.Utils.PasswordHasher;
import com.codehck.BooksWave.Utils.Validater;
import com.codehck.BooksWave.app.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@RestController
@RequestMapping("api/v1/user")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    // DTO for user update request
    public record UserUpdate(int userLevel, @NotBlank String username,
                             @Length(min = 8) String password, @NotBlank String passHint,
                             @NotBlank String recoveryEmail) {}

    @Operation(summary = "Get all users", description = "Returns a paginated list of users if user has permission.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
    })
    @GetMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getUsers(
            HttpSession session,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return EndpointService.GETList(session, userService, userRepository, "CAN_GET_USER", page, size);
    }

    @Operation(summary = "Get user by ID", description = "Returns user details for the given ID if found.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved user"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "User not found"),
    })
    @GetMapping("/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getUser(
            HttpSession session,
            @PathVariable @Min(0) @Valid int iid) {
        return EndpointService.GETEntity(session, userService, userRepository, "CAN_GET_USER", iid);
    }

    @Operation(summary = "Create new user", description = "Creates a new user if user has permission and data is valid.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed or email invalid"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "409", description = "Username already exists"),
    })
    @PostMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> createUser(
            HttpSession session,
            @RequestBody @Valid UserUpdate userUpdate) {

        if (!BeanHolder.instance().userLevelRepository.existsById(userUpdate.userLevel())) {
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "UserLevel_Not_Found");
        }

        if (userRepository.findByUsername(userUpdate.username().toLowerCase()).isPresent()) {
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.CONFLICT, "User Already Exists");
        }

        if (!Validater.validateEmail(userUpdate.recoveryEmail())) {
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "EMAIL_NOT_VALID");
        }

        String nonce = PasswordHasher.generateNonce();
        String passHash = PasswordHasher.hashPassword(userUpdate.password(), nonce);

        User user = new User(null,
                BeanHolder.instance().userLevelRepository.findById(userUpdate.userLevel()).get(),
                userUpdate.username(),
                passHash,
                nonce,
                userUpdate.passHint(),
                userUpdate.recoveryEmail());

        return EndpointService.POSTEntity(session, userService, userRepository, "CAN_ADD_USER", user);
    }

    @Operation(summary = "Update existing user", description = "Updates user details if user has permission and user exists.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User updated successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed or email invalid"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "User level not found"),
            @ApiResponse(responseCode = "409", description = "Username already exists"),
    })
    @PutMapping("/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> updateUser(
            HttpSession session,
            @PathVariable @Min(0) @Valid int iid,
            @RequestBody UserUpdate userUpdate) {

        if (!BeanHolder.instance().userLevelRepository.existsById(userUpdate.userLevel())) {
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "UserLevel_Not_Found");
        }

        if (userRepository.findByUsername(userUpdate.username().toLowerCase()).isPresent()) {
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.CONFLICT, "User Already Exists");
        }

        if (!Validater.validateEmail(userUpdate.recoveryEmail())) {
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "EMAIL_NOT_VALID");
        }

        String nonce = PasswordHasher.generateNonce();
        String passHash = PasswordHasher.hashPassword(userUpdate.password(), nonce);

        User user = new User(iid,
                BeanHolder.instance().userLevelRepository.findById(userUpdate.userLevel()).get(),
                userUpdate.username(),
                passHash,
                nonce,
                userUpdate.passHint(),
                userUpdate.recoveryEmail());

        return EndpointService.PUTEntity(session, userService, userRepository, "CAN_UPDATE_USER", user, iid);
    }

    @Operation(summary = "Delete user", description = "Soft-deletes a user account.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User deleted successfully"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "User not found"),
    })
    @DeleteMapping("/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> deleteUser(
            HttpSession session,
            @PathVariable @Min(0) @Valid int iid) {

        if (!userService.checkPermission(session, "CAN_DELETE_USER", true))
            return ReqestDTO.ApiResponse.NO_PERMISSION();

        Optional<User> delUser = userRepository.findById(iid);
        if (delUser.isEmpty())
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.NOT_FOUND, "User Not found!");

        User dU = delUser.get();
        dU.setSuspendedAt(LocalDateTime.now());
        userRepository.save(dU);

        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(
                true, "SUCCESS", UserDTO.toDTO(dU), 0, 0, 1));
    }

    @Operation(summary = "Setup Admin Account", description = "One-time admin setup endpoint for first-time installation.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Admin account created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid secret key or bad request"),
            @ApiResponse(responseCode = "409", description = "Admin already exists"),
            @ApiResponse(responseCode = "418", description = "Teapot response for invalid access attempts"),
    })
    @PostMapping("/setup/CreateAdmin/{SecretKey}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> createAdminSetup(
            HttpSession session,
            @PathVariable @NotBlank @Valid String SecretKey,
            @RequestBody UserUpdate userUpdate) {

        String[] jokes = new String[]{
                "nah, I did win",
                "Give up, you can't brute force this",
                "haa.... What a Waste of time",
                "Want Cookie for your effort?",
                "c'mon... this endpoint isn't hackable",
                "are you understand English?",
                "man... you bruteforceing a key that got more than one trillion possibilities. give up..",
                "Still don't believe me don't ya?",
                "I'm looking at someone who basically blessing for luck...",
                "it don't happen, just give up",
                "...",
                "still didn't gave up?",
                "umm... maybe i will report this to Himansa..",
                "Do i?",
                "ok ok...maybe have it your way, at least i got something to laugh on in boring server room",
                "maybe i will save you in a text file as a prize for your effort",
                "okey... go on, luck still not in your side...",
                "nope, it's wrong",
                "it's also wrong..",
                "Wrong Wrong Wrong...hehee..",
                "Wroong..",
                "Admin Access Granted! \n\n\n\n just kidding... you not even close to it."
        };

        if (!SecretKey.equals("SEKJBCW3847TVC9GTNOVVHBOV8WN475NECOHG84H3")) {
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.I_AM_A_TEAPOT,
                    jokes[new Random().nextInt(jokes.length)]);
        }

        System.out.println("[Warn] Admin Setup Access Detected!");

        if (!(userRepository.count() == 0 && BeanHolder.instance().userLevelRepository.count() == 0)) {
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.IM_USED, "Nope, nothing here.");
        }

        UserLevel userLevel = new UserLevel(null, "SYS_ADMIN_LEVEL", "", true);
        userLevel = BeanHolder.instance().userLevelRepository.save(userLevel);

        String nonce = PasswordHasher.generateNonce();
        String passHash = PasswordHasher.hashPassword(userUpdate.password(), nonce);

        User user = new User(null,
                userLevel,
                userUpdate.username(),
                passHash,
                nonce,
                userUpdate.passHint(),
                userUpdate.recoveryEmail());


        user = userRepository.save(user);
        user.setCreatedByID(user.getId());
        user.setUpdatedByID(user.getId());
        user=userRepository.save(user);

        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(
                true, "ADMIN_CREATED", user, 0, 0, 1));
    }
}