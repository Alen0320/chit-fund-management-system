package com.chitfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.chitfund.model.Member;

import java.util.List;

public interface MemberRepository extends JpaRepository<Member, Long> {

    long countByChitGroupId(Long groupId);

    boolean existsByIdAndChitGroupId(Long memberId, Long groupId);

    List<Member> findByChitGroupIsNotNullOrderByIdDesc();

    @Query("select m from Member m where lower(m.name) like lower(concat('%', :k, '%')) " +
           "or m.mobile like concat('%', :k, '%') or lower(m.email) like lower(concat('%', :k, '%')) " +
           "order by m.id desc")
    List<Member> search(@Param("k") String keyword);

    // same search, but only members who are already in a chit group
    @Query("select m from Member m where m.chitGroup is not null and (" +
           "lower(m.name) like lower(concat('%', :k, '%')) or m.mobile like concat('%', :k, '%') " +
           "or lower(m.chitGroup.groupName) like lower(concat('%', :k, '%'))) order by m.id desc")
    List<Member> searchEnrolled(@Param("k") String keyword);
}
