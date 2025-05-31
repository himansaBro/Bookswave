package com.codehck.BooksWave.Rest;

import com.codehck.BooksWave.Entities.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ResponseMassage {
    public record miniTransaction(
            int id,
            int memberId,
            String memberName,
            String memberImagePath,
            int bookId,
            String bookName,
            String bookImagePath,
            String status,
            BigDecimal dailyFee,
            int renewCount,
            int activeBorrowId,
            LocalDate dueDate,
            LocalDate returnedDate
    ){
        public static miniTransaction build(Transaction transaction){
            return new miniTransaction(
                    transaction.getId(),
                    transaction.getMember().getId(),
                    transaction.getMember().getName(),
                    transaction.getMember().getImageUrl(),
                    transaction.getBook().getId(),
                    transaction.getBook().getTitle(),
                    transaction.getBook().getImagePath(),
                    transaction.getStatus(),
                    transaction.getTotalFee(),
                    transaction.getBorrows().size(),
                    transaction.getActiveBorrow().getId(),
                    transaction.getActiveBorrow().getDueDate(),
                    transaction.getActiveBorrow().getReturnedDate()
            );
        }
     }
}
