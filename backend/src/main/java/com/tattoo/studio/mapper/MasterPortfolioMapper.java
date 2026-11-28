package com.tattoo.studio.mapper;

import com.tattoo.studio.dto.master.PortfolioItemResponse;
import com.tattoo.studio.entity.MasterPortfolio;
import org.springframework.stereotype.Component;

@Component
public class MasterPortfolioMapper {
    public PortfolioItemResponse toResponse(MasterPortfolio item) {
        return new PortfolioItemResponse(
                item.getId(),
                item.getImageUrl(),
                item.getTitle(),
                item.getDescription(),
                item.getPosition());
    }
}
