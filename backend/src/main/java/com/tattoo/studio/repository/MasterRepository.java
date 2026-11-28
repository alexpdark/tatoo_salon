package com.tattoo.studio.repository;

import com.tattoo.studio.entity.Master;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MasterRepository extends JpaRepository<Master, Long>, JpaSpecificationExecutor<Master> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Master m where m.id = :id")
    Optional<Master> findByIdForUpdate(@Param("id") Long id);
    Optional<Master> findByUserId(Long userId);
}
