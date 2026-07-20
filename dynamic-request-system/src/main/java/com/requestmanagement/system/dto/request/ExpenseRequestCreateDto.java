package com.requestmanagement.system.dto.request;

import com.requestmanagement.system.entity.enums.ExpenseCategory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExpenseRequestCreateDto {
    private ExpenseCategory category;
    private BigDecimal amount;
    private LocalDate receiptDate;
    private String invoiceNumber;
    private String description;

}
