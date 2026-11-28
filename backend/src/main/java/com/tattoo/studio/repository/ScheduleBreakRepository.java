package com.tattoo.studio.repository;

import com.tattoo.studio.entity.ScheduleBreak;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScheduleBreakRepository extends JpaRepository<ScheduleBreak, Long> {
    List<ScheduleBreak> findByScheduleId(Long scheduleId);
}
