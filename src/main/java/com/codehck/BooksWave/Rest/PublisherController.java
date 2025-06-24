package com.codehck.BooksWave.Rest;

import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.Entities.Publisher;
import com.codehck.BooksWave.Repositories.PublisherRepository;
import com.codehck.BooksWave.Utils.Bus;
import com.codehck.BooksWave.Utils.EndpointService;
import com.codehck.BooksWave.app.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("api/v1/publisher")
public class PublisherController {

    @Autowired
    private PublisherRepository publisherRepository;

    @Autowired
    private UserService userService;

    // DTO for request body
    public record PublisherRequest(@NotBlank String name,
                                   String contactNo, String email, String notes) {}

    @Operation(summary = "Get all publishers", description = "Returns a paginated list of publishers if user has permission.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
    })
    @GetMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getPublishers(
            HttpSession session,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return EndpointService.GETList(session, userService, publisherRepository, "CAN_GET_PUBLISHER", page, size);
    }

    @Operation(summary = "Get publisher by ID", description = "Returns publisher details for the given ID if found.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved publisher"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "Publisher not found"),
    })
    @GetMapping("/{pid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getPublisher(
            HttpSession session,
            @PathVariable @Min(0) @Valid int pid) {
        return EndpointService.GETEntity(session, userService, publisherRepository, "CAN_GET_PUBLISHER", pid);
    }

    @Operation(summary = "Create new publisher", description = "Creates a new publisher if user has permission and data is valid.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Publisher created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed or image rename error"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
    })
    @PostMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> createPublisher(
            HttpSession session,
            @RequestBody PublisherRequest publisherRequest) {
        Publisher publisher = new Publisher(null,"publishers/default.png", publisherRequest.name(),
                publisherRequest.contactNo(), publisherRequest.email(), publisherRequest.notes());
        return EndpointService.POSTEntity(session, userService, publisherRepository, "CAN_ADD_PUBLISHER", publisher);
    }

    @Operation(summary = "Update existing publisher", description = "Updates publisher details if user has permission and entity exists.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Publisher updated successfully"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "Publisher not found"),
    })
    @PutMapping("/{pid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> updatePublisher(
            HttpSession session,
            @RequestBody @Valid PublisherRequest publisherRequest,
            @PathVariable @Min(0) @Valid int pid) {
        Publisher publisher = new Publisher(pid, "publishers/default.png", publisherRequest.name(),
                publisherRequest.contactNo(), publisherRequest.email(), publisherRequest.notes());
        publisher.setId(pid);
        publisher.setDeleted(false);
        Optional<Publisher> pt = publisherRepository.findById(pid);
        if (pt.isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"PUBLISHER_NOT_FOUND");
        publisher.setImageUrl(pt.get().getImageUrl());
        return EndpointService.PUTEntity(session, userService, publisherRepository, "CAN_UPDATE_PUBLISHER", publisher, pid);
    }

    @Operation(summary = "Delete publisher", description = "Soft-deletes the publisher if no active connections exist.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Publisher deleted successfully"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "Publisher not found"),
            @ApiResponse(responseCode = "409", description = "Cannot delete: publisher has associated books"),
    })
    @DeleteMapping("/{pid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> deletePublisher(
            HttpSession session,
            @PathVariable @Min(0) @Valid int pid) {
        Bus<ResponseEntity<ReqestDTO.ApiResponse<?>>, Publisher> databus =
                EndpointService.ValidateUntilDelete(session, userService, "CAN_DELETE_PUBLISHER", publisherRepository, pid);

        if (databus.isPresent()) return databus.getData();

        Publisher publisher = publisherRepository.findById(pid).orElseThrow(); // safe due to earlier check

        if (!publisher.getBooks().isEmpty()) {
            return EndpointService.DeleteEntity(false, publisher, publisherRepository, publisher.getId());
        }

        return EndpointService.DeleteEntity(true, publisher, publisherRepository, pid);
    }
}