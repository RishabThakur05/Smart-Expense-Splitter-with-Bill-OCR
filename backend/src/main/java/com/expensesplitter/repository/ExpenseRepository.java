package com.expensesplitter.repository;

import com.expensesplitter.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    
    List<Expense> findByGroupId(Long groupId);
    
    List<Expense> findByPaidById(Long paidById);
    
    @Query("SELECT e FROM Expense e WHERE e.group.id = :groupId ORDER BY e.createdAt DESC")
    List<Expense> findExpensesByGroupOrderByDate(@Param("groupId") Long groupId);
    
    @Query("SELECT e FROM Expense e WHERE e.paidBy.id = :userId AND e.group.id = :groupId")
    List<Expense> findExpensesByUserAndGroup(@Param("userId") Long userId, @Param("groupId") Long groupId);
}

