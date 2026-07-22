package com.requestmanagement.system.entity;

import com.requestmanagement.system.entity.enums.ExpenseCategory;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "expense_requests")
@DiscriminatorValue("EXPENSE")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ExpenseRequest extends Request{


    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 30)
    private ExpenseCategory category;

    @NotNull
    @Positive
    @Column(nullable = false,precision = 12,scale = 2)
    private BigDecimal amount;

    @NotNull
    @Column(name = "receipt_date",nullable = false)
    private LocalDate receiptDate;

    @Column(name = "invoice_number",length = 50)
    private String invoiceNumber;

    @Column(length = 1000)
    private String description;
}
