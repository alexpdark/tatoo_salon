package com.tattoo.studio.repository;

import com.tattoo.studio.entity.ScheduleException;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScheduleExceptionRepository extends JpaRepository<ScheduleException, Long> {
    Optional<ScheduleException> findByMasterIdAndExceptionDate(Long masterId, LocalDate exceptionDate);
}
