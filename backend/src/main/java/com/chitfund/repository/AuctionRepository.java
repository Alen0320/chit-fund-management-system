package com.chitfund.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.chitfund.model.Auction;

import java.util.List;

public interface AuctionRepository extends JpaRepository<Auction, Long> {

    List<Auction> findTop5ByOrderByAuctionDateDescIdDesc();

    @Query("select a from Auction a where lower(a.chitGroup.groupName) like lower(concat('%', :k, '%')) " +
           "or lower(a.winner.name) like lower(concat('%', :k, '%')) order by a.auctionDate desc")
    List<Auction> search(@Param("k") String keyword);

    // a member can win only once in the same chit group (pass -1 when creating a new auction)
    @Query("select count(a) > 0 from Auction a where a.chitGroup.id = :groupId " +
           "and a.winner.id = :memberId and a.id <> :ignoreId")
    boolean winnerAlreadyWon(@Param("groupId") Long groupId,
                             @Param("memberId") Long memberId,
                             @Param("ignoreId") Long ignoreId);
}
