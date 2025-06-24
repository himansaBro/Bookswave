package com.codehck.BooksWave.Rest;

import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.Entities.MemberLevel;
import com.codehck.BooksWave.Repositories.MemberLevelRepository;
import com.codehck.BooksWave.Utils.CONSTENT;
import com.codehck.BooksWave.Utils.EndpointService;
import com.codehck.BooksWave.app.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("api/v1/MemberLevel")
public class MemberLevelController {

    @Autowired
    private MemberLevelRepository memberLevelRepository;

    @Autowired
    private UserService userService;

    // DTO for request body
    public record MemberLevelRequest(
            @NotBlank String name,
            @Min(0) int MaxBorrowableBooks,
            @Min(0) int DueDateCount,
            boolean BorrowReadOnly,
            @DecimalMin("0.00") BigDecimal feeForDay) {}

    @Operation(summary = "Get all member levels", description = "Returns a paginated list of member levels if user has permission.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
    })
    @GetMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getMemberLevels(
            HttpSession session,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return EndpointService.GETList(session, userService, memberLevelRepository, "CAN_GET_MEMBERLEVEL", page, size);
    }

    @Operation(summary = "Get member level by ID", description = "Returns member level details for the given ID if found.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved member level"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "Member level not found"),
    })
    @GetMapping("/{mlid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getMemberLevel(
            HttpSession session,
            @PathVariable @NotNull @Min(0) int mlid) {
        return EndpointService.GETEntity(session, userService, memberLevelRepository, "CAN_GET_MEMBERLEVEL", mlid);
    }

    @Operation(summary = "Create new member level", description = "Creates a new member level if user has permission and data is valid.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Member level created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed or invalid input"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
    })
    @PostMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> addMemberLevel(
            HttpSession session,
            @RequestBody @Valid MemberLevelRequest memberLevelRequest) {

        MemberLevel memberLevel = new MemberLevel(
                null,
                memberLevelRequest.name(),
                memberLevelRequest.MaxBorrowableBooks(),
                memberLevelRequest.DueDateCount(),
                memberLevelRequest.BorrowReadOnly(),
                memberLevelRequest.feeForDay());

        if (!userService.checkPermission(session, "CAN_ADD_MEMBERLEVEL", true))
            return ReqestDTO.ApiResponse.NO_PERMISSION();

        memberLevel.setDeleted(false);
        memberLevel.setId(null);

        MemberLevel addedLevel = memberLevelRepository.save(memberLevel);

        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(
                true,
                "SUCCESS",
                EndpointService.convertToDTO(addedLevel),
                0, 0, 1));
    }

    @Operation(summary = "Update existing member level", description = "Updates member level details if user has permission and entity exists.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Member level updated successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed or invalid input"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "Member level not found"),
    })
    @PutMapping("/{mlid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> updateMemberLevel(
            HttpSession session,
            @PathVariable("mlid") @Valid @Min(0) int mlid,
            @RequestBody @Valid MemberLevelRequest memberLevelRequest) {

        MemberLevel memberLevel = new MemberLevel(
                mlid,
                memberLevelRequest.name(),
                memberLevelRequest.MaxBorrowableBooks(),
                memberLevelRequest.DueDateCount(),
                memberLevelRequest.BorrowReadOnly(),
                memberLevelRequest.feeForDay());

        if (!userService.checkPermission(session, "CAN_UPDATE_MEMBERLEVEL", true))
            return ReqestDTO.ApiResponse.NO_PERMISSION();

        if (memberLevelRepository.findById(mlid).isEmpty())
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.NOT_FOUND, "ENTITY_NOT_FOUND");

        memberLevel.setId(mlid);
        memberLevel.setDeleted(false);

        MemberLevel updatedLevel = memberLevelRepository.save(memberLevel);

        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(
                true,
                "SUCCESS",
                EndpointService.convertToDTO(updatedLevel),
                0, 0, 1));
    }

    @Operation(summary = "Delete member level", description = "Soft-deletes the member level if no active connections exist.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Member level deleted successfully"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "Member level not found"),
            @ApiResponse(responseCode = "409", description = "Cannot delete: member level has associated members"),
    })
    @DeleteMapping("/{mlid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> deleteMemberLevel(
            HttpSession session,
            @PathVariable("mlid") @Valid @Min(0) Integer mlid) {

        if (!userService.checkPermission(session, "CAN_DELETE_MEMBERLEVEL", true))
            return ReqestDTO.ApiResponse.NO_PERMISSION();

        Optional<MemberLevel> memberLevelOpt = memberLevelRepository.findById(mlid);
        if (memberLevelOpt.isEmpty())
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.NOT_FOUND, "ENTITY_NOT_FOUND");

        MemberLevel memberLevel = memberLevelOpt.get();

        if (!memberLevel.getMembers().isEmpty()) {
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.CONFLICT,
                    "MEMBER_LEVEL_HAVE_" + memberLevel.getMembers().size() + "_ACTIVE_MEMBER_CONNECTIONS");
        }

        memberLevel.setDeleted(true);
        memberLevelRepository.save(memberLevel);

        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(
                true,
                "SUCCESS",
                Map.of("ID", memberLevel.getId()),
                0, 0, 0));
    }
}