package com.chitfund.controller;

import com.chitfund.exception.BadRequestException;
import com.chitfund.model.*;
import com.chitfund.repository.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final MonthlyCollectionRepository collections;
    private final MemberRepository members;

    public PaymentController(MonthlyCollectionRepository collections, MemberRepository members) {
        this.collections = collections;
        this.members = members;
    }

    public record Payment(Long memberId, BigDecimal amount, LocalDate date,
                          String mode, String agent, String receivedBy) {}

    // Saves all rows or none. Money clears the oldest PENDING entries first.
    @PostMapping
    @Transactional
    public void save(@RequestBody List<Payment> payments) {
        for (Payment p : payments) {
            Member member = members.findById(p.memberId())
                    .orElseThrow(() -> new BadRequestException("Member not found"));
            ChitGroup group = member.getChitGroup();
            if (group == null || p.amount() == null || p.amount().signum() <= 0
                    || p.date() == null || p.mode() == null || p.mode().isBlank()) {
                throw new BadRequestException("Invalid payment for " + member.getName());
            }
            BigDecimal left = p.amount();
            for (MonthlyCollection due : collections
                    .findByMemberIdAndChitGroupIdAndPaymentStatusOrderByPaymentDateAscIdAsc(
                            member.getId(), group.getId(), "PENDING")) {
                if (left.compareTo(due.getInstallmentAmount()) < 0) break;
                left = left.subtract(due.getInstallmentAmount());
                fill(due, p);
            }
            if (left.signum() > 0) {
                // reduce the next pending entry by the part payment
                BigDecimal part = left;
                collections.findByMemberIdAndChitGroupIdAndPaymentStatusOrderByPaymentDateAscIdAsc(
                                member.getId(), group.getId(), "PENDING").stream().findFirst()
                        .ifPresent(due -> due.setInstallmentAmount(due.getInstallmentAmount().subtract(part)));
                MonthlyCollection paid = new MonthlyCollection();
                paid.setMember(member);
                paid.setChitGroup(group);
                paid.setInstallmentAmount(left);
                fill(paid, p);
                collections.save(paid);
            }
        }
    }

    private void fill(MonthlyCollection c, Payment p) {
        c.setPaymentStatus("PAID");
        c.setPaymentDate(p.date());
        c.setPaymentMode(p.mode());
        c.setAgent(p.agent());
        c.setReceivedBy(p.receivedBy());
    }
}
