package com.chitfund.controller;

import com.chitfund.exception.BadRequestException;
import com.chitfund.model.Member;
import com.chitfund.repository.MemberRepository;
import com.chitfund.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


// "Register" creates a new member and puts them straight into a group.
@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final MemberRepository memberRepo;
    private final MemberService memberService;

    public EnrollmentController(MemberRepository memberRepo, MemberService memberService) {
        this.memberRepo = memberRepo;
        this.memberService = memberService;
    }

    @GetMapping
    public List<Member> getEnrolled(@RequestParam(required = false) String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            return memberRepo.searchEnrolled(keyword.trim());
        }
        return memberRepo.findByChitGroupIsNotNullOrderByIdDesc();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Member register(@Valid @RequestBody Member member) {
        requireGroup(member);
        return memberService.create(member);
    }

    @PutMapping("/{memberId}")
    public Member updateEnrollment(@PathVariable Long memberId, @Valid @RequestBody Member member) {
        requireGroup(member);
        return memberService.update(memberId, member);
    }

  
    @DeleteMapping("/{memberId}")
    public Map<String, String> removeFromGroup(@PathVariable Long memberId) {
        memberService.removeFromGroup(memberId);
        return Map.of("message", "Member removed from the chit group");
    }

    private void requireGroup(Member member) {
        if (member.getChitGroup() == null || member.getChitGroup().getId() == null) {
            throw new BadRequestException("Please select a chit group");
        }
    }
}
