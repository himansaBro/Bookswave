package com.codehck.BooksWave.Repositories;

import com.codehck.BooksWave.Entities.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Integer> {
    List<Transaction> findByMember_idAndStatusIgnoreCase(Integer id,String status);
    List<Transaction> findByBook_idAndStatusIgnoreCase(Integer id,String status);
}
