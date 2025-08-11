package com.expensesplitter.controller;

import com.expensesplitter.entity.*;
import com.expensesplitter.service.OcrService;
import com.expensesplitter.service.ExpenseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/bills")
@CrossOrigin(origins = "http://localhost:3000")
public class BillController {
    
    @Autowired
    private OcrService ocrService;
    
    @Autowired
    private ExpenseService expenseService;
    
    @PostMapping("/upload")
    public ResponseEntity<?> uploadBill(
            @RequestParam("file") MultipartFile file,
            @RequestParam("groupId") Long groupId,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("paidBy") Long paidById) {
        
        try {
            // Extract text using OCR
            String ocrText = ocrService.extractText(file);
            
            // Parse the extracted text
            OcrService.OcrResult ocrResult = ocrService.parseExpenseData(ocrText);
            
            // Create expense with OCR data
            Expense expense = expenseService.createExpenseFromOcr(
                title, 
                description, 
                ocrResult, 
                groupId, 
                paidById
            );
            
            return ResponseEntity.ok(Map.of(
                "message", "Bill processed successfully",
                "expenseId", expense.getId(),
                "ocrText", ocrText,
                "totalAmount", expense.getTotalAmount(),
                "items", expense.getItems()
            ));
            
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Failed to read image file: " + e.getMessage()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Failed to process bill: " + e.getMessage()
            ));
        }
    }
    
    @PostMapping("/process")
    public ResponseEntity<?> processOcrText(
            @RequestBody Map<String, Object> request) {
        
        try {
            String ocrText = (String) request.get("ocrText");
            String title = (String) request.get("title");
            String description = (String) request.get("description");
            Long groupId = Long.valueOf(request.get("groupId").toString());
            Long paidById = Long.valueOf(request.get("paidById").toString());
            
            // Parse the OCR text
            OcrService.OcrResult ocrResult = ocrService.parseExpenseData(ocrText);
            
            // Create expense
            Expense expense = expenseService.createExpenseFromOcr(
                title, 
                description, 
                ocrResult, 
                groupId, 
                paidById
            );
            
            return ResponseEntity.ok(Map.of(
                "message", "Expense created successfully",
                "expenseId", expense.getId(),
                "totalAmount", expense.getTotalAmount(),
                "items", expense.getItems()
            ));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Failed to process OCR text: " + e.getMessage()
            ));
        }
    }
    
    @GetMapping("/{expenseId}")
    public ResponseEntity<?> getExpenseDetails(@PathVariable Long expenseId) {
        try {
            Expense expense = expenseService.getExpenseById(expenseId);
            return ResponseEntity.ok(expense);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Failed to get expense: " + e.getMessage()
            ));
        }
    }
    
    @GetMapping("/group/{groupId}")
    public ResponseEntity<?> getGroupExpenses(@PathVariable Long groupId) {
        try {
            List<Expense> expenses = expenseService.getExpensesByGroup(groupId);
            return ResponseEntity.ok(expenses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Failed to get group expenses: " + e.getMessage()
            ));
        }
    }
    
    @PostMapping("/{expenseId}/split")
    public ResponseEntity<?> splitExpense(
            @PathVariable Long expenseId,
            @RequestBody Map<String, Object> request) {
        
        try {
            @SuppressWarnings("unchecked")
            List<Long> memberIds = (List<Long>) request.get("memberIds");
            String splitType = (String) request.get("splitType"); // "equal", "percentage", "custom"
            
            List<ExpenseShare> shares = expenseService.splitExpense(expenseId, memberIds, splitType);
            
            return ResponseEntity.ok(Map.of(
                "message", "Expense split successfully",
                "shares", shares
            ));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Failed to split expense: " + e.getMessage()
            ));
        }
    }
    
    @PostMapping("/{expenseId}/mark-paid")
    public ResponseEntity<?> markExpenseAsPaid(
            @PathVariable Long expenseId,
            @RequestBody Map<String, Object> request) {
        
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            expenseService.markShareAsPaid(expenseId, userId);
            
            return ResponseEntity.ok(Map.of(
                "message", "Payment marked as received successfully"
            ));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Failed to mark payment: " + e.getMessage()
            ));
        }
    }
}

