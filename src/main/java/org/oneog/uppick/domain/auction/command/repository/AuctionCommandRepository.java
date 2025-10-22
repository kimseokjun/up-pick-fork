package org.oneog.uppick.domain.auction.command.repository;

import org.oneog.uppick.domain.auction.entity.Auction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuctionCommandRepository extends JpaRepository<Auction, Long> {

}
