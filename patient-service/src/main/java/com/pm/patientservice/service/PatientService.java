package com.pm.patientservice.service;

import com.pm.patientservice.dto.PatientRequestDTO;
import com.pm.patientservice.dto.PatientResponseDTO;
import com.pm.patientservice.exception.EmailAlreadyExistException;
import com.pm.patientservice.exception.PatientNotFoundException;
import com.pm.patientservice.mapper.PatientMapper;
import com.pm.patientservice.model.Patient;
import com.pm.patientservice.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class PatientService {
    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public List<PatientResponseDTO> getAllPatientList() {
        List<Patient> patientList = patientRepository.findAll();
        return patientList.stream().map(PatientMapper::toDTO).toList();
    }

    public PatientResponseDTO createPatient(PatientRequestDTO patientRequestDTO) {
        if (patientRepository.existsByEmail(patientRequestDTO.email())) {
            throw new EmailAlreadyExistException("An Patient With this email " + "Already exists" + patientRequestDTO.email());
        }
        Patient newPatient = patientRepository.save(PatientMapper.toModel(patientRequestDTO));
        return PatientMapper.toDTO(newPatient);
    }

    public PatientResponseDTO updatePatient(UUID id, PatientRequestDTO patientRequestDTO) {
        Patient updatedPatient = patientRepository.findById(id).orElseThrow(() ->
                new PatientNotFoundException("A patient not found with ID: " + id)
        );
        if (patientRepository.existsByEmail(patientRequestDTO.email())) {
            throw new EmailAlreadyExistException("An Patient With this email " + "Already exists" + patientRequestDTO.email());
        }
        updatedPatient.setAddress(patientRequestDTO.address());
        updatedPatient.setName(patientRequestDTO.name());
        updatedPatient.setEmail(patientRequestDTO.email());
        updatedPatient.setDateOfBirth(LocalDate.parse(patientRequestDTO.dateOfBirth()));
        patientRepository.save(updatedPatient);
        return PatientMapper.toDTO(updatedPatient);
    }
}
