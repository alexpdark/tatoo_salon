package com.tattoo.studio.service;

import com.tattoo.studio.dto.service.ServiceRequest;
import com.tattoo.studio.dto.service.ServiceResponse;
import com.tattoo.studio.entity.TattooService;
import com.tattoo.studio.mapper.TattooServiceMapper;
import com.tattoo.studio.repository.TattooServiceRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TattooServiceService {
    private final TattooServiceRepository services;
    private final TattooServiceMapper mapper;

    public TattooServiceService(
            TattooServiceRepository services,
            TattooServiceMapper mapper) {
        this.services = services;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Page<ServiceResponse> findAll(String search, Boolean active, Pageable pageable) {
        Specification<TattooService> spec = Specification.where(null);
        if (search != null && !search.isBlank()) {
            String value = "%" + search.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("name")), value),
                    cb.like(cb.lower(root.get("description")), value)));
        }
        if (active != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("active"), active));
        }
        return services.findAll(spec, pageable).map(mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ServiceResponse findById(Long id) {
        return mapper.toResponse(getService(id));
    }

    @Transactional
    public ServiceResponse create(ServiceRequest request) {
        if (services.existsByName(request.name().trim())) {
            throw new IllegalArgumentException("Услуга с таким названием уже существует");
        }
        TattooService service = new TattooService();
        apply(service, request);
        return mapper.toResponse(services.save(service));
    }

    @Transactional
    public ServiceResponse update(Long id, ServiceRequest request) {
        TattooService service = getService(id);
        if (!service.getName().equals(request.name().trim())
                && services.existsByName(request.name().trim())) {
            throw new IllegalArgumentException("Услуга с таким названием уже существует");
        }
        apply(service, request);
        return mapper.toResponse(services.save(service));
    }

    @Transactional
    public void delete(Long id) {
        TattooService service = getService(id);
        service.setActive(false);
        services.save(service);
    }

    private void apply(TattooService service, ServiceRequest request) {
        service.setName(request.name().trim());
        service.setDescription(request.description());
        service.setPrice(request.price());
        service.setDurationMinutes(request.durationMinutes());
        service.setImageUrl(request.imageUrl());
        service.setActive(request.active() == null || request.active());
    }

    private TattooService getService(Long id) {
        return services.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Услуга не найдена"));
    }
}
