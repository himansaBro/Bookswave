package com.codehck.BooksWave.Rest;

import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.Entities.Writer;
import com.codehck.BooksWave.Repositories.WriterRepository;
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

import static com.codehck.BooksWave.Utils.EndpointService.convertToDTO;

@RestController
@RequestMapping("api/v1/writer")
public class WriterController {

    @Autowired
    private WriterRepository writerRepository;
    @Autowired
    private UserService userService;

    // DTO for request body
    public record WriterRequest(@NotBlank String name, String notes) {}

    @Operation(summary = "Get all writers", description = "Returns a paginated list of writers if user has permission.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
    })
    @GetMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getWriters(
            HttpSession session,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return EndpointService.GETList(session, userService, writerRepository, "CAN_GET_WRITER", page, size);
    }

    @Operation(summary = "Get writer by ID", description = "Returns writer details for the given ID if found.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved writer"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "Writer not found"),
    })
    @GetMapping("/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getWriterById(
            HttpSession session,
            @PathVariable @Min(0) @Valid int iid) {
        return EndpointService.GETEntity(session, userService, writerRepository, "CAN_GET_WRITER", iid);
    }

    @Operation(summary = "Add new writer", description = "Adds a new writer if user has permission and data is valid.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Writer added successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed or image rename error"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
    })
    @PostMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> addWriter(
            HttpSession session,
            @RequestBody @Valid WriterRequest writerRequest) {
        Writer writer = new Writer(null, "writers/default.png", writerRequest.name(), writerRequest.notes());
        return EndpointService.POSTEntity(session,userService,writerRepository,"CAN_ADD_WRITER",writer);
    }

    @Operation(summary = "Update existing writer", description = "Updates writer details if user has permission and writer exists.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Writer updated successfully"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "Writer not found"),
    })
    @PutMapping("/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> updateWriter(
            HttpSession session,
            @PathVariable @Min(0) @Valid int iid,
            @RequestBody WriterRequest writerRequest) {
        Writer writer = new Writer(iid, "writers/default.png", writerRequest.name(), writerRequest.notes());
        Optional<Writer> oriter = writerRepository.findById(iid);
        if (oriter.isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"NO_WRITER_FOUND");
        writer.setImagePath(oriter.get().getImagePath());
        return EndpointService.PUTEntity(session, userService, writerRepository, "CAN_UPDATE_WRITER", writer, iid);
    }


    @Operation(summary = "Delete writer", description = "Marks writer as deleted if no active connections exist.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Writer deleted successfully"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "Writer not found"),
            @ApiResponse(responseCode = "409", description = "Cannot delete: writer has associated books"),
    })
    @DeleteMapping("/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> deleteWriter(
            HttpSession session,
            @PathVariable @Min(0) @Valid int iid) {
        Bus<ResponseEntity<ReqestDTO.ApiResponse<?>>, Writer> databus =
                EndpointService.ValidateUntilDelete(session, userService, "CAN_DELETE_WRITER", writerRepository, iid);

        if (databus.isPresent()) return databus.getData();
        //used get Error because needed two slots, Returning Writer isn't a error. and databus.getData removes null chances.
        Writer writer = writerRepository.findById(databus.getErr().getId()).get(); // already verified moments ago

        if (writer.getBooks().isEmpty()) {
            writer.setDeleted(true);
            return EndpointService.DeleteEntity(true, writer, writerRepository, writer.getId());
        }

        return EndpointService.DeleteEntity(false, writer, writerRepository, writer.getId());
    }
}