package com.tattoo.studio.service;

import com.tattoo.studio.dto.master.MasterReviewResponse;
import com.tattoo.studio.entity.MasterReview;
import com.tattoo.studio.repository.MasterReviewRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MasterReviewService {
    private final MasterReviewRepository reviews;

    public MasterReviewService(MasterReviewRepository reviews) {
        this.reviews = reviews;
    }

    @Transactional(readOnly = true)
    public List<MasterReviewResponse> findApprovedByMaster(Long masterId) {
        return reviews.findByMasterIdAndApprovedTrueOrderByCreatedAtDesc(masterId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private MasterReviewResponse toResponse(MasterReview review) {
        return new MasterReviewResponse(
                review.getId(),
                review.getClientName(),
                review.getRating(),
                review.getComment(),
                review.getWorkImageUrl(),
                review.getCreatedAt());
    }
}
