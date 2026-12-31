package com.chitfund.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "monthly_collections")
@Getter
@Setter
public class MonthlyCollection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Please select a member")
    @ManyToOne
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @NotNull(message = "Please select a chit group")
    @ManyToOne
    @JoinColumn(name = "chit_group_id", nullable = false)
    private ChitGroup chitGroup;

    @NotNull(message = "Installment amount is required")
    @Positive(message = "Installment amount must be greater than 0")
    private BigDecimal installmentAmount;

    @NotNull(message = "Payment date is required")
    private LocalDate paymentDate;

    // CASH, UPI, CARD, BANK TRANSFER
    @NotBlank(message = "Payment mode is required")
    private String paymentMode;

    private String agent;
    private String receivedBy;

    // PAID or PENDING
    @NotBlank(message = "Payment status is required")
    private String paymentStatus;
}
