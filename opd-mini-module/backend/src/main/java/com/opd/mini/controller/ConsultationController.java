package com.opd.mini.controller;

import com.opd.mini.dto.ConsultationRequest;
import com.opd.mini.dto.ConsultationResponse;
import com.opd.mini.service.ConsultationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/consultations")
public class ConsultationController {

    private final ConsultationService consultationService;

    public ConsultationController(ConsultationService consultationService) {
        this.consultationService = consultationService;
    }

    @PostMapping
    public ResponseEntity<ConsultationResponse> completeConsultation(@Valid @RequestBody ConsultationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(consultationService.completeConsultation(request));
    }

    @GetMapping("/patient/{patientId}")
    public List<ConsultationResponse> getCompletedConsultationsForPatient(@PathVariable Long patientId) {
        return consultationService.getCompletedConsultationsForPatient(patientId);
    }

    @GetMapping("/appointment/{appointmentId}")
    public ConsultationResponse getConsultationByAppointment(@PathVariable Long appointmentId) {
        return consultationService.getConsultationByAppointment(appointmentId);
    }
}
