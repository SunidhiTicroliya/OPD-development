package com.opd.mini.service;

import com.opd.mini.dto.AppointmentRequest;
import com.opd.mini.dto.AppointmentResponse;
import com.opd.mini.entity.Appointment;
import com.opd.mini.entity.AppointmentStatus;
import com.opd.mini.entity.Patient;
import com.opd.mini.exception.ResourceNotFoundException;
import com.opd.mini.repository.AppointmentRepository;
import com.opd.mini.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;

    public AppointmentService(AppointmentRepository appointmentRepository, PatientRepository patientRepository) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
    }

    @Transactional
    public AppointmentResponse bookAppointment(AppointmentRequest request) {
        Patient patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + request.patientId()));

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctorName(request.doctorName().trim());
        appointment.setAppointmentTime(request.appointmentTime());
        appointment.setStatus(AppointmentStatus.SCHEDULED);

        Appointment saved = appointmentRepository.save(appointment);
        return AppointmentResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getTodayAppointments() {
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.atTime(LocalTime.MAX);
        return appointmentRepository.findByAppointmentTimeBetweenOrderByAppointmentTimeAsc(start, end)
                .stream()
                .map(AppointmentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAllAppointments(AppointmentStatus status) {
        List<Appointment> appointments = (status != null)
                ? appointmentRepository.findByStatusOrderByAppointmentTimeAsc(status)
                : appointmentRepository.findAllByOrderByAppointmentTimeDesc();
        return appointments.stream().map(AppointmentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public AppointmentResponse getAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with ID: " + id));
        return AppointmentResponse.from(appointment);
    }
}
