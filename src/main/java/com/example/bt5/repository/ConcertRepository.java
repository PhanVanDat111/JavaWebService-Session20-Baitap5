package com.example.bt5.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.bt5.entity.Concert;

@Repository
public interface ConcertRepository extends JpaRepository<Concert, Long> {
}
