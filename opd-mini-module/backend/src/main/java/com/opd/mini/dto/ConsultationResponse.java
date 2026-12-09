package com.opd.mini.dto;

import com.opd.mini.entity.AppointmentStatus;
import com.opd.mini.entity.Consultation;
import java.time.LocalDateTime;

public record ConsultationResponse(
        Long id,
        Long appointmentId,
        Long patientId,
        String patientName,
        String doctorName,
        LocalDateTime appointmentTime,
        String bloodPressure,
        String temperature,
        String notes,
        LocalDateTime completedAt,
        AppointmentStatus appointmentStatus
) {
    public static ConsultationResponse from(Consultation consultation) {
        var appointment = consultation.getAppointment();
        var patient = appointment.getPatient();
        return new ConsultationResponse(
                consultation.getId(),
                appointment.getId(),
                patient.getId(),
                patient.getName(),
                appointment.getDoctorName(),
                appointment.getAppointmentTime(),
                consultation.getBloodPressure(),
                consultation.getTemperature(),
                consultation.getNotes(),
                consultation.getCompletedAt(),
                appointment.getStatus()
        );
    }
}
