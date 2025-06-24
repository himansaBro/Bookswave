package com.codehck.BooksWave.app;

import com.codehck.BooksWave.DTO.ReqestDTO;
import com.codehck.BooksWave.DTO.ResponseDTO;
import com.codehck.BooksWave.Entities.Book;
import com.codehck.BooksWave.Entities.Borrow;
import com.codehck.BooksWave.Entities.Member;
import com.codehck.BooksWave.Entities.Transaction;
import com.codehck.BooksWave.PluginSystem.Inplim.FeeCalculationLoader;
import com.codehck.BooksWave.Repositories.BookRepository;
import com.codehck.BooksWave.Repositories.BorrowRepository;
import com.codehck.BooksWave.Repositories.MemberRepository;
import com.codehck.BooksWave.Repositories.TransactionRepository;
import com.codehck.BooksWave.Utils.EndpointService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TransactionService {
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private BookRepository bookRepository;
    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private BorrowRepository borrowRepository;
    @Autowired
    private UserService userService;

    /**
     * Create new Transaction - Validate(User,Member,Book) --> check Eligability(Member,Book) --> Create Transaction --> Create Borrow -->Return Transaction
     * renew Transaction - Validate(User,TransactionID) --> renew
     * End Transaction - Validate(User,TransactionID) --> End
     *
     */
    public ResponseEntity<ReqestDTO.ApiResponse<?>> beginTransaction(HttpSession session,int memberID,int bookID){
        if (!userService.checkPermission(session,"CAN_BEGIN_TRANSACTION",true)) return ReqestDTO.ApiResponse.NO_PERMISSION();
        Optional<Member> memberOp = memberRepository.findById(memberID);
        Optional<Book> bookOp = bookRepository.findById(bookID);
        if (memberOp.isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"INVALID_MEMBER_ID");
        if (bookOp.isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"INVALID_BOOK_ID");

        Member member = memberOp.get();
        Book book = bookOp.get();
        //checking Member
        if (member.getLeavedIn()!=null) return ReqestDTO.ApiResponse.ERROR(HttpStatus.GONE,"MEMBER_NOT_ACTIVE");
        if (getBorrowedBookCount(member.getId())>=member.getMemberLevel().getMaxBooks()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.CONFLICT,"MAX_BORROW_LIMIT_REACHED");
        //checking Book
        if (book.getRemovedDate()!=null) return ReqestDTO.ApiResponse.ERROR(HttpStatus.GONE,"BOOK_WAS_REMOVED");
        if (haveActiveTransactions(book.getId())) return ReqestDTO.ApiResponse.ERROR(HttpStatus.CONFLICT,"BOOK_HAVE_ACTIVE_TRANSACTION");
        if (book.getStatus().equalsIgnoreCase("readonly") & member.getMemberLevel().getBorrowReadOnly()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.FORBIDDEN,"MEMBER_HAVE_NO_PERMISSION_TO_BORROW_READ_ONLY");

        //Start Creating Transaction
        Transaction transaction = new Transaction(member,book,"ACTIVE",member.getMemberLevel().getFeeForDay(),member.getMemberLevel().getDueDateCount(),null);
        transaction = transactionRepository.save(transaction);
        Borrow borrow = new Borrow(transaction,0, LocalDate.now().plusDays(transaction.getDueDateCount()));
        borrow = borrowRepository.save(borrow);
        transaction.setActiveBorrow(borrow);
        transactionRepository.save(transaction);
        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(
                true,
                "SUCCESS",
                EndpointService.convertToDTO(transaction),
                0,0,1
        ));
    }
    public ResponseEntity<ReqestDTO.ApiResponse<?>> renewTransaction(HttpSession session,Integer trID){
        if (!userService.checkPermission(session,"CAN_RENEW_TRANSACTION",true)) return ReqestDTO.ApiResponse.NO_PERMISSION();
        Optional<Transaction> transactionOp = transactionRepository.findById(trID);
        if (transactionOp.isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"TRANSACTION_NOT_FOUND");

        Borrow currentBorrow = transactionOp.get().getActiveBorrow();
        Borrow newBorrow = new Borrow(currentBorrow.getTransaction(),currentBorrow.getRenewIndex()+1,LocalDate.now().plusDays(currentBorrow.getTransaction().getDueDateCount()));
        currentBorrow.setReturnedDate(LocalDate.now());
        borrowRepository.save(currentBorrow);
        borrowRepository.save(newBorrow);
        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(true,"SUCCESS",EndpointService.convertToDTO(transactionRepository.findById(newBorrow.getTransaction().getId()).orElse(null)),0,0,1));
    }
    public ResponseEntity<ReqestDTO.ApiResponse<?>> EndTransaction(HttpSession session,Integer trID){
        if (!userService.checkPermission(session,"CAN_END_TRANSACTION",true)) return ReqestDTO.ApiResponse.NO_PERMISSION();
        Optional<Transaction> transactionOp = transactionRepository.findById(trID);
        if (transactionOp.isEmpty()) return ReqestDTO.ApiResponse.ERROR(HttpStatus.BAD_REQUEST,"TRANSACTION_NOT_FOUND");

        Transaction transaction = transactionOp.get();
        Borrow lastBorrow = transaction.getActiveBorrow();
        lastBorrow.setReturnedDate(LocalDate.now());
        borrowRepository.save(lastBorrow);
        transaction.setTotalFee(getTotalFee(transaction.getId()));
        transaction.setStatus("ENDED");
        transaction = transactionRepository.save(transaction);

        return ResponseEntity.ok(new ReqestDTO.ApiResponse<>(true,"SUCCESS", EndpointService.convertToDTO(transaction),0,0,1));
    }

    private BigDecimal getTotalFee(Integer id) {
        Optional<Transaction> transactionOp = transactionRepository.findById(id);
        if (transactionOp.isEmpty()) throw new IllegalArgumentException("Invalid Transaction id of "+id);
        ResponseDTO.TransactionDTO dto = ResponseDTO.TransactionDTO.toDTO(transactionOp.get());
        try {
            return FeeCalculationLoader.feeCalculator.calculateFee(dto, LocalDateTime.now());
        }catch (Exception e){
            throw new IllegalStateException("[Critical Business Error] FEE Calculation Failed, Invalid Transaction State. Exiting to Prevent Business Logic Violations.\n"+dto.toString());
        }
    }

    private int getBorrowedBookCount(int memberID){
        List<Transaction> ActiveTransactions = transactionRepository.findByMember_idAndStatusIgnoreCase(memberID,"active");
        return ActiveTransactions.size();
    }
    public boolean haveActiveTransactions(int bookID){
        List<Transaction> transactions = transactionRepository.findByBook_idAndStatusIgnoreCase(bookID,"active");
        return !transactions.isEmpty();
    }
}
