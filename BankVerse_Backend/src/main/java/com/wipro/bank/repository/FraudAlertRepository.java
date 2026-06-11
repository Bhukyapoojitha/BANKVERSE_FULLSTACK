package com.wipro.bank.repository;



import com.wipro.bank.entity.FraudAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FraudAlertRepository extends JpaRepository<FraudAlert, Long> {
    List<FraudAlert> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<FraudAlert> findByResolved(boolean resolved);
    long countByUserIdAndResolved(Long userId, boolean resolved);
}
