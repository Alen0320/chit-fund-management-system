package com.chitfund.controller;

import com.chitfund.exception.BadRequestException;
import com.chitfund.exception.ResourceNotFoundException;
import com.chitfund.model.Auction;
import com.chitfund.model.ChitGroup;
import com.chitfund.model.Member;
import com.chitfund.repository.AuctionRepository;
import com.chitfund.repository.ChitGroupRepository;
import com.chitfund.repository.MemberRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auctions")
public class AuctionController {

    private final AuctionRepository auctionRepo;
    private final ChitGroupRepository groupRepo;
    private final MemberRepository memberRepo;

    public AuctionController(AuctionRepository auctionRepo, ChitGroupRepository groupRepo,
                             MemberRepository memberRepo) {
        this.auctionRepo = auctionRepo;
        this.groupRepo = groupRepo;
        this.memberRepo = memberRepo;
    }

    
    @GetMapping
    public List<Auction> getAll(@RequestParam(required = false) String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            return auctionRepo.search(keyword.trim());
        }
        return auctionRepo.findAll(Sort.by(Sort.Direction.DESC, "auctionDate", "id"));
    }

    @GetMapping("/{id}")
    public Auction getOne(@PathVariable Long id) {
        return find(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Auction create(@Valid @RequestBody Auction auction) {
        auction.setId(null);
        checkAndAttach(auction, null);
        return auctionRepo.save(auction);
    }

    @PutMapping("/{id}")
    public Auction update(@PathVariable Long id, @Valid @RequestBody Auction incoming) {
        Auction auction = find(id);
        auction.setChitGroup(incoming.getChitGroup());
        auction.setWinner(incoming.getWinner());
        auction.setBidAmount(incoming.getBidAmount());
        auction.setAuctionDate(incoming.getAuctionDate());
        checkAndAttach(auction, id);
        return auctionRepo.save(auction);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        auctionRepo.delete(find(id));
        return Map.of("message", "Auction deleted successfully");
    }

    private Auction find(Long id) {
        return auctionRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Auction not found with id " + id));
    }

    // The client only sends ids for the group and winner. Load the real rows and
    // make sure the auction makes sense before saving.
    private void checkAndAttach(Auction auction, Long auctionId) {
        Long groupId = auction.getChitGroup().getId();
        Long winnerId = auction.getWinner().getId();

        ChitGroup group = groupRepo.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Chit group not found"));
        Member winner = memberRepo.findById(winnerId)
                .orElseThrow(() -> new ResourceNotFoundException("Winner (member) not found"));

        if (!memberRepo.existsByIdAndChitGroupId(winnerId, groupId)) {
            throw new BadRequestException(winner.getName() + " is not a member of " + group.getGroupName());
        }
        if (auction.getBidAmount().compareTo(group.getChitAmount()) > 0) {
            throw new BadRequestException("Bid amount cannot be more than the chit amount");
        }
        if (auctionRepo.winnerAlreadyWon(groupId, winnerId, auctionId == null ? -1L : auctionId)) {
            throw new BadRequestException(winner.getName() + " has already won an auction in this group");
        }

        auction.setChitGroup(group);
        auction.setWinner(winner);
    }
}
