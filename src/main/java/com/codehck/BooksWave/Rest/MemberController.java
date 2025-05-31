package com.codehck.BooksWave.Rest;

import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.Entities.Member;
import com.codehck.BooksWave.Repositories.MemberRepository;
import com.codehck.BooksWave.Utils.Bus;
import com.codehck.BooksWave.Utils.EndpointService;
import com.codehck.BooksWave.V2.Services.MemberService;
import com.codehck.BooksWave.app.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController("api/v1/member")
public class MemberController {
    /*
     * Get Members
     * Get Member
     * Create New Member
     * Update Member Details
     * Set Member Leaved School
     */
    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private MemberService memberService;
    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getMembers(HttpSession session, @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size){
        return EndpointService.GETList(session,userService,memberRepository,"CAN_GET_MEMBER",page,size);
    }
    @GetMapping("/{mid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getMember(HttpSession session, @PathVariable @Min(0) @Valid int mid){
        return EndpointService.GETEntity(session,userService,memberRepository,"CAN_GET_MEMBER",mid);
    }
    @PostMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> postMember(HttpSession session, @RequestBody @Valid Member member){
        member.setId(null);
        member.setLeavedIn(null);
        if (!userService.checkPermission(session,"CAN_ADD_MEMBER",true)) return ReqestDTO.ApiResponse.NO_PERMISSION();

        if (!member.getImageUrl().isEmpty()){
            Bus<String,ResponseEntity<ReqestDTO.ApiResponse<?>>> databus = EndpointService.RenameImage(member.getImageUrl(),member.getId().toString());
            if (databus.isError()) return databus.getErr();
            if (databus.isPresent()) member.setImageUrl(databus.getData());
        }
        return EndpointService.POSTEntity(session,userService,memberRepository,"CAN_ADD_MEMBER",member);
    }
    @PutMapping("/{mid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> putMember(HttpSession session,@PathVariable @Min(0) @Valid int mid,@RequestBody @Valid Member member){
        member.setId(mid);
        member.setLeavedIn(null);
        return EndpointService.PUTEntity(session,userService,memberRepository,"CAN_UPDATE_MEMBER",member,mid);
    }
    @DeleteMapping("/{mid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> deleteMember(HttpSession session,@PathVariable @Min(0) @Valid int mid){
        //Permission Check --> Look for Active Transactions --> set Leaved Date to today
        System.err.println("DELETE api/v1/member/{mid} isn't coded yet.");
        return null;
    }
}
