package com.chitfund.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.*;

@Entity
@Table(name = "chit_templates")
@Getter
@Setter
public class ChitTemplate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "Template name is required")
    private String name;
    @NotNull @Positive
    private BigDecimal schemeAmount;
    @NotNull @Min(1)
    private Integer installments;
    @NotNull @Min(1)
    private Integer members;
    @NotNull @PositiveOrZero
    private BigDecimal commission;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "chit_template_rows")
    @OrderBy("sno")
    private List<Row> schedule = new ArrayList<>();

    @Embeddable
    @Getter
    @Setter
    public static class Row {
        private Integer sno;
        private BigDecimal installment;
        private BigDecimal discount;
        private BigDecimal auctionAmount;
    }
}
