package com.tattoo.studio.repository;

import com.tattoo.studio.entity.MasterReview;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MasterReviewRepository extends JpaRepository<MasterReview, Long> {
    List<MasterReview> findByMasterIdAndApprovedTrueOrderByCreatedAtDesc(Long masterId);
}
