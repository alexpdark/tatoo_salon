package com.tattoo.studio.repository;

import com.tattoo.studio.entity.Appointment;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StatisticsRepository extends JpaRepository<Appointment, Long> {

    @Query("""
            select count(u) from User u
            where u.role = com.tattoo.studio.entity.Role.USER
            """)
    long countClients();

    @Query("select count(m) from Master m")
    long countMasters();

    @Query("select count(a) from Appointment a")
    long countAppointments();

    @Query("select count(a) from Appointment a where a.status = com.tattoo.studio.entity.AppointmentStatus.COMPLETED")
    long countCompleted();

    @Query("select count(a) from Appointment a where a.status = com.tattoo.studio.entity.AppointmentStatus.CANCELLED")
    long countCancelled();

    @Query("""
            select a.status, count(a)
            from Appointment a
            group by a.status
            """)
    List<Object[]> countAppointmentsByStatus();

    @Query("""
            select a.service.name, count(a)
            from Appointment a
            group by a.service.name
            order by count(a) desc
            """)
    List<Object[]> popularServices();

    @Query("""
            select coalesce(sum(a.price), 0)
            from Appointment a
            where a.status = com.tattoo.studio.entity.AppointmentStatus.COMPLETED
              and a.startAt >= :from
              and a.startAt < :to
            """)
    java.math.BigDecimal revenue(
            @Param("from") Instant from,
            @Param("to") Instant to);

    @Query("""
            select a.master.id,
                   concat(a.master.firstName, ' ', a.master.lastName),
                   count(a)
            from Appointment a
            group by a.master.id, a.master.firstName, a.master.lastName
            order by count(a) desc
            """)
    List<Object[]> masterWorkload();
}
