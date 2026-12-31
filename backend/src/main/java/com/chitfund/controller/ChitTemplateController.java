package com.chitfund.controller;

import com.chitfund.model.ChitTemplate;
import com.chitfund.repository.ChitTemplateRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/templates")
public class ChitTemplateController {
    private final ChitTemplateRepository repo;

    public ChitTemplateController(ChitTemplateRepository repo) { this.repo = repo; }

    @GetMapping
    public List<ChitTemplate> all() { return repo.findAll(); }

    @PostMapping
    public ChitTemplate create(@Valid @RequestBody ChitTemplate template) {
        template.setId(null);
        return repo.save(template);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) { repo.deleteById(id); }
}
