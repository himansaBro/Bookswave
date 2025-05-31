package com.codehck.BooksWave.Repositories;

import com.codehck.BooksWave.Entities.MemberLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MemberLevelRepository extends JpaRepository<MemberLevel, Integer> {
}
