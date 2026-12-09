package com.opd.mini.service;

import com.opd.mini.dto.PatientRequest;
import com.opd.mini.dto.PatientResponse;
import com.opd.mini.entity.Patient;
import com.opd.mini.exception.ResourceNotFoundException;
import com.opd.mini.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Transactional
    public PatientResponse createPatient(PatientRequest request) {
        Patient patient = new Patient();
        patient.setName(request.name().trim());
        patient.setGender(request.gender().trim());
        patient.setAge(request.age());
        patient.setPhone(request.phone().trim());

        Patient saved = patientRepository.save(patient);
        return PatientResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<PatientResponse> listPatients(String search) {
        List<Patient> patients;
        if (search == null || search.isBlank()) {
            patients = patientRepository.findAllByOrderByIdDesc();
        } else {
            String query = search.trim();
            patients = patientRepository
                    .findByNameContainingIgnoreCaseOrPhoneContainingIgnoreCaseOrderByIdDesc(query, query);
        }
        return patients.stream().map(PatientResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public PatientResponse getPatient(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + id));
        return PatientResponse.from(patient);
    }
}
