package com.codehck.BooksWave.Rest;

import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.Entities.Transaction;
import com.codehck.BooksWave.Repositories.BorrowRepository;
import com.codehck.BooksWave.Repositories.TransactionRepository;
import com.codehck.BooksWave.Utils.CONSTENT;
import com.codehck.BooksWave.Utils.EndpointService;
import com.codehck.BooksWave.app.TransactionService;
import com.codehck.BooksWave.app.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("api/v1/transaction")
public class TransactionController {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private BorrowRepository borrowRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private TransactionService transactionService;

    // == GET: List of Transactions ==
    @Operation(summary = "Get all transactions", description = "Returns a paginated list of transactions if user has permission.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
    })
    @GetMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getTransactions(
            HttpSession session,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {

        if (!userService.checkPermission(session, "CAN_GET_TRANSACTION", true))
            return ReqestDTO.ApiResponse.NO_PERMISSION();

        if (page == null) page = 0;
        if (size == null) size = CONSTENT.DEFAULT_PAGE_SIZE;

        Page<Transaction> transactions = transactionRepository.findAll(PageRequest.of(page, size));
        List<ResponseMassage.miniTransaction> transactionList = new ArrayList<>();
        for (Transaction transaction : transactions.getContent()) {
            transactionList.add(ResponseMassage.miniTransaction.build(transaction));
        }

        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(
                true,
                "SUCCESS",
                transactionList,
                transactions.getNumber(),
                transactions.getTotalPages(),
                Math.toIntExact(transactions.getTotalElements())));
    }

    // == GET: Single Transaction by ID ==
    @Operation(summary = "Get transaction by ID", description = "Returns transaction details for the given ID if found.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved transaction"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "Transaction not found"),
    })
    @GetMapping("/{trid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getTransaction(
            HttpSession session,
            @PathVariable("trid") @NotNull @Min(0) @Valid int transactionId) {
        return EndpointService.GETEntity(session, userService, transactionRepository, "CAN_GET_TRANSACTION", transactionId);
    }

    // == POST: Create new transaction ==
    @Operation(summary = "Create new transaction", description = "Starts a new transaction if user has permission.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Transaction created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed or invalid input"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "409", description = "Conflict: already has active transaction or book not available"),
    })
    @PostMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> createTransaction(
            HttpSession session,
            @RequestParam @NotNull @Min(0) @Valid int MemberID,
            @RequestParam @NotNull @Min(0) @Valid int BookID) {
        return transactionService.beginTransaction(session, MemberID, BookID);
    }

    // == PUT: Renew transaction ==
    @Operation(summary = "Renew transaction", description = "Attempts to renew an ongoing transaction.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Transaction renewed successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed or invalid input"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "Transaction not found"),
            @ApiResponse(responseCode = "409", description = "Cannot renew: limit reached or already overdue"),
    })
    @PutMapping("/{trid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> renewTransaction(
            HttpSession session,
            @PathVariable("trid") @NotNull @Min(0) @Valid int transactionId) {
        return transactionService.renewTransaction(session, transactionId);
    }

    // == DELETE: End transaction ==
    @Operation(summary = "End transaction", description = "Ends an ongoing transaction manually.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Transaction ended successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed or invalid input"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "Transaction not found"),
    })
    @DeleteMapping("/{trid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> endTransaction(
            HttpSession session,
            @PathVariable("trid") @NotNull @Min(0) @Valid int transactionId) {
        return transactionService.EndTransaction(session, transactionId);
    }

    // == GET: List of Borrows ==
    @Operation(summary = "Get all borrows", description = "Returns a paginated list of borrows if user has permission.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved list"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
    })
    @GetMapping("/borrow")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getBorrows(
            HttpSession session,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return EndpointService.GETList(session, userService, borrowRepository, "CAN_GET_BORROW", page, size);
    }

    // == GET: Get borrow by ID ==
    @Operation(summary = "Get borrow by ID", description = "Returns borrow details for the given ID if found.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved borrow"),
            @ApiResponse(responseCode = "401", description = "No permission / Not logged in"),
            @ApiResponse(responseCode = "404", description = "Borrow not found"),
    })
    @GetMapping("/borrow/{brid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getBorrow(
            HttpSession session,
            @PathVariable("brid") @NotNull @Min(0) @Valid int borrowId) {
        return EndpointService.GETEntity(session, userService, borrowRepository, "CAN_GET_BORROW", borrowId);
    }
}