package com.tattoo.studio.repository;

import com.tattoo.studio.entity.MasterPortfolio;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MasterPortfolioRepository extends JpaRepository<MasterPortfolio, Long> {
    List<MasterPortfolio> findByMasterIdOrderByPositionAscIdAsc(Long masterId);
}
