package com.codehck.BooksWave.Rest;

import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.Entities.Importer;
import com.codehck.BooksWave.Repositories.ImporterRepository;
import com.codehck.BooksWave.Utils.Bus;
import com.codehck.BooksWave.Utils.EndpointService;
import com.codehck.BooksWave.app.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController("api/v1/importer")
public class ImporterController {
    /**
     * List Importers
     * GET importer
     * Create Importer
     * Update Importer
     * Delete Importer
     */
    @Autowired
    private ImporterRepository importerRepository;
    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getImporters(HttpSession session, @RequestParam(required = false) Integer page,@RequestParam(required = false) Integer size){
        return EndpointService.GETList(session,userService,importerRepository,"CAN_GET_IMPORTER",page,size);
    }
    @GetMapping("/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getImporter(HttpSession session, @PathVariable @Min(0)@Valid int iid){
        return EndpointService.GETEntity(session,userService,importerRepository,"CAN_GET_IMPORTER",iid);
    }
    @PostMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> AddImporter(HttpSession session, @RequestBody @Valid Importer importer){
        importer.setId(null);
        importer.setDeleted(false);

        return EndpointService.POSTEntity(session,userService,importerRepository,"CAN_ADD_IMPORTER",importer);
    }
    @PutMapping("/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> UpdateImporter(HttpSession session,@PathVariable @Min(0)@Valid int iid,@RequestBody Importer importer){
        importer.setId(iid);
        importer.setDeleted(false);
        return EndpointService.PUTEntity(session,userService,importerRepository,"CAN_UPDATE_IMPORTER",importer,iid);
    }
    @DeleteMapping("/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> DeleteMember(HttpSession session,@PathVariable @Min(0) @Valid int iid){
        Bus<ResponseEntity<ReqestDTO.ApiResponse<?>>,Importer> databus = EndpointService.ValidateUntilDelete(session,userService,"CAN_DELETE_IMPORTER",importerRepository,iid);
        if (databus.isPresent()) return databus.getData();
        Importer importer = importerRepository.findById(databus.getErr().getId()).get(); //already verifed by miliseconds ago
        if (importer.getBooks().isEmpty()){
            importer.setDeleted(true);
            return EndpointService.DeleteEntity(true,importer,importerRepository,importer.getId());
        }
        return EndpointService.DeleteEntity(false,importer,importerRepository,importer.getId());
    }
}
