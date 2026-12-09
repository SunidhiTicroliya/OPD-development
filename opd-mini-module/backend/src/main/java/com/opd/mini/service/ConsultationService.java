package com.opd.mini.service;

import com.opd.mini.dto.ConsultationRequest;
import com.opd.mini.dto.ConsultationResponse;
import com.opd.mini.entity.Appointment;
import com.opd.mini.entity.AppointmentStatus;
import com.opd.mini.entity.Consultation;
import com.opd.mini.exception.BusinessConflictException;
import com.opd.mini.exception.ResourceNotFoundException;
import com.opd.mini.repository.AppointmentRepository;
import com.opd.mini.repository.ConsultationRepository;
import com.opd.mini.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;

    public ConsultationService(
            ConsultationRepository consultationRepository,
            AppointmentRepository appointmentRepository,
            PatientRepository patientRepository) {
        this.consultationRepository = consultationRepository;
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
    }

    @Transactional
    public ConsultationResponse completeConsultation(ConsultationRequest request) {
        Appointment appointment = appointmentRepository.findById(request.appointmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with ID: " + request.appointmentId()));

        if (appointment.getStatus() == AppointmentStatus.COMPLETED
                || consultationRepository.findByAppointmentId(request.appointmentId()).isPresent()) {
            throw new BusinessConflictException("Consultation is already marked complete for this appointment.");
        }

        Consultation consultation = new Consultation();
        consultation.setAppointment(appointment);
        consultation.setBloodPressure(request.bloodPressure().trim());
        consultation.setTemperature(request.temperature().trim());
        consultation.setNotes(request.notes().trim());
        consultation.setCompletedAt(LocalDateTime.now());

        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);
        Consultation saved = consultationRepository.save(consultation);

        return ConsultationResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<ConsultationResponse> getCompletedConsultationsForPatient(Long patientId) {
        if (!patientRepository.existsById(patientId)) {
            throw new ResourceNotFoundException("Patient not found with ID: " + patientId);
        }
        return consultationRepository.findByAppointmentPatientIdOrderByCompletedAtDesc(patientId)
                .stream()
                .map(ConsultationResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ConsultationResponse getConsultationByAppointment(Long appointmentId) {
        Consultation consultation = consultationRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("No consultation found for appointment ID: " + appointmentId));
        return ConsultationResponse.from(consultation);
    }
}
