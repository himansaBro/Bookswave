package com.codehck.BooksWave.Rest;

import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.Entities.MemberLevel;
import com.codehck.BooksWave.Entities.UserLevel;
import com.codehck.BooksWave.Repositories.UserLevelRepository;
import com.codehck.BooksWave.Utils.CONSTENT;
import com.codehck.BooksWave.Utils.EndpointService;
import com.codehck.BooksWave.app.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController("api/v1/userlevel")
public class UserLevelController {
    /**
     * GET List
     * get One
     * Create
     * Update
     * Soft-Delete
     */
    @Autowired
    private UserService userService;
    @Autowired
    private UserLevelRepository userLevelRepository;
    @GetMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getUserLevels(HttpSession session, @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size){
        return EndpointService.GETList(session,userService,userLevelRepository,"CAN_GET_USER",page,size);
    }
    @GetMapping("/{uid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getUserLevel(HttpSession session, @PathVariable("uid") @Min(0) @Valid int uid){
        return EndpointService.GETEntity(session,userService,userLevelRepository,"CAN_GET_USER",uid);
    }
    @PostMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> postUserLevel(HttpSession session, @RequestBody @Valid UserLevel userLevel){
        userLevel.setId(null);
        userLevel.setDeleted(false);
        if (!isPermissionsValid(userLevel.getPermissions())) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"INVALID_PERMISSIONS");
        return EndpointService.POSTEntity(session,userService,userLevelRepository,"CAN_ADD_USER",userLevel);
    }
    @PutMapping("/{uid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> PutUserLevel(HttpSession session,@PathVariable @Min(0) @Valid int uid,@RequestBody UserLevel userLevel){
        userLevel.setId(uid);
        userLevel.setDeleted(false);
        if (!isPermissionsValid(userLevel.getPermissions())) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"INVALID_PERMISSIONS");
        return EndpointService.PUTEntity(session,userService,userLevelRepository,"CAN_UPDATE_MEMBER",userLevel,uid);
    }
    @DeleteMapping("/{uid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> DeleteUserLevel(HttpSession session,@PathVariable @Min(0) @Valid int uid){
        //Check permisson --> Look for relations --> Soft Delete -->Return

        if (!userService.checkPermission(session,"CAN_DELETE_USERLEVEL",true))
            return ReqestDTO.ApiResponse.NO_PERMISSION();

        Optional<UserLevel> userLevel = userLevelRepository.findById(uid);
        if (userLevel.isEmpty())
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.NOT_FOUND,"ENTITY_NOT_FOUNd");

        if (!userLevel.get().getUsers().isEmpty())
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.CONFLICT,"USER_LEVEL_HAVE_"+userLevel.get().getUsers().size()+"_ACTIVE_USER_CONNECTIONS");

        UserLevel userLevel1 = userLevel.get();
        userLevel1.setDeleted(true);
        userLevelRepository.save(userLevel1);
        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(
                true,
                "SUCCESS",
                Map.of("ID",userLevel1.getId()),
                0,0,0
        ));
    }

    private boolean isPermissionsValid(String permissions){
        String[] permisisonList = permissions.split(",");
        if (permisisonList.length==0) return false;
        for (String s : permisisonList) {
            if (!CONSTENT.PERMISSIONS.contains(s)) return false;
        }
        return true;
    }
}
