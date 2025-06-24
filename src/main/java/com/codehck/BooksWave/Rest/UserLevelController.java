package com.codehck.BooksWave.Rest;

import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.Entities.UserLevel;
import com.codehck.BooksWave.Repositories.UserLevelRepository;
import com.codehck.BooksWave.Utils.CONSTENT;
import com.codehck.BooksWave.Utils.EndpointService;
import com.codehck.BooksWave.app.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("api/v1/userlevel")
public class UserLevelController {

    @Autowired
    private UserService userService;
    @Autowired
    private UserLevelRepository userLevelRepository;

    public record UserLevelRequest(String name, String[] permissions, boolean isAdmin) {}

    @Operation(summary = "Get all user levels", description = "Returns a paginated list of user levels if user has permission.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
    })
    @GetMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getUserLevels(
            HttpSession session,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return EndpointService.GETList(session, userService, userLevelRepository, "CAN_GET_USER", page, size);
    }

    @Operation(summary = "Get user level by ID", description = "Returns user level details for the given ID if found.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved user level"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "User level not found"),
    })
    @GetMapping("/{uid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getUserLevel(
            HttpSession session,
            @PathVariable("uid") @Min(0) @Valid int uid) {
        return EndpointService.GETEntity(session, userService, userLevelRepository, "CAN_GET_USER", uid);
    }

    @Operation(summary = "Create new user level", description = "Creates a new user level if user has permission and data is valid.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User level created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid or missing permissions"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
    })
    @PostMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> createUserLevel(
            HttpSession session,
            @RequestBody @Valid UserLevelRequest userLevelRequest) {
        UserLevel userLevel = new UserLevel(null, userLevelRequest.name(), userService.joinPermissions(userLevelRequest.permissions()), false);

        if (!isPermissionsValid(userLevel.getPermissions()))
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "INVALID_PERMISSIONS");

        return EndpointService.POSTEntity(session, userService, userLevelRepository, "CAN_ADD_USER", userLevel);
    }

    @Operation(summary = "Update existing user level", description = "Updates user level details if user has permission and entity exists.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User level updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid or missing permissions"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "User level not found"),
    })
    @PutMapping("/{uid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> updateUserLevel(
            HttpSession session,
            @PathVariable @Min(0) @Valid int uid,
            @RequestBody UserLevelRequest userLevelRequest) {
        String joinedPermissions = userService.joinPermissions(userLevelRequest.permissions());
        if (!isPermissionsValid(joinedPermissions))
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "INVALID_PERMISSIONS");

        UserLevel userLevel = new UserLevel(uid, userLevelRequest.name(), joinedPermissions, userLevelRequest.isAdmin());
        return EndpointService.PUTEntity(session, userService, userLevelRepository, "CAN_UPDATE_MEMBER", userLevel, uid);
    }

    @Operation(summary = "Delete user level", description = "Soft-deletes the user level if no active connections exist.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User level deleted successfully"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "User level not found"),
            @ApiResponse(responseCode = "409", description = "Cannot delete: user level has associated users"),
    })
    @DeleteMapping("/{uid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> deleteUserLevel(
            HttpSession session,
            @PathVariable @Min(0) @Valid int uid) {

        if (!userService.checkPermission(session, "CAN_DELETE_USERLEVEL", true))
            return ReqestDTO.ApiResponse.NO_PERMISSION();

        Optional<UserLevel> userLevelOpt = userLevelRepository.findById(uid);
        if (userLevelOpt.isEmpty())
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.NOT_FOUND, "ENTITY_NOT_FOUNd");

        UserLevel userLevel = userLevelOpt.get();
        if (!userLevel.getUsers().isEmpty()) {
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.CONFLICT,
                    "USER_LEVEL_HAVE_" + userLevel.getUsers().size() + "_ACTIVE_USER_CONNECTIONS");
        }

        userLevel.setDeleted(true);
        userLevelRepository.save(userLevel);

        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(
                true,
                "SUCCESS",
                Map.of("ID", userLevel.getId()),
                0, 0, 0
        ));
    }

    private boolean isPermissionsValid(String permissions) {
        if (permissions == null || permissions.isBlank()) return false;

        String[] permisisonList = permissions.split(",");
        if (permisisonList.length == 0) return false;

        for (String s : permisisonList) {
            if (!CONSTENT.PERMISSIONS.contains(s)) return false;
        }
        return true;
    }
}