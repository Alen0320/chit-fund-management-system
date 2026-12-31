package com.chitfund.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "chit_groups")
@Getter
@Setter
public class ChitGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Group name is required")
    @Column(unique = true, nullable = false)
    private String groupName;

    @NotNull(message = "Chit amount is required")
    @Positive(message = "Chit amount must be greater than 0")
    private BigDecimal chitAmount;

    @NotNull(message = "Monthly installment is required")
    @Positive(message = "Monthly installment must be greater than 0")
    private BigDecimal monthlyInstallment;

    @NotNull(message = "Number of members is required")
    @Min(value = 1, message = "Number of members must be at least 1")
    private Integer numberOfMembers;

    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least 1 month")
    private Integer durationMonths;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    private String templateName;

    // ACTIVE, UPCOMING or COMPLETED
    @NotBlank(message = "Status is required")
    private String status;
}
