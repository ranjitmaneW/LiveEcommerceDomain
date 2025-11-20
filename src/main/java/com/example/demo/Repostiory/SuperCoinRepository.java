package com.example.demo.Repostiory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.Entity.SuperCoin;

public interface SuperCoinRepository extends JpaRepository<SuperCoin, Long> {
    
    int findBalanceByCustomerEmail(String email);



}
