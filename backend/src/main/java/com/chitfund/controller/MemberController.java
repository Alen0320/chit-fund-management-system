package com.chitfund.controller;

import com.chitfund.model.Member;
import com.chitfund.repository.MemberRepository;
import com.chitfund.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberRepository memberRepo;
    private final MemberService memberService;

    public MemberController(MemberRepository memberRepo, MemberService memberService) {
        this.memberRepo = memberRepo;
        this.memberService = memberService;
    }

    // search by name, mobile or email using ?keyword=
    @GetMapping
    public List<Member> getAll(@RequestParam(required = false) String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            return memberRepo.search(keyword.trim());
        }
        return memberRepo.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @GetMapping("/{id}")
    public Member getOne(@PathVariable Long id) {
        return memberService.find(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Member create(@Valid @RequestBody Member member) {
        return memberService.create(member);
    }

    @PutMapping("/{id}")
    public Member update(@PathVariable Long id, @Valid @RequestBody Member member) {
        return memberService.update(id, member);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        memberRepo.delete(memberService.find(id));
        return Map.of("message", "Member deleted successfully");
    }
}
