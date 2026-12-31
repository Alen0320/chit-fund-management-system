package com.chitfund.controller;

import com.chitfund.exception.ResourceNotFoundException;
import com.chitfund.model.ChitGroup;
import com.chitfund.repository.ChitGroupRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/groups")
public class ChitGroupController {

    private final ChitGroupRepository groupRepo;

    public ChitGroupController(ChitGroupRepository groupRepo) {
        this.groupRepo = groupRepo;
    }

    // GET /api/groups            -> all groups
    // GET /api/groups?name=gold  -> search by name
    @GetMapping
    public List<ChitGroup> getAll(@RequestParam(required = false) String name) {
        if (name != null && !name.isBlank()) {
            return groupRepo.findByGroupNameContainingIgnoreCase(name.trim());
        }
        return groupRepo.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @GetMapping("/{id}")
    public ChitGroup getOne(@PathVariable Long id) {
        return find(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChitGroup create(@Valid @RequestBody ChitGroup group) {
        group.setId(null);
        return groupRepo.save(group);
    }

    @PutMapping("/{id}")
    public ChitGroup update(@PathVariable Long id, @Valid @RequestBody ChitGroup incoming) {
        ChitGroup group = find(id);
        group.setGroupName(incoming.getGroupName());
        group.setChitAmount(incoming.getChitAmount());
        group.setMonthlyInstallment(incoming.getMonthlyInstallment());
        group.setNumberOfMembers(incoming.getNumberOfMembers());
        group.setDurationMonths(incoming.getDurationMonths());
        group.setStartDate(incoming.getStartDate());
        group.setStatus(incoming.getStatus());
        group.setTemplateName(incoming.getTemplateName());
        return groupRepo.save(group);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        groupRepo.delete(find(id));
        return Map.of("message", "Chit group deleted successfully");
    }

    private ChitGroup find(Long id) {
        return groupRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Chit group not found with id " + id));
    }
}
