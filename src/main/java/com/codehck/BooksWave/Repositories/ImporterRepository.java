package com.codehck.BooksWave.Repositories;

import com.codehck.BooksWave.Entities.Importer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ImporterRepository extends JpaRepository<Importer, Integer> {
}
