package com.tattoo.studio.repository;

import com.tattoo.studio.entity.TattooService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TattooServiceRepository
        extends JpaRepository<TattooService, Long>, JpaSpecificationExecutor<TattooService> {
    boolean existsByName(String name);
}
