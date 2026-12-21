package com.rwigi.donatetrust.repository;

import com.rwigi.donatetrust.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
}