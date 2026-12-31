package com.chitfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.chitfund.model.MonthlyCollection;

import java.math.BigDecimal;
import java.util.List;

public interface MonthlyCollectionRepository extends JpaRepository<MonthlyCollection, Long> {

    @Query("select c from MonthlyCollection c where lower(c.member.name) like lower(concat('%', :k, '%')) " +
           "or lower(c.chitGroup.groupName) like lower(concat('%', :k, '%')) order by c.paymentDate desc")
    List<MonthlyCollection> search(@Param("k") String keyword);

    @Query("select coalesce(sum(c.installmentAmount), 0) from MonthlyCollection c where c.paymentStatus = :status")
    BigDecimal totalByStatus(@Param("status") String status);

    java.util.List<MonthlyCollection> findByMemberIdAndChitGroupIdAndPaymentStatusOrderByPaymentDateAscIdAsc(
            Long memberId, Long groupId, String status);

    long countByPaymentStatus(String status);
}
