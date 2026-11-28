package com.tattoo.studio.repository;

import com.tattoo.studio.entity.Schedule;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    List<Schedule> findByMasterIdAndActiveTrueOrderByDayOfWeekAsc(Long masterId);
    Optional<Schedule> findByMasterIdAndDayOfWeekAndActiveTrue(Long masterId, Short dayOfWeek);
}
