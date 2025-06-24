package com.codehck.BooksWave.Rest;

import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.Entities.Importer;
import com.codehck.BooksWave.Repositories.ImporterRepository;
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
@RequestMapping("api/v1/importer")
public class ImporterController {

    @Autowired
    private ImporterRepository importerRepository;

    @Autowired
    private UserService userService;

    // DTO for request body
    public record ImporterPost(@NotBlank String name, String notes) {}

    @Operation(summary = "Get all importers", description = "Returns a paginated list of importers if user has permission.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
    })
    @GetMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getImporters(
            HttpSession session,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return EndpointService.GETList(session, userService, importerRepository, "CAN_GET_IMPORTER", page, size);
    }

    @Operation(summary = "Get importer by ID", description = "Returns importer details for the given ID if found.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved importer"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "Importer not found"),
    })
    @GetMapping("/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getImporter(
            HttpSession session,
            @PathVariable @Min(0) @Valid int iid) {
        return EndpointService.GETEntity(session, userService, importerRepository, "CAN_GET_IMPORTER", iid);
    }

    @Operation(summary = "Create new importer", description = "Creates a new importer if user has permission and data is valid.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Importer created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed or invalid input"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
    })
    @PostMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> createImporter(
            HttpSession session,
            @RequestBody @Valid ImporterPost importer) {
        Importer builtImporter = new Importer(null, importer.name(), importer.notes(), false);
        return EndpointService.POSTEntity(session, userService, importerRepository, "CAN_ADD_IMPORTER", builtImporter);
    }

    @Operation(summary = "Update existing importer", description = "Updates importer details if user has permission and entity exists.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Importer updated successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed or invalid input"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "Importer not found"),
    })
    @PutMapping("/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> updateImporter(
            HttpSession session,
            @PathVariable @Min(0) @Valid int iid,
            @RequestBody ImporterPost importer) {
        Importer importer1 = new Importer(iid, importer.name(), importer.notes(), false);
        Optional<Importer> importerOptional = importerRepository.findById(iid);
        if (importerOptional.isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"IMPORTER_NOT_FOUND");
        if (importerOptional.get().isDeleted()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.GONE,"IMPORTER_WAS_A_DELETED_RECORD");
        return EndpointService.PUTEntity(session, userService, importerRepository, "CAN_UPDATE_IMPORTER", importer1, iid);
    }

    @Operation(summary = "Delete importer", description = "Soft-deletes the importer if no active connections exist.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Importer deleted successfully"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "Importer not found"),
            @ApiResponse(responseCode = "409", description = "Cannot delete: importer has associated books"),
    })
    @DeleteMapping("/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> deleteImporter(
            HttpSession session,
            @PathVariable @Min(0) @Valid int iid) {

        Bus<ResponseEntity<ReqestDTO.ApiResponse<?>>, Importer> databus =
                EndpointService.ValidateUntilDelete(session, userService, "CAN_DELETE_IMPORTER", importerRepository, iid);

        if (databus.isPresent()) return databus.getData();

        Importer importer = importerRepository.findById(iid).orElseThrow(); // already verified

        if (importer.getBooks().isEmpty()) {
            importer.setDeleted(true);
            return EndpointService.DeleteEntity(true, importer, importerRepository, importer.getId());
        }

        return EndpointService.DeleteEntity(false, importer, importerRepository, iid);
    }
}