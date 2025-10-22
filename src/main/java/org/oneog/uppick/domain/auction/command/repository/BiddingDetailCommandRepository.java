package org.oneog.uppick.domain.auction.command.repository;

import org.oneog.uppick.domain.auction.entity.BiddingDetail;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BiddingDetailCommandRepository extends JpaRepository<BiddingDetail, Long> {

}
