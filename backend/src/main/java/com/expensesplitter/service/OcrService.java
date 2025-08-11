package com.expensesplitter.service;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class OcrService {
    
    @Value("${tesseract.data.path}")
    private String tessDataPath;
    
    @Value("${tesseract.language}")
    private String language;
    
    private Tesseract tesseract;
    
    public OcrService() {
        initializeTesseract();
    }
    
    private void initializeTesseract() {
        try {
            tesseract = new Tesseract();
            tesseract.setDatapath(tessDataPath);
            tesseract.setLanguage(language);
            tesseract.setPageSegMode(6); // Assume uniform block of text
            tesseract.setOcrEngineMode(3); // Default, based on what is available
        } catch (Exception e) {
            System.err.println("Failed to initialize Tesseract: " + e.getMessage());
        }
    }
    
    public String extractText(MultipartFile file) throws IOException, TesseractException {
        if (tesseract == null) {
            throw new RuntimeException("Tesseract not initialized");
        }
        
        BufferedImage image = ImageIO.read(file.getInputStream());
        return tesseract.doOCR(image);
    }
    
    public OcrResult parseExpenseData(String ocrText) {
        OcrResult result = new OcrResult();
        result.setRawText(ocrText);
        
        // Extract total amount
        result.setTotalAmount(extractTotalAmount(ocrText));
        
        // Extract individual items
        result.setItems(extractItems(ocrText));
        
        // Extract date if available
        result.setDate(extractDate(ocrText));
        
        // Extract merchant/store name
        result.setMerchantName(extractMerchantName(ocrText));
        
        return result;
    }
    
    private BigDecimal extractTotalAmount(String text) {
        // Look for total patterns like "TOTAL: $123.45", "Total: 123.45", etc.
        Pattern totalPattern = Pattern.compile(
            "(?i)(total|amount|sum|due|balance)[:\\s]*[$]?([0-9]+[.,]?[0-9]*)",
            Pattern.CASE_INSENSITIVE
        );
        
        Matcher matcher = totalPattern.matcher(text);
        if (matcher.find()) {
            try {
                String amountStr = matcher.group(2).replace(",", "");
                return new BigDecimal(amountStr);
            } catch (NumberFormatException e) {
                // Try alternative patterns
            }
        }
        
        // Look for currency patterns at the end of lines
        Pattern currencyPattern = Pattern.compile(
            "([0-9]+[.,]?[0-9]*)[\\s]*[$]?[\\s]*$",
            Pattern.MULTILINE
        );
        
        matcher = currencyPattern.matcher(text);
        BigDecimal maxAmount = BigDecimal.ZERO;
        while (matcher.find()) {
            try {
                String amountStr = matcher.group(1).replace(",", "");
                BigDecimal amount = new BigDecimal(amountStr);
                if (amount.compareTo(maxAmount) > 0) {
                    maxAmount = amount;
                }
            } catch (NumberFormatException e) {
                // Continue to next match
            }
        }
        
        return maxAmount;
    }
    
    private List<ExpenseItem> extractItems(String text) {
        List<ExpenseItem> items = new ArrayList<>();
        
        // Split text into lines
        String[] lines = text.split("\\n");
        
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;
            
            // Look for item patterns: "Item Name $12.34" or "Item Name 12.34"
            Pattern itemPattern = Pattern.compile(
                "(.+?)[\\s]+([$]?[0-9]+[.,]?[0-9]*)[\\s]*$"
            );
            
            Matcher matcher = itemPattern.matcher(line);
            if (matcher.find()) {
                String itemName = matcher.group(1).trim();
                String priceStr = matcher.group(2).replace(",", "");
                
                // Skip if it looks like a total or tax line
                if (itemName.toLowerCase().contains("total") || 
                    itemName.toLowerCase().contains("tax") ||
                    itemName.toLowerCase().contains("subtotal")) {
                    continue;
                }
                
                try {
                    BigDecimal price = new BigDecimal(priceStr);
                    ExpenseItem item = new ExpenseItem();
                    item.setName(itemName);
                    item.setPrice(price);
                    item.setQuantity(1);
                    item.setTotalPrice(price);
                    item.setOcrLineNumber(i + 1);
                    items.add(item);
                } catch (NumberFormatException e) {
                    // Skip this line if price parsing fails
                }
            }
        }
        
        return items;
    }
    
    private String extractDate(String text) {
        // Look for date patterns
        Pattern datePattern = Pattern.compile(
            "\\b(\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4})\\b"
        );
        
        Matcher matcher = datePattern.matcher(text);
        if (matcher.find()) {
            return matcher.group(1);
        }
        
        return null;
    }
    
    private String extractMerchantName(String text) {
        // Usually the first few lines contain the merchant name
        String[] lines = text.split("\\n");
        for (int i = 0; i < Math.min(5, lines.length); i++) {
            String line = lines[i].trim();
            if (!line.isEmpty() && !line.matches(".*\\d.*")) {
                // Line without numbers might be merchant name
                if (line.length() > 3 && line.length() < 100) {
                    return line;
                }
            }
        }
        
        return "Unknown Merchant";
    }
    
    // Inner class to hold OCR parsing results
    public static class OcrResult {
        private String rawText;
        private BigDecimal totalAmount;
        private List<ExpenseItem> items;
        private String date;
        private String merchantName;
        
        // Getters and Setters
        public String getRawText() { return rawText; }
        public void setRawText(String rawText) { this.rawText = rawText; }
        
        public BigDecimal getTotalAmount() { return totalAmount; }
        public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
        
        public List<ExpenseItem> getItems() { return items; }
        public void setItems(List<ExpenseItem> items) { this.items = items; }
        
        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        
        public String getMerchantName() { return merchantName; }
        public void setMerchantName(String merchantName) { this.merchantName = merchantName; }
    }
}

