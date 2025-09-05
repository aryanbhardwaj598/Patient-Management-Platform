package com.pm.doctorservice.service;



import com.pm.doctorservice.entity.Doctor;

import java.util.List;
import java.util.Optional;

public interface DoctorService {
    Doctor createDoctor(Doctor doctor);
    Doctor updateDoctor(Long id, Doctor doctor);
    void deleteDoctor(Long id);
    Optional<Doctor> getDoctorById(Long id);
    List<Doctor> getAllDoctors();
}
