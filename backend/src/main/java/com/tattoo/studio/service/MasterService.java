package com.tattoo.studio.service;

import com.tattoo.studio.dto.master.MasterRequest;
import com.tattoo.studio.dto.master.MasterResponse;
import com.tattoo.studio.entity.Master;
import com.tattoo.studio.mapper.MasterMapper;
import com.tattoo.studio.repository.MasterRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MasterService {
    private final MasterRepository masters;
    private final MasterMapper mapper;

    public MasterService(MasterRepository masters, MasterMapper mapper) {
        this.masters = masters;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Page<MasterResponse> findAll(String search, Boolean active, Pageable pageable) {
        Specification<Master> spec = Specification.where(null);
        if (search != null && !search.isBlank()) {
            String value = "%" + search.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("firstName")), value),
                    cb.like(cb.lower(root.get("lastName")), value),
                    cb.like(cb.lower(root.get("specialization")), value)));
        }
        if (active != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("active"), active));
        }
        return masters.findAll(spec, pageable).map(mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public MasterResponse findById(Long id) {
        return mapper.toResponse(getMaster(id));
    }

    @Transactional
    public MasterResponse create(MasterRequest request) {
        Master master = new Master();
        apply(master, request);
        return mapper.toResponse(masters.save(master));
    }

    @Transactional
    public MasterResponse update(Long id, MasterRequest request) {
        Master master = getMaster(id);
        apply(master, request);
        return mapper.toResponse(masters.save(master));
    }

    @Transactional
    public void delete(Long id) {
        Master master = getMaster(id);
        master.setActive(false);
        masters.save(master);
    }

    private void apply(Master master, MasterRequest request) {
        master.setFirstName(request.firstName().trim());
        master.setLastName(request.lastName().trim());
        master.setDescription(request.description());
        master.setSpecialization(request.specialization());
        master.setExperienceYears(request.experienceYears());
        master.setPhotoUrl(request.photoUrl());
        master.setPhone(request.phone());
        master.setEmail(request.email());
        master.setActive(request.active() == null || request.active());
    }

    private Master getMaster(Long id) {
        return masters.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Мастер не найден"));
    }
}
