package com.codehck.BooksWave.Rest;

import com.codehck.BooksWave.DTO.BeanHolder;
import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.Entities.Member;
import com.codehck.BooksWave.Entities.Transaction;
import com.codehck.BooksWave.Repositories.MemberRepository;
import com.codehck.BooksWave.Utils.Bus;
import com.codehck.BooksWave.Utils.EndpointService;
import com.codehck.BooksWave.app.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static com.codehck.BooksWave.Utils.EndpointService.convertToDTO;

@RestController
@RequestMapping("api/v1/member")
public class MemberController {

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private UserService userService;

    // DTO for request body
    public record MemberRequest(
            boolean isTeacher,
            @NotBlank String schoolId,
            @NotBlank String name,
            String address,
            @NotBlank @Length(min = 10, max = 14) String mobileNo,
            String secretaryName,
            int memberLevel) {}

    @Operation(summary = "Get all members", description = "Returns a paginated list of members if user has permission.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
    })
    @GetMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getMembers(
            HttpSession session,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return EndpointService.GETList(session, userService, memberRepository, "CAN_GET_MEMBER", page, size);
    }

    @Operation(summary = "Get member by ID", description = "Returns member details for the given ID if found.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved member"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "Member not found"),
    })
    @GetMapping("/{mid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getMember(
            HttpSession session,
            @PathVariable @Min(0) @Valid int mid) {
        return EndpointService.GETEntity(session, userService, memberRepository, "CAN_GET_MEMBER", mid);
    }

    @Operation(summary = "Create new member", description = "Creates a new member if user has permission and data is valid.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Member created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed or image rename error / member level not found"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
    })
    @PostMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> createMember(
            HttpSession session,
            @RequestBody @Valid MemberRequest memberRequest) {

        if (!BeanHolder.instance().memberLevelRepository.existsById(memberRequest.memberLevel()))
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "MEMBER_LEVEL_NOT_FOUND");
        if (BeanHolder.instance().memberLevelRepository.findById(memberRequest.memberLevel()).get().isDeleted())
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.GONE, "MEMBER_LEVEL_NOT_FOUND");

        Member member = new Member(
                null,
                "members/default.png",
                memberRequest.isTeacher(),
                memberRequest.schoolId(),
                memberRequest.name(),
                memberRequest.address(),
                memberRequest.mobileNo(),
                memberRequest.secretaryName(),
                BeanHolder.instance().memberLevelRepository.findById(memberRequest.memberLevel()).get());

        return EndpointService.POSTEntity(session,userService,memberRepository,"CAN_ADD_MEMBER",member);
    }

    @Operation(summary = "Update existing member", description = "Updates member details if user has permission and entity exists.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Member updated successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed or member level not found"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "Member not found"),
            @ApiResponse(responseCode = "410", description = "Member is deleted")
    })
    @PutMapping("/{mid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> updateMember(
            HttpSession session,
            @PathVariable @Min(0) @Valid int mid,
            @RequestBody @Valid MemberRequest memberRequest) {

        if (!BeanHolder.instance().memberLevelRepository.existsById(memberRequest.memberLevel()))
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "MEMBER_LEVEL_NOT_FOUND");
        if (BeanHolder.instance().memberLevelRepository.findById(memberRequest.memberLevel()).get().isDeleted())
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.GONE, "MEMBER_LEVEL_NOT_FOUND");
        Optional<Member> memberOptional = memberRepository.findById(mid);
        if (memberOptional.isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.NOT_FOUND,"MEMBER_NOT_FOUND");
        if (memberOptional.get().getLeavedIn()!=null) ReqestDTO.ApiResponse.ERROR(HttpStatus.GONE,"MEMBER_ALREADY_LEAVED");
        Member member = new Member(
                mid,
                "members/default.png",
                memberRequest.isTeacher(),
                memberRequest.schoolId(),
                memberRequest.name(),
                memberRequest.address(),
                memberRequest.mobileNo(),
                memberRequest.secretaryName(),
                BeanHolder.instance().memberLevelRepository.findById(memberRequest.memberLevel()).get());

        member.setId(mid);
        member.setImageUrl(memberOptional.get().getImageUrl());
        return EndpointService.PUTEntity(session, userService, memberRepository, "CAN_UPDATE_MEMBER", member, mid);
    }

    @Operation(summary = "Mark member as leaved", description = "Sets the member's 'leavedIn' date to today if no active transactions exist.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Member marked as leaved successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed or member already leaved"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "Member not found"),
            @ApiResponse(responseCode = "409", description = "Cannot mark as leaved: member has active transactions"),
    })
    @DeleteMapping("/{mid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> deleteMember(
            HttpSession session,
            @PathVariable @Min(0) @Valid int mid) {

        if (!userService.checkPermission(session, "CAN_DELETE_MEMBER", true))
            return ReqestDTO.ApiResponse.NO_PERMISSION();

        List<Transaction> activeTransactions = BeanHolder.instance().transactionRepository.findByMember_idAndStatusIgnoreCase(mid, "Active");
        if (!activeTransactions.isEmpty())
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.CONFLICT, "MEMBER_HAVE_ACTIVE_TRANSACTIONS:" + activeTransactions.size());

        Optional<Member> memberOpt = memberRepository.findById(mid);
        if (memberOpt.isEmpty())
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.NOT_FOUND, "MEMBER_NOT_FOUND");

        Member member = memberOpt.get();
        if (member.getLeavedIn() != null)
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.GONE, "MEMBER_ALREADY_LEAVED_IN:" + member.getLeavedIn().toString());

        member.setLeavedIn(LocalDate.now());
        Member updatedMember = memberRepository.save(member);

        return ResponseEntity.ok(new ReqestDTO.ApiResponse(
                true, "SUCCESS", convertToDTO(updatedMember), 0, 0, 1));
    }
}