package com.pallavi.LoanManagementSystem.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pallavi.LoanManagementSystem.entity.Loan;

public interface LoanRepo extends JpaRepository<Loan, Long> {

}
