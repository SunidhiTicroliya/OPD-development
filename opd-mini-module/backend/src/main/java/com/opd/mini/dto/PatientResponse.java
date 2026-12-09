package com.opd.mini.dto;

import com.opd.mini.entity.Patient;
import java.time.LocalDateTime;

public record PatientResponse(
        Long id,
        String name,
        String gender,
        Integer age,
        String phone,
        LocalDateTime createdAt
) {
    public static PatientResponse from(Patient patient) {
        return new PatientResponse(
                patient.getId(),
                patient.getName(),
                patient.getGender(),
                patient.getAge(),
                patient.getPhone(),
                patient.getCreatedAt()
        );
    }
}
