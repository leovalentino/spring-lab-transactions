package com.example.springcorelab.isolation.repository;

import com.example.springcorelab.isolation.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {
    @Query("SELECT COUNT(s) FROM Stock s WHERE s.quantity > 5")
    long countByQuantityGreaterThanFive();
}
