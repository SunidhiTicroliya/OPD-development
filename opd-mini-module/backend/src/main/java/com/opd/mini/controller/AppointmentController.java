package com.opd.mini.controller;

import com.opd.mini.dto.AppointmentRequest;
import com.opd.mini.dto.AppointmentResponse;
import com.opd.mini.entity.AppointmentStatus;
import com.opd.mini.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    public ResponseEntity<AppointmentResponse> bookAppointment(@Valid @RequestBody AppointmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(appointmentService.bookAppointment(request));
    }

    @GetMapping("/today")
    public List<AppointmentResponse> getTodayAppointments() {
        return appointmentService.getTodayAppointments();
    }

    @GetMapping
    public List<AppointmentResponse> getAllAppointments(@RequestParam(required = false) AppointmentStatus status) {
        return appointmentService.getAllAppointments(status);
    }

    @GetMapping("/{id}")
    public AppointmentResponse getAppointment(@PathVariable Long id) {
        return appointmentService.getAppointment(id);
    }
}
