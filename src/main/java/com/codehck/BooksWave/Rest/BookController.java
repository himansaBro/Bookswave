package com.codehck.BooksWave.Rest;

import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.Entities.Book;
import com.codehck.BooksWave.Entities.Importer;
import com.codehck.BooksWave.Entities.Publisher;
import com.codehck.BooksWave.Entities.Writer;
import com.codehck.BooksWave.Repositories.BookRepository;
import com.codehck.BooksWave.Repositories.ImporterRepository;
import com.codehck.BooksWave.Repositories.PublisherRepository;
import com.codehck.BooksWave.Repositories.WriterRepository;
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

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@RestController
public class BookController {
    @Autowired
    private BookRepository bookRepository;
    @Autowired
    private UserService userService;
    @Autowired
    private PublisherRepository publisherRepository;
    @Autowired
    private ImporterRepository importerRepository;
    @Autowired
    private WriterRepository writerRepository;
    @GetMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getImporters(HttpSession session, @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size){
        return EndpointService.GETList(session,userService,bookRepository,"CAN_GET_BOOK",page,size);
    }
    @GetMapping("/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getImporter(HttpSession session, @PathVariable @Min(0)@Valid int iid){
        return EndpointService.GETEntity(session,userService,bookRepository,"CAN_GET_BOOK",iid);
    }
    @PostMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> AddImporter(HttpSession session, @RequestBody @Valid Book book){
        book.setId(null);
        if (!checkImageValid(book.getImagePath())) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"IMAGE_NOT_FOUND");
        Optional<Publisher> publisherOp = publisherRepository.findById(book.getPublisher().getId());
        Optional<Importer> importerOp = importerRepository.findById(book.getImporter().getId());
        Set<Writer> writersDummyOp = book.getWriters();
        if (publisherOp.isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"INVALID_PUBLISHER");
        if (importerOp.isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"INVALID_IMPORTER");
        if (writersDummyOp.isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"NO_WRITER_FOUND");
        book.setPublisher(publisherOp.get());
        book.setImporter(importerOp.get());
        Set<Writer> writers = new HashSet<>();
        for (Writer writer:writersDummyOp){
            Optional<Writer> writer1 = writerRepository.findById(writer.getId());
            if (writer1.isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"INVALID_WRITER:"+writer.getId());
            writers.add(writer1.get());
        }
        book.setWriters(writers);
        if (!userService.checkPermission(session,"CAN_ADD_BOOK",true)) return ReqestDTO.ApiResponse.NO_PERMISSION();
        if (!book.getImagePath().isEmpty()){
            Bus<String,ResponseEntity<ReqestDTO.ApiResponse<?>>> databus = EndpointService.RenameImage(book.getImagePath(),book.getId().toString());
            if (databus.isError()) return databus.getErr();
            if (databus.isPresent()) book.setImagePath(databus.getData());
        }
        return EndpointService.POSTEntity(session,userService,bookRepository,"CAN_ADD_BOOK",book);
    }
    @PutMapping("/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> UpdateBook(HttpSession session,@PathVariable @Min(0)@Valid int iid,@RequestBody Book book){
        book.setId(iid);
        if (!checkImageValid(book.getImagePath())) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"IMAGE_NOT_FOUND");
        Optional<Publisher> publisherOp = publisherRepository.findById(book.getPublisher().getId());
        Optional<Importer> importerOp = importerRepository.findById(book.getImporter().getId());
        Set<Writer> writersDummyOp = book.getWriters();
        if (publisherOp.isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"INVALID_PUBLISHER");
        if (importerOp.isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"INVALID_IMPORTER");
        if (writersDummyOp.isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"NO_WRITER_FOUND");
        book.setPublisher(publisherOp.get());
        book.setImporter(importerOp.get());
        Set<Writer> writers = new HashSet<>();
        for (Writer writer:writersDummyOp){
            Optional<Writer> writer1 = writerRepository.findById(writer.getId());
            if (writer1.isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"INVALID_WRITER:"+writer.getId());
            writers.add(writer1.get());
        }
        book.setWriters(writers);
        return EndpointService.PUTEntity(session,userService,bookRepository,"CAN_UPDATE_BOOK",book,iid);
    }
    @DeleteMapping("/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> DeleteMember(HttpSession session,@PathVariable @Min(0) @Valid int iid){
        Bus<ResponseEntity<ReqestDTO.ApiResponse<?>>,Book> databus = EndpointService.ValidateUntilDelete(session,userService,"CAN_DELETE_BOOK",bookRepository,iid);
        if (databus.isPresent()) return databus.getData();
        Book book = bookRepository.findById(databus.getErr().getId()).get(); //already verifed by miliseconds ago
        if (isInActiveTransaction(book.getId())){
            book.setRemovedDate(LocalDateTime.now());
            return EndpointService.DeleteEntity(true,book,bookRepository,book.getId());
        }
        return EndpointService.DeleteEntity(false,book,bookRepository,book.getId());
    }
    private boolean checkImageValid(String path){
        return true;
    }
    private boolean isInActiveTransaction(int bookID){
        return true;
    }
}
