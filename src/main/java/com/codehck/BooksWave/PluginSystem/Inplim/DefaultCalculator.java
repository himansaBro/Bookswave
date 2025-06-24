package com.codehck.BooksWave.PluginSystem.Inplim;

import com.codehck.BooksWave.DTO.ResponseDTO;
import com.codehck.BooksWave.PluginSystem.BookWavePlugin.FeeCalculator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

public class DefaultCalculator implements FeeCalculator {
    @Override
    public Map<String, String> ModuleInfo() {
        return Map.of("name","Default Calculator",
                "Logic","Multiples Due date count with fee For Day",
                "Author","CodeHack");
    }

    @Override
    public BigDecimal calculateFee(ResponseDTO.TransactionDTO transactionDTO, LocalDateTime currentDate) throws Exception{
        List<ResponseDTO.BorrowDTO> borrows = transactionDTO.borrows();
        long dueDates = 0;
        for (ResponseDTO.BorrowDTO borrow:borrows){
            if (borrow.dueDate()==null) throw new RuntimeException("Invalid Transaction, Due date is null");
            if (borrow.returnedDate()!=null){
                dueDates+= borrow.dueDate().until(borrow.returnedDate(), ChronoUnit.DAYS);
            }else{
                dueDates+= borrow.dueDate().until(currentDate.toLocalDate(),ChronoUnit.DAYS);
            }
        }
        return transactionDTO.feeForDay().multiply(BigDecimal.valueOf(dueDates));
    }
}
