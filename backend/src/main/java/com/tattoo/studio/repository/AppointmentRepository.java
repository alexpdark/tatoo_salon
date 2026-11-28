package com.tattoo.studio.repository;

import com.tattoo.studio.entity.Appointment;
import com.tattoo.studio.entity.AppointmentStatus;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AppointmentRepository
        extends JpaRepository<Appointment, Long>, JpaSpecificationExecutor<Appointment> {
    boolean existsByUserId(Long userId);

    @Query("""
            select a from Appointment a
            where a.master.id = :masterId
              and a.status in :activeStatuses
              and a.startAt < :endAt
              and a.endAt > :startAt
            """)
    List<Appointment> findOverlapping(
            @Param("masterId") Long masterId,
            @Param("startAt") Instant startAt,
            @Param("endAt") Instant endAt,
            @Param("activeStatuses") Collection<AppointmentStatus> activeStatuses);

    @Query("""
            select a from Appointment a
            where a.master.id = :masterId
              and a.id <> :appointmentId
              and a.status in :activeStatuses
              and a.startAt < :endAt
              and a.endAt > :startAt
            """)
    List<Appointment> findOverlappingExcluding(
            @Param("masterId") Long masterId,
            @Param("appointmentId") Long appointmentId,
            @Param("startAt") Instant startAt,
            @Param("endAt") Instant endAt,
            @Param("activeStatuses") Collection<AppointmentStatus> activeStatuses);

    List<Appointment> findByUserIdOrderByStartAtDesc(Long userId);
    Page<Appointment> findByUserId(Long userId, Pageable pageable);
    Page<Appointment> findByMasterId(Long masterId, Pageable pageable);
    java.util.Optional<Appointment> findByIdAndUserId(Long id, Long userId);
}
