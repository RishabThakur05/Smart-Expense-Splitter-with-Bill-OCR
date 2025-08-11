package com.expensesplitter.service;

import com.expensesplitter.entity.*;
import com.expensesplitter.repository.ExpenseRepository;
import com.expensesplitter.repository.GroupRepository;
import com.expensesplitter.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ExpenseService {
    
    @Autowired
    private ExpenseRepository expenseRepository;
    
    @Autowired
    private GroupRepository groupRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    public Expense createExpenseFromOcr(String title, String description, 
                                      OcrService.OcrResult ocrResult, 
                                      Long groupId, Long paidById) {
        
        Group group = groupRepository.findById(groupId)
            .orElseThrow(() -> new RuntimeException("Group not found"));
        
        User paidBy = userRepository.findById(paidById)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Create expense
        Expense expense = new Expense(title, description, ocrResult.getTotalAmount(), paidBy, group);
        expense.setOcrText(ocrResult.getRawText());
        expense.setBillImagePath(""); // Will be set by file upload service
        
        // Add items from OCR
        if (ocrResult.getItems() != null) {
            for (OcrService.ExpenseItem ocrItem : ocrResult.getItems()) {
                ExpenseItem item = new ExpenseItem();
                item.setName(ocrItem.getName());
                item.setPrice(ocrItem.getPrice());
                item.setQuantity(ocrItem.getQuantity());
                item.setTotalPrice(ocrItem.getTotalPrice());
                item.setOcrLineNumber(ocrItem.getOcrLineNumber());
                expense.addItem(item);
            }
        }
        
        // Save expense
        expense = expenseRepository.save(expense);
        
        // Automatically split expense equally among group members
        autoSplitExpense(expense);
        
        return expense;
    }
    
    public Expense getExpenseById(Long expenseId) {
        return expenseRepository.findById(expenseId)
            .orElseThrow(() -> new RuntimeException("Expense not found"));
    }
    
    public List<Expense> getExpensesByGroup(Long groupId) {
        return expenseRepository.findByGroupId(groupId);
    }
    
    public List<ExpenseShare> splitExpense(Long expenseId, List<Long> memberIds, String splitType) {
        Expense expense = getExpenseById(expenseId);
        List<ExpenseShare> shares = new ArrayList<>();
        
        switch (splitType.toLowerCase()) {
            case "equal":
                shares = splitEqually(expense, memberIds);
                break;
            case "percentage":
                shares = splitByPercentage(expense, memberIds);
                break;
            case "custom":
                // Custom splitting logic would go here
                shares = splitEqually(expense, memberIds);
                break;
            default:
                shares = splitEqually(expense, memberIds);
        }
        
        // Save shares
        expense.setShares(shares);
        expenseRepository.save(expense);
        
        return shares;
    }
    
    private List<ExpenseShare> splitEqually(Expense expense, List<Long> memberIds) {
        List<ExpenseShare> shares = new ArrayList<>();
        BigDecimal amountPerPerson = expense.getTotalAmount()
            .divide(BigDecimal.valueOf(memberIds.size()), 2, RoundingMode.HALF_UP);
        
        for (Long memberId : memberIds) {
            User member = userRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("Member not found"));
            
            ExpenseShare share = new ExpenseShare(expense, member, amountPerPerson);
            share.setPercentage(100.0 / memberIds.size());
            shares.add(share);
        }
        
        return shares;
    }
    
    private List<ExpenseShare> splitByPercentage(Expense expense, List<Long> memberIds) {
        // This would implement percentage-based splitting
        // For now, return equal split
        return splitEqually(expense, memberIds);
    }
    
    private void autoSplitExpense(Expense expense) {
        Group group = expense.getGroup();
        List<Long> memberIds = group.getMembers().stream()
            .map(User::getId)
            .toList();
        
        if (!memberIds.isEmpty()) {
            splitExpense(expense.getId(), memberIds, "equal");
        }
    }
    
    public void markShareAsPaid(Long expenseId, Long userId) {
        Expense expense = getExpenseById(expenseId);
        Optional<ExpenseShare> shareOpt = expense.getShares().stream()
            .filter(share -> share.getUser().getId().equals(userId))
            .findFirst();
        
        if (shareOpt.isPresent()) {
            ExpenseShare share = shareOpt.get();
            share.markAsPaid();
            expenseRepository.save(expense);
        }
    }
    
    public BigDecimal getTotalOwedByUser(Long userId, Long groupId) {
        List<Expense> expenses = getExpensesByGroup(groupId);
        BigDecimal totalOwed = BigDecimal.ZERO;
        
        for (Expense expense : expenses) {
            Optional<ExpenseShare> shareOpt = expense.getShares().stream()
                .filter(share -> share.getUser().getId().equals(userId))
                .findFirst();
            
            if (shareOpt.isPresent()) {
                ExpenseShare share = shareOpt.get();
                if (!share.getIsPaid()) {
                    totalOwed = totalOwed.add(share.getAmount());
                }
            }
        }
        
        return totalOwed;
    }
    
    public BigDecimal getTotalOwedToUser(Long userId, Long groupId) {
        List<Expense> expenses = getExpensesByGroup(groupId);
        BigDecimal totalOwed = BigDecimal.ZERO;
        
        for (Expense expense : expenses) {
            if (expense.getPaidBy().getId().equals(userId)) {
                BigDecimal totalPaid = expense.getTotalAmount();
                BigDecimal totalCollected = expense.getShares().stream()
                    .filter(ExpenseShare::getIsPaid)
                    .map(ExpenseShare::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                totalOwed = totalOwed.add(totalPaid.subtract(totalCollected));
            }
        }
        
        return totalOwed;
    }
}

