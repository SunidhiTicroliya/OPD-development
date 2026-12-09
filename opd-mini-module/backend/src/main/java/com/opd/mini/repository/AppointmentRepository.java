package com.opd.mini.repository;

import com.opd.mini.entity.Appointment;
import com.opd.mini.entity.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByAppointmentTimeBetweenOrderByAppointmentTimeAsc(LocalDateTime start, LocalDateTime end);

    List<Appointment> findAllByOrderByAppointmentTimeDesc();

    List<Appointment> findByStatusOrderByAppointmentTimeAsc(AppointmentStatus status);
}
