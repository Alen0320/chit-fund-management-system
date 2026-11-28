package com.chitfund.controller;

import com.chitfund.repository.AuctionRepository;
import com.chitfund.repository.ChitGroupRepository;
import com.chitfund.repository.MemberRepository;
import com.chitfund.repository.MonthlyCollectionRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final ChitGroupRepository groupRepo;
    private final MemberRepository memberRepo;
    private final MonthlyCollectionRepository collectionRepo;
    private final AuctionRepository auctionRepo;

    public DashboardController(ChitGroupRepository groupRepo, MemberRepository memberRepo,
                               MonthlyCollectionRepository collectionRepo, AuctionRepository auctionRepo) {
        this.groupRepo = groupRepo;
        this.memberRepo = memberRepo;
        this.collectionRepo = collectionRepo;
        this.auctionRepo = auctionRepo;
    }

    @GetMapping
    public Map<String, Object> getSummary() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalGroups", groupRepo.count());
        data.put("totalMembers", memberRepo.count());
        data.put("activeGroups", groupRepo.countByStatus("ACTIVE"));
        data.put("completedGroups", groupRepo.countByStatus("COMPLETED"));
        data.put("totalCollections", collectionRepo.totalByStatus("PAID"));
        data.put("pendingCollections", collectionRepo.totalByStatus("PENDING"));
        data.put("pendingCount", collectionRepo.countByPaymentStatus("PENDING"));
        data.put("recentAuctions", auctionRepo.findTop5ByOrderByAuctionDateDescIdDesc());
        return data;
    }
}
