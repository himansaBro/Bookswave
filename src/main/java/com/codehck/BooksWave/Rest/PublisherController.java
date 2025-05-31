package com.codehck.BooksWave.Rest;

import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.Entities.Publisher;
import com.codehck.BooksWave.Repositories.PublisherRepository;
import com.codehck.BooksWave.Utils.Bus;
import com.codehck.BooksWave.Utils.EndpointService;
import com.codehck.BooksWave.app.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController("api/v1/publisher")
public class PublisherController {
    @Autowired
    private PublisherRepository publisherRepository;
    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getPublishers(HttpSession session, @RequestParam(required = false)Integer page,@RequestParam(required = false) Integer size){
        return EndpointService.GETList(session,userService,publisherRepository,"CAN_GET_PUBLISHER",page,size);
    }
    @GetMapping("/{pid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getPublisher(HttpSession session, @PathVariable @Min(0)@Valid int pid){
        return EndpointService.GETEntity(session,userService,publisherRepository,"CAN_GET_PUBLISHER",pid);
    }
    @PostMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> AddPublisher(HttpSession session, @RequestBody Publisher publisher){
        publisher.setId(null);
        publisher.setDeleted(false);

        if (!userService.checkPermission(session,"CAN_ADD_PUBLISHER",true)) return ReqestDTO.ApiResponse.NO_PERMISSION();

        if (!publisher.getImageUrl().isEmpty()){
            Bus<String,ResponseEntity<ReqestDTO.ApiResponse<?>>> databus = EndpointService.RenameImage(publisher.getImageUrl(),publisher.getId().toString());
            if (databus.isError()) return databus.getErr();
            if (databus.isPresent()) publisher.setImageUrl(databus.getData());
        }
        return EndpointService.POSTEntity(session,userService,publisherRepository,"CAN_ADD_PUBLISHER",publisher);
    }
    @PutMapping("/{pid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> UpdatePublisher(HttpSession session,@RequestBody @Valid Publisher publisher,@PathVariable @Min(0)@Valid int pid){
        publisher.setId(pid);
        publisher.setDeleted(false);
        return EndpointService.PUTEntity(session,userService,publisherRepository,"CAN_UPDATE_MEMBER",publisher,pid);
    }
    @DeleteMapping("/{pid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> DeletePublisher(HttpSession session,@PathVariable @Min(0)@Valid int pid){
        Bus<ResponseEntity<ReqestDTO.ApiResponse<?>> ,Publisher> databus = EndpointService.ValidateUntilDelete(session,userService,"CAN_DELETE_PUBLISHER",publisherRepository,pid);
        if (databus.isPresent()) return databus.getData();
        Publisher publisher = publisherRepository.findById(databus.getErr().getId()).get();
        if (publisher.getBooks().isEmpty()){
            return EndpointService.DeleteEntity(false,publisher,publisherRepository,publisher.getId());
        }
        return EndpointService.DeleteEntity(true,publisher,publisherRepository,pid);
    }

}
