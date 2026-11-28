package com.chitfund.controller;

import com.chitfund.exception.BadRequestException;
import com.chitfund.exception.ResourceNotFoundException;
import com.chitfund.model.ChitGroup;
import com.chitfund.model.Member;
import com.chitfund.model.MonthlyCollection;
import com.chitfund.repository.ChitGroupRepository;
import com.chitfund.repository.MemberRepository;
import com.chitfund.repository.MonthlyCollectionRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/collections")
public class CollectionController {

    private final MonthlyCollectionRepository collectionRepo;
    private final ChitGroupRepository groupRepo;
    private final MemberRepository memberRepo;

    public CollectionController(MonthlyCollectionRepository collectionRepo, ChitGroupRepository groupRepo,
                                MemberRepository memberRepo) {
        this.collectionRepo = collectionRepo;
        this.groupRepo = groupRepo;
        this.memberRepo = memberRepo;
    }

    // search by member name or group name using ?keyword=
    @GetMapping
    public List<MonthlyCollection> getAll(@RequestParam(required = false) String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            return collectionRepo.search(keyword.trim());
        }
        return collectionRepo.findAll(Sort.by(Sort.Direction.DESC, "paymentDate", "id"));
    }

    @GetMapping("/{id}")
    public MonthlyCollection getOne(@PathVariable Long id) {
        return find(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MonthlyCollection create(@Valid @RequestBody MonthlyCollection collection) {
        collection.setId(null);
        checkAndAttach(collection);
        return collectionRepo.save(collection);
    }

    @PutMapping("/{id}")
    public MonthlyCollection update(@PathVariable Long id, @Valid @RequestBody MonthlyCollection incoming) {
        MonthlyCollection collection = find(id);
        collection.setMember(incoming.getMember());
        collection.setChitGroup(incoming.getChitGroup());
        collection.setInstallmentAmount(incoming.getInstallmentAmount());
        collection.setPaymentDate(incoming.getPaymentDate());
        collection.setPaymentMode(incoming.getPaymentMode());
        collection.setPaymentStatus(incoming.getPaymentStatus());
        checkAndAttach(collection);
        return collectionRepo.save(collection);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        collectionRepo.delete(find(id));
        return Map.of("message", "Collection deleted successfully");
    }

    private MonthlyCollection find(Long id) {
        return collectionRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Collection not found with id " + id));
    }

    private void checkAndAttach(MonthlyCollection collection) {
        Long memberId = collection.getMember().getId();
        Long groupId = collection.getChitGroup().getId();

        Member member = memberRepo.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found"));
        ChitGroup group = groupRepo.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Chit group not found"));

        if (!memberRepo.existsByIdAndChitGroupId(memberId, groupId)) {
            throw new BadRequestException(member.getName() + " is not enrolled in " + group.getGroupName());
        }
        collection.setMember(member);
        collection.setChitGroup(group);
    }
}
