package com.codehck.BooksWave.Rest;

import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.Entities.Transaction;
import com.codehck.BooksWave.Repositories.BorrowRepository;
import com.codehck.BooksWave.Repositories.TransactionRepository;
import com.codehck.BooksWave.Utils.CONSTENT;
import com.codehck.BooksWave.Utils.EndpointService;
import com.codehck.BooksWave.app.TransactionService;
import com.codehck.BooksWave.app.UserService;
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

@RestController("api/v1/transaction")
public class TransactionController {
    /**
     * Get Transactions
     * Get Transaction
     * Create NewTransaction
     * Renew Transaction
     * End Transaction
     */
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private BorrowRepository borrowRepository;
    @Autowired
    private UserService userService;
    @Autowired
    private TransactionService transactionService;
    @GetMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getTransactions(HttpSession session, @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size){
        if (!userService.checkPermission(session,"CAN_GET_TRANSACTION",true)) return ReqestDTO.ApiResponse.NO_PERMISSION();

        if (page==null) page = 0;
        if (size==null) size = CONSTENT.DEFAULT_PAGE_SIZE;

        Page<Transaction> transactions = transactionRepository.findAll(PageRequest.of(page,size));
        List<ResponseMassage.miniTransaction> transactionList = new ArrayList<>();
        for (Transaction transaction:transactions.getContent()){
            transactionList.add(ResponseMassage.miniTransaction.build(transaction));
        }
        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(true,"SUCCESS",transactionList,transactions.getNumber(),transactions.getTotalPages(),Math.toIntExact(transactions.getTotalElements())));
    }
    @PostMapping
    public ResponseEntity<ReqestDTO.ApiResponse<?>> CreateTransaction(HttpSession session, @RequestParam@NotNull@Min(0)@Valid int MemberID,@RequestParam@NotNull@Min(0)@Valid int BookID){
        return transactionService.beginTransaction(session,MemberID,BookID);
    }
    @PutMapping("/{trid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> RenewTransaction(HttpSession session,@PathVariable("trid")@NotNull@Min(0)@Valid int transactionId){
        return transactionService.renewTransaction(session,transactionId);
    }
    @DeleteMapping("/{trid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> EndTransaction(HttpSession session,@PathVariable("trid")@NotNull@Min(0)@Valid int transactionId){
        return transactionService.EndTransaction(session,transactionId);
    }
    @GetMapping("/{trid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getTransaction(HttpSession session,@PathVariable("trid")@NotNull@Min(0)@Valid int transactionId){
        return EndpointService.GETEntity(session,userService,transactionRepository,"CAN_GET_TRANSACTION",transactionId);
    }
    @GetMapping("/borrow")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getBorrows(HttpSession session, @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size){
        return EndpointService.GETList(session,userService,borrowRepository,"CAN_GET_BORROW",page,size);
    }
    @GetMapping("/borrow/{brid}")
    public ResponseEntity<ReqestDTO.ApiResponse<?>> getBorrow(HttpSession session,@PathVariable("brid")@NotNull@Min(0)@Valid int BorrowId){
        return EndpointService.GETEntity(session,userService,borrowRepository,"CAN_GET_BORROW",BorrowId);
    }
}
