package com.tattoo.studio.controller;

import com.tattoo.studio.dto.master.MasterRequest;
import com.tattoo.studio.dto.master.MasterResponse;
import com.tattoo.studio.service.MasterService;
import com.tattoo.studio.service.MasterPortfolioService;
import com.tattoo.studio.service.MasterReviewService;
import com.tattoo.studio.dto.master.PortfolioItemRequest;
import com.tattoo.studio.dto.master.PortfolioItemResponse;
import java.util.List;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/masters")
@Tag(name = "Masters")
public class MasterController {
    private final MasterService masters;
    private final MasterPortfolioService portfolio;
    private final MasterReviewService reviews;

    public MasterController(
            MasterService masters,
            MasterPortfolioService portfolio,
            MasterReviewService reviews) {
        this.masters = masters;
        this.portfolio = portfolio;
        this.reviews = reviews;
    }

    @GetMapping
    public Page<MasterResponse> findAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return masters.findAll(search, active == null ? Boolean.TRUE : active, pageable);
    }

    @GetMapping("/{id}")
    public MasterResponse findById(@PathVariable Long id) {
        return masters.findById(id);
    }

    @GetMapping("/{id}/portfolio")
    public List<PortfolioItemResponse> portfolio(@PathVariable Long id) {
        return portfolio.findByMaster(id);
    }

    @GetMapping("/{id}/reviews")
    public List<com.tattoo.studio.dto.master.MasterReviewResponse> reviews(
            @PathVariable Long id) {
        return reviews.findApprovedByMaster(id);
    }

    @PostMapping("/{id}/portfolio")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public PortfolioItemResponse addPortfolio(
            @PathVariable Long id,
            @Valid @RequestBody PortfolioItemRequest request) {
        return portfolio.create(id, request);
    }

    @DeleteMapping("/{masterId}/portfolio/{itemId}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePortfolio(
            @PathVariable Long masterId,
            @PathVariable Long itemId) {
        portfolio.delete(masterId, itemId);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public MasterResponse create(@Valid @RequestBody MasterRequest request) {
        return masters.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public MasterResponse update(
            @PathVariable Long id,
            @Valid @RequestBody MasterRequest request) {
        return masters.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        masters.delete(id);
    }
}
