package com.codehck.BooksWave.Rest;

import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.Entities.Writer;
import com.codehck.BooksWave.Repositories.WriterRepository;
import com.codehck.BooksWave.Utils.Bus;
import com.codehck.BooksWave.Utils.EndpointService;
import com.codehck.BooksWave.app.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController("api/v1/writer")
public class WriterController {
    @Autowired
    private WriterRepository writerRepository;
    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getImporters(HttpSession session, @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size){
        return EndpointService.GETList(session,userService,writerRepository,"CAN_GET_WRITER",page,size);
    }
    @GetMapping("/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getImporter(HttpSession session, @PathVariable @Min(0)@Valid int iid){
        return EndpointService.GETEntity(session,userService,writerRepository,"CAN_GET_WRITER",iid);
    }
    @PostMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> AddImporter(HttpSession session, @RequestBody @Valid Writer writer){
        writer.setId(null);
        writer.setDeleted(false);

        if (!userService.checkPermission(session,"CAN_ADD_WRITER",true)) return ReqestDTO.ApiResponse.NO_PERMISSION();
        if (!writer.getImagePath().isEmpty()){
            Bus<String,ResponseEntity<ReqestDTO.ApiResponse<?>>> databus = EndpointService.RenameImage(writer.getImagePath(),writer.getId().toString());
            if (databus.isError()) return databus.getErr();
            if (databus.isPresent()) writer.setImagePath(databus.getData());
        }
        return EndpointService.POSTEntity(session,userService,writerRepository,"CAN_ADD_WRITER",writer);
    }
    @PutMapping("/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> UpdateImporter(HttpSession session,@PathVariable @Min(0)@Valid int iid,@RequestBody Writer writer){
        writer.setId(iid);
        writer.setDeleted(false);
        return EndpointService.PUTEntity(session,userService,writerRepository,"CAN_UPDATE_WRITER",writer,iid);
    }
    @DeleteMapping("/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> DeleteMember(HttpSession session,@PathVariable @Min(0) @Valid int iid){
        Bus<ResponseEntity<ReqestDTO.ApiResponse<?>>,Writer> databus = EndpointService.ValidateUntilDelete(session,userService,"CAN_DELETE_WRITER",writerRepository,iid);
        if (databus.isPresent()) return databus.getData();
        Writer writer = writerRepository.findById(databus.getErr().getId()).get(); //already verifed by miliseconds ago
        if (writer.getBooks().isEmpty()){
            writer.setDeleted(true);
            return EndpointService.DeleteEntity(true,writer,writerRepository,writer.getId());
        }
        return EndpointService.DeleteEntity(false,writer,writerRepository,writer.getId());
    }
}
