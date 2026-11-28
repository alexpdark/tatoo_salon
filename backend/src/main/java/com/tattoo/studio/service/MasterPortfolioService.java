package com.tattoo.studio.service;

import com.tattoo.studio.dto.master.PortfolioItemRequest;
import com.tattoo.studio.dto.master.PortfolioItemResponse;
import com.tattoo.studio.entity.Master;
import com.tattoo.studio.entity.MasterPortfolio;
import com.tattoo.studio.mapper.MasterPortfolioMapper;
import com.tattoo.studio.repository.MasterPortfolioRepository;
import com.tattoo.studio.repository.MasterRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MasterPortfolioService {
    private final MasterRepository masters;
    private final MasterPortfolioRepository portfolio;
    private final MasterPortfolioMapper mapper;

    public MasterPortfolioService(
            MasterRepository masters,
            MasterPortfolioRepository portfolio,
            MasterPortfolioMapper mapper) {
        this.masters = masters;
        this.portfolio = portfolio;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<PortfolioItemResponse> findByMaster(Long masterId) {
        getMaster(masterId);
        return portfolio.findByMasterIdOrderByPositionAscIdAsc(masterId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional
    public PortfolioItemResponse create(Long masterId, PortfolioItemRequest request) {
        MasterPortfolio item = new MasterPortfolio();
        item.setMaster(getMaster(masterId));
        apply(item, request);
        return mapper.toResponse(portfolio.save(item));
    }

    @Transactional
    public void delete(Long masterId, Long itemId) {
        MasterPortfolio item = portfolio.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("Элемент портфолио не найден"));
        if (!item.getMaster().getId().equals(masterId)) {
            throw new EntityNotFoundException("Элемент портфолио не найден");
        }
        portfolio.delete(item);
    }

    private void apply(MasterPortfolio item, PortfolioItemRequest request) {
        item.setImageUrl(request.imageUrl().trim());
        item.setTitle(request.title());
        item.setDescription(request.description());
        item.setPosition(request.position() == null ? 0 : request.position());
    }

    private Master getMaster(Long id) {
        return masters.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Мастер не найден"));
    }
}
