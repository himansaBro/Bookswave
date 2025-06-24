package com.codehck.BooksWave.PluginSystem.BookWavePlugin;

import com.codehck.BooksWave.DTO.ResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public interface FeeCalculator {
    public Map<String,String> ModuleInfo();
    public BigDecimal calculateFee(ResponseDTO.TransactionDTO transactionDTO, LocalDateTime currentDate) throws Exception;
}
