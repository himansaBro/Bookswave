package com.codehck.BooksWave.DTO;

import com.codehck.BooksWave.Repositories.*;
import com.codehck.BooksWave.app.MemberLevelService;
import com.codehck.BooksWave.app.TransactionService;
import com.codehck.BooksWave.app.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class BeanHolder {

    // Static holder
    private static BeanHolder instance;

    // Public fields used by 54 files
    public MemberLevelService memberLevelService;
    public TransactionService transactionService;
    public UserService userService;
    public BookRepository bookRepository;
    public BorrowRepository borrowRepository;
    public ImporterRepository importerRepository;
    public MemberLevelRepository memberLevelRepository;
    public PublisherRepository publisherRepository;
    public TransactionRepository transactionRepository;
    public UserLevelRepository userLevelRepository;
    public UserRepository userRepository;
    public WriterRepository writerRepository;
    public MemberRepository memberRepository;

    // Private autowired fields
    @Autowired
    private MemberRepository _memberRepository;
    @Autowired
    private MemberLevelService _memberLevelService;
    @Autowired
    private TransactionService _transactionService;
    @Autowired
    private UserService _userService;
    @Autowired
    private BookRepository _bookRepository;
    @Autowired
    private BorrowRepository _borrowRepository;
    @Autowired
    private ImporterRepository _importerRepository;
    @Autowired
    private MemberLevelRepository _memberLevelRepository;
    @Autowired
    private PublisherRepository _publisherRepository;
    @Autowired
    private TransactionRepository _transactionRepository;
    @Autowired
    private UserLevelRepository _userLevelRepository;
    @Autowired
    private UserRepository _userRepository;
    @Autowired
    private WriterRepository _writerRepository;

    @PostConstruct
    public void init() {
        instance = this;

        // Assign public fields from injected private ones
        memberRepository=_memberRepository;
        memberLevelService = _memberLevelService;
        transactionService = _transactionService;
        userService = _userService;
        bookRepository = _bookRepository;
        borrowRepository = _borrowRepository;
        importerRepository = _importerRepository;
        memberLevelRepository = _memberLevelRepository;
        publisherRepository = _publisherRepository;
        transactionRepository = _transactionRepository;
        userLevelRepository = _userLevelRepository;
        userRepository = _userRepository;
        writerRepository = _writerRepository;
    }

    // This is the missing method!
    public static BeanHolder instance() {
        return instance;
    }
}