package com.codehck.BooksWave.Rest;

import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.Entities.MemberLevel;
import com.codehck.BooksWave.Repositories.MemberLevelRepository;
import com.codehck.BooksWave.Repositories.MemberRepository;
import com.codehck.BooksWave.Utils.CONSTENT;
import com.codehck.BooksWave.app.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController("api/v1/memberLevel")
public class MemberLevelController {
    /**
     * Get MemberLevelList
     * Get MemberLevel
     * Create new member Levels
     * update member Levels
     * Delete Member levels
     */
    @Autowired
    private MemberLevelRepository memberLevelRepository;

    @Autowired
    private UserService userService;
    @GetMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getMembers(HttpSession session, @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size){
        // Permission check --> validation --> Fletch memberLevels --> return
        if (!userService.checkPermission(session,"CAN_GET_MEMBERLEVEL",true))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ReqestDTO.ApiResponse<>(false,"NO_PERMISSION",null,0,0,0));

        if (page==null) page = 0;
        if (size==null) size = CONSTENT.DEFAULT_PAGE_SIZE;

        Page<MemberLevel> memberLevels = memberLevelRepository.findAll(PageRequest.of(page,size));

        return ResponseEntity.status(HttpStatus.OK).body(new ReqestDTO.ApiResponse<>(
                true,
                "SUCCESS",
                memberLevels,
                page,
                memberLevels.getTotalPages(),
                memberLevels.getNumberOfElements()
        ));
    }
    @GetMapping("/{mlid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getMember(HttpSession session, @PathVariable @NotNull @Min(0) int mlid){
        //Permission Check --> Fletch memberLevel --> return Error or data
        if (!userService.checkPermission(session,"CAN_GET_MEMBERLEVEL",true))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ReqestDTO.ApiResponse<>(false,"NO_PERMISSION",null,0,0,0));

        Optional<MemberLevel> memberLevel = memberLevelRepository.findById(mlid);
        if (memberLevel.isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ReqestDTO.ApiResponse<>(
                false,
                "NOT_FOUND",
                null,
                0,0,0
        ));

        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(true,"SUCCESS",memberLevel.get(),0,0,1));
    }
    @PostMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> addMemberLevel(HttpSession session, @RequestBody @Valid MemberLevel memberLevel){
        // permission Check --> get Data --> setDelected false --> Add --> send
        if (!userService.checkPermission(session,"CAN_ADD_MEMBERLEVEL",true)) return ReqestDTO.ApiResponse.NO_PERMISSION();

        memberLevel.setDeleted(false);
        memberLevel.setId(null);

        MemberLevel addedLevel = memberLevelRepository.save(memberLevel);
        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(true,"SUCCESS",addedLevel,0,0,1));
    }
    @PutMapping("/{mlid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> updateMemberLevel(HttpSession session,@PathVariable("mlid") @Valid@Min(0) int mlid,@RequestBody @Valid MemberLevel memberLevel){
        //check Permisson --> check is exsist --> update --> send
        if (!userService.checkPermission(session,"CAN_UPDATE_MEMBERLEVEL",true)) return ReqestDTO.ApiResponse.NO_PERMISSION();

        if (memberLevelRepository.findById(mlid).isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.NOT_FOUND,"ENTITY_NOT_FOUND");

        memberLevel.setId(mlid);
        memberLevel.setDeleted(false);
        MemberLevel memberLevel1 = memberLevelRepository.save(memberLevel);
        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(true,"SUCCESS",memberLevel1,0,0,1));
    }

    @DeleteMapping("/{mlid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> deleteMemberLevel(HttpSession session,@PathVariable("mlid") @Valid @Min(0) Integer mlid){
        // check permisson --> check avilability --> check for Active uses --> delete --> send 200OK
        if (!userService.checkPermission(session,"CAN_DELETE_MEMBERLEVEL",true))
            return ReqestDTO.ApiResponse.NO_PERMISSION();

        Optional<MemberLevel> memberLevel = memberLevelRepository.findById(mlid);
        if (memberLevel.isEmpty())
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.NOT_FOUND,"ENTITY_NOT_FOUNd");

        if (!memberLevel.get().getMembers().isEmpty())
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.CONFLICT,"MEMBER_LEVEL_HAVE_"+memberLevel.get().getMembers().size()+"_ACTIVE_MEMBER_CONNECTIONS");

        MemberLevel memberLevel1 = memberLevel.get();
        memberLevel1.setDeleted(true);
        memberLevelRepository.save(memberLevel1);
        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(
                true,
                "SUCCESS",
                Map.of("ID",memberLevel1.getId()),
                0,0,0
        ));
    }
}
