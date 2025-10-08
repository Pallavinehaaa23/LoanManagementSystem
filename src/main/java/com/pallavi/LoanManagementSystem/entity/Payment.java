package com.pallavi.LoanManagementSystem.entity;




import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double amount; // Amount paid in this payment
    private LocalDate paymentDate; // Date of the payment
    private String status; // Status of the payment (e.g., COMPLETED, PENDING)

    @ManyToOne
    @JoinColumn(name = "loan_id", nullable = false)
    private Loan loan; // Loan associated with this payment

    // Constructors
    public Payment() {
        this.paymentDate = LocalDate.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Loan getLoan() {
        return loan;
    }

}
