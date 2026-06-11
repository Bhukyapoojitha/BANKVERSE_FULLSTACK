package com.wipro.bank.repository;


import com.wipro.bank.entity.LoanApplication;
import com.wipro.bank.enums.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {
    List<LoanApplication> findByUserId(Long userId);
    List<LoanApplication> findByStatus(LoanStatus status);
}