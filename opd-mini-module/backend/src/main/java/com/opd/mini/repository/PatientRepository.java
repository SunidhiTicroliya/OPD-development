package com.opd.mini.repository;

import com.opd.mini.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    List<Patient> findAllByOrderByIdDesc();

    List<Patient> findByNameContainingIgnoreCaseOrPhoneContainingIgnoreCaseOrderByIdDesc(String name, String phone);
}
