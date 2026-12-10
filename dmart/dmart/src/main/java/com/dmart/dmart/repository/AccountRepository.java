package com.dmart.dmart.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dmart.dmart.entity.Account;

public interface AccountRepository
        extends JpaRepository<Account, String> {

}