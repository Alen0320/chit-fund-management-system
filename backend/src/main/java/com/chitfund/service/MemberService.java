package com.chitfund.service;

import com.chitfund.exception.BadRequestException;
import com.chitfund.exception.ResourceNotFoundException;
import com.chitfund.model.ChitGroup;
import com.chitfund.model.Member;
import com.chitfund.repository.ChitGroupRepository;
import com.chitfund.repository.MemberRepository;
import org.springframework.stereotype.Service;


@Service
public class MemberService {

    private final MemberRepository memberRepo;
    private final ChitGroupRepository groupRepo;

    public MemberService(MemberRepository memberRepo, ChitGroupRepository groupRepo) {
        this.memberRepo = memberRepo;
        this.groupRepo = groupRepo;
    }

    public Member find(Long id) {
        return memberRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id " + id));
    }

    public Member create(Member member) {
        member.setId(null);
        attachGroup(member);
        return memberRepo.save(member);
    }

    public Member update(Long id, Member incoming) {
        Member member = find(id);
        member.setName(incoming.getName());
        member.setMobile(incoming.getMobile());
        member.setEmail(incoming.getEmail());
        member.setAddress(incoming.getAddress());
        member.setChitGroup(incoming.getChitGroup());
        attachGroup(member);
        return memberRepo.save(member);
    }

    public void removeFromGroup(Long id) {
        Member member = find(id);
        if (member.getChitGroup() == null) {
            throw new BadRequestException("This member is not enrolled in any chit group");
        }
        member.setChitGroup(null);
        memberRepo.save(member);
    }


    private void attachGroup(Member member) {
        if (member.getChitGroup() == null || member.getChitGroup().getId() == null) {
            member.setChitGroup(null);
            return;
        }

        Long groupId = member.getChitGroup().getId();
        ChitGroup group = groupRepo.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Chit group not found with id " + groupId));

        long enrolled = memberRepo.countByChitGroupId(groupId);
        boolean alreadyInThisGroup = member.getId() != null
                && memberRepo.existsByIdAndChitGroupId(member.getId(), groupId);
        if (alreadyInThisGroup) {
            enrolled--; 
        }

        if (enrolled >= group.getNumberOfMembers()) {
            throw new BadRequestException("'" + group.getGroupName() + "' is already full ("
                    + group.getNumberOfMembers() + " members)");
        }
        member.setChitGroup(group);
    }
}
