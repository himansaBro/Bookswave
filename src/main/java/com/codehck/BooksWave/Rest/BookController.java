package com.codehck.BooksWave.Rest;

import com.codehck.BooksWave.DTO.BeanHolder;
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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.*;

import static com.codehck.BooksWave.Utils.EndpointService.convertToDTO;

@RestController
@RequestMapping("api/v1/book")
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

    // DTO for request body
    public record BookRequest(
            LocalDate addedDay,
            @NotBlank String category,
            @NotBlank String title,
            @Min(0) BigDecimal price,
            @Min(0) int pageCount,
            int publisher,
            @NotNull Year printYear,
            int importer,
            String notes,
            @NotNull int[] writers) {}


//Get Books
    @Operation(summary = "Get all books", description = "Returns a paginated list of books if user has permission.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
    })
    @GetMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getBooks(
            HttpSession session,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return EndpointService.GETList(session, userService, bookRepository, "CAN_GET_BOOK", page, size);
    }



//Get Book
    @Operation(summary = "Get book by ID", description = "Returns book details for the given ID if found.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved book"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "Book not found"),
    })
    @GetMapping("/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getBook(
            HttpSession session,
            @PathVariable @Min(0) @Valid int iid) {
        return EndpointService.GETEntity(session, userService, bookRepository, "CAN_GET_BOOK", iid);
    }



//Create New Book
    @Operation(summary = "Create new book", description = "Creates a new book if user has permission and data is valid.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Book created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed or invalid input (e.g., missing writer, image, etc.)"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
    })
    @PostMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> createBook(
            HttpSession session,
            @RequestBody @Valid BookRequest bookRequest) {

        Set<Writer> writerList = new HashSet<>();
        for (int w : bookRequest.writers()) {
            if (!writerRepository.existsById(w))
                return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "WRITER_NOT_FOUND:" + w);
            writerList.add(writerRepository.findById(w).get());
        }

        if (!publisherRepository.existsById(bookRequest.publisher()))
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "PUBLISHER_NOT_FOUND");
        if (publisherRepository.findById(bookRequest.publisher()).get().isDeleted())
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.GONE, "PUBLISHER_NOT_FOUND");
        if (!importerRepository.existsById(bookRequest.importer()))
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "IMPORTER_NOT_FOUND");
        if (importerRepository.findById(bookRequest.importer()).get().isDeleted())
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.GONE, "IMPORTER_NOT_FOUND");

        Book book = new Book(
                "books/default.png",
                LocalDate.now(),
                bookRequest.category(),
                bookRequest.title(),
                bookRequest.price(),
                bookRequest.pageCount(),
                publisherRepository.findById(bookRequest.publisher()).get(),
                bookRequest.printYear(),
                importerRepository.findById(bookRequest.importer()).get(),
                bookRequest.notes(),
                writerList);

        if (book.getImagePath().isBlank()) book.setImagePath("books/default.png");

        Optional<Publisher> publisherOp = publisherRepository.findById(book.getPublisher().getId());
        Optional<Importer> importerOp = importerRepository.findById(book.getImporter().getId());

        if (publisherOp.isEmpty())
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "INVALID_PUBLISHER");

        if (importerOp.isEmpty())
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "INVALID_IMPORTER");

        if (book.getWriters().isEmpty())
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "NO_WRITER_FOUND");

        book.setPublisher(publisherOp.get());
        book.setImporter(importerOp.get());

        return EndpointService.POSTEntity(session,userService,bookRepository,"CAN_ADD_BOOK",book);
    }



//Update a Book
    @Operation(summary = "Update existing book", description = "Updates book details if user has permission and entity exists.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Book updated successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed or invalid input"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "Book not found"),
    })
    @PutMapping("/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> updateBook(
            HttpSession session,
            @PathVariable @Min(0) @Valid int iid,
            @RequestBody BookRequest bookRequest) {

        Set<Writer> writerList = new HashSet<>();
        for (int w : bookRequest.writers()) {
            if (!writerRepository.existsById(w))
                return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "WRITER_NOT_FOUND:" + w);
            writerList.add(writerRepository.findById(w).get());
        }

        if (!publisherRepository.existsById(bookRequest.publisher()))
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "PUBLISHER_NOT_FOUND");
        if (publisherRepository.findById(bookRequest.publisher()).get().isDeleted())
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.GONE, "PUBLISHER_NOT_FOUND");
        if (!importerRepository.existsById(bookRequest.importer()))
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "IMPORTER_NOT_FOUND");
        if (importerRepository.findById(bookRequest.importer()).get().isDeleted())
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.GONE, "IMPORTER_NOT_FOUND");

        Book book = new Book(
                iid,
                "books/default.png",
                LocalDate.now(),
                bookRequest.category(),
                bookRequest.title(),
                bookRequest.price(),
                bookRequest.pageCount(),
                publisherRepository.findById(bookRequest.publisher()).get(),
                bookRequest.printYear(),
                importerRepository.findById(bookRequest.importer()).get(),
                bookRequest.notes(),
                writerList);

        Optional<Book> bookOptional = bookRepository.findById(iid);
        if (bookOptional.isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"BOOK_NOT_FOUND");
        book.setImagePath(bookOptional.get().getImagePath());
        if (book.getImagePath().isBlank()) book.setImagePath("books/default.png");

        Optional<Publisher> publisherOp = publisherRepository.findById(book.getPublisher().getId());
        Optional<Importer> importerOp = importerRepository.findById(book.getImporter().getId());

        if (publisherOp.isEmpty())
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "INVALID_PUBLISHER");

        if (importerOp.isEmpty())
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "INVALID_IMPORTER");

        if (book.getWriters().isEmpty())
            return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "NO_WRITER_FOUND");

        book.setPublisher(publisherOp.get());
        book.setImporter(importerOp.get());

        Set<Writer> writers = new HashSet<>();
        for (Writer writer : book.getWriters()) {
            Optional<Writer> writer1 = writerRepository.findById(writer.getId());
            if (writer1.isEmpty())
                return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST, "INVALID_WRITER:" + writer.getId());
            writers.add(writer1.get());
        }
        book.setWriters(writers);

        return EndpointService.PUTEntity(session, userService, bookRepository, "CAN_UPDATE_BOOK", book, iid);
    }




//Delete a Book
    @Operation(summary = "Delete book", description = "Soft-deletes the book if no active transactions exist.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Book deleted successfully"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "Book not found"),
            @ApiResponse(responseCode = "409", description = "Cannot delete: book is in an active transaction"),
    })
    @DeleteMapping("/{iid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> deleteBook(
            HttpSession session,
            @PathVariable @Min(0) @Valid int iid) {

        Bus<ResponseEntity<ReqestDTO.ApiResponse<?>>, Book> databus =
                EndpointService.ValidateUntilDelete(session, userService, "CAN_DELETE_BOOK", bookRepository, iid);

        if (databus.isPresent()) return databus.getData();

        Book book = bookRepository.findById(iid).orElseThrow(); // already verified

        if (isInActiveTransaction(book.getId())) {
            book.setRemovedDate(LocalDateTime.now());
            return EndpointService.DeleteEntity(true, book, bookRepository, book.getId());
        }

        return EndpointService.DeleteEntity(false, book, bookRepository, book.getId());
    }

    private boolean isInActiveTransaction(int bookID) {
        return BeanHolder.instance().transactionService.haveActiveTransactions(bookID);
    }
}