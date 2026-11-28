package com.chitfund.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "auctions")
@Getter
@Setter
public class Auction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Please select a chit group")
    @ManyToOne
    @JoinColumn(name = "chit_group_id", nullable = false)
    private ChitGroup chitGroup;

    @NotNull(message = "Please select the auction winner")
    @ManyToOne
    @JoinColumn(name = "winner_id", nullable = false)
    private Member winner;

    @NotNull(message = "Bid amount is required")
    @Positive(message = "Bid amount must be greater than 0")
    private BigDecimal bidAmount;

    @NotNull(message = "Auction date is required")
    private LocalDate auctionDate;
}
