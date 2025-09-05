package com.pm.appointmentservice.service;

import com.pm.appointmentservice.client.DoctorServiceClient;
import com.pm.appointmentservice.client.PatientServiceClient;
import com.pm.appointmentservice.dto.AppointmentDto;
import com.pm.appointmentservice.dto.AvailableSlotDto;
import com.pm.appointmentservice.dto.DoctorAvailabilityDto;
import com.pm.appointmentservice.entity.Appointment;
import com.pm.appointmentservice.entity.DoctorAvailability;
import com.pm.appointmentservice.entity.TimeSlot;
import com.pm.appointmentservice.enums.AppointmentStatus;
import com.pm.appointmentservice.enums.AppointmentType;
import com.pm.appointmentservice.event.AppointmentEventPublisher;
import com.pm.appointmentservice.exception.*;
import com.pm.appointmentservice.repository.AppointmentRepository;
import com.pm.appointmentservice.repository.DoctorAvailabilityRepository;
import com.pm.appointmentservice.repository.TimeSlotRepository;
import com.pm.appointmentservice.request.CreateAppointmentRequest;
import com.pm.appointmentservice.request.CreateAvailabilityRequest;
import com.pm.appointmentservice.request.RescheduleRequest;
import doctor.Doctor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import patient.Patient;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AppointmentService {
    
    private final AppointmentRepository appointmentRepository;
    private final DoctorAvailabilityRepository availabilityRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final DoctorServiceClient doctorServiceClient;
    private final PatientServiceClient patientServiceClient;
    private final AppointmentEventPublisher eventPublisher;
    
    public AppointmentDto bookAppointment(CreateAppointmentRequest request) {
        log.info("Booking appointment for patientId: {}, doctorId: {}", request.getPatientId(), request.getDoctorId());
        
        // 1. Validate patient exists
        Patient patient = patientServiceClient.getPatientInfo(request.getPatientId());
        if (patient == null) {
            throw new PatientNotFoundException("Patient not found: " + request.getPatientId());
        }
        
        // 2. Validate doctor exists and is available
        Doctor doctor = doctorServiceClient.getDoctorInfo(request.getDoctorId());
        if (doctor == null) {
            throw new DoctorNotFoundException("Doctor not found: " + request.getDoctorId());
        }
        
        // 3. Check slot availability
        if (!isSlotAvailable(request.getDoctorId(), request.getAppointmentDateTime(), request.getDurationMinutes())) {
            throw new SlotNotAvailableException("Requested time slot is not available");
        }
        
        // 4. Create appointment
        Appointment appointment = Appointment.builder()
                .appointmentId(generateAppointmentId())
                .patientId(request.getPatientId())
                .doctorId(request.getDoctorId())
                .appointmentDateTime(request.getAppointmentDateTime())
                .durationMinutes(request.getDurationMinutes())
                .type(request.getType())
                .status(AppointmentStatus.REQUESTED)
                .notes(request.getNotes())
                .build();
                
        appointment = appointmentRepository.save(appointment);
        
        // 5. Block time slot
        blockTimeSlot(request.getDoctorId(), request.getAppointmentDateTime(), 
                     request.getDurationMinutes(), appointment.getAppointmentId());
        
        // 6. Publish appointment event
        eventPublisher.publishAppointmentBooked(appointment);
        
        log.info("Successfully booked appointment: {}", appointment.getAppointmentId());
        return mapToDto(appointment, patient.getName(), doctor.getName(), doctor.getSpecialization());
    }
    
    public List<AvailableSlotDto> getAvailableSlots(Long doctorId, LocalDate date, Integer duration) {
        log.info("Getting available slots for doctorId: {}, date: {}, duration: {}", doctorId, date, duration);
        
        List<DoctorAvailability> availability = availabilityRepository
                .findByDoctorIdAndAvailableDate(doctorId, date);
                
        List<AvailableSlotDto> availableSlots = new ArrayList<>();
        
        for (DoctorAvailability avail : availability) {
            LocalDateTime slotStart = avail.getAvailableDate().atTime(avail.getStartTime());
            LocalDateTime slotEnd = avail.getAvailableDate().atTime(avail.getEndTime());
            
            while (slotStart.plusMinutes(duration).isBefore(slotEnd) || 
                   slotStart.plusMinutes(duration).equals(slotEnd)) {
                
                if (isSlotAvailable(doctorId, slotStart, duration)) {
                    availableSlots.add(AvailableSlotDto.builder()
                            .doctorId(doctorId)
                            .startTime(slotStart)
                            .endTime(slotStart.plusMinutes(duration))
                            .available(true)
                            .durationMinutes(duration)
                            .build());
                }
                
                slotStart = slotStart.plusMinutes(avail.getSlotDurationMinutes());
            }
        }
        
        log.info("Found {} available slots for doctorId: {}", availableSlots.size(), doctorId);
        return availableSlots;
    }
    
    public Page<AppointmentDto> getPatientAppointments(Long patientId, Pageable pageable) {
        log.info("Getting appointments for patientId: {}", patientId);
        
        Page<Appointment> appointments = appointmentRepository.findByPatientId(patientId, pageable);
        
        return appointments.map(appointment -> {
            try {
                Patient patient = patientServiceClient.getPatientInfo(appointment.getPatientId());
                Doctor doctor = doctorServiceClient.getDoctorInfo(appointment.getDoctorId());
                return mapToDto(appointment, 
                              patient != null ? patient.getName() : "Unknown", 
                              doctor != null ? doctor.getName() : "Unknown",
                              doctor != null ? doctor.getSpecialization() : "Unknown");
            } catch (Exception e) {
                log.warn("Failed to fetch patient/doctor info for appointment: {}", appointment.getAppointmentId(), e);
                return mapToDto(appointment, "Unknown", "Unknown", "Unknown");
            }
        });
    }
    
    public List<AppointmentDto> getDoctorAppointments(Long doctorId, LocalDate date) {
        log.info("Getting appointments for doctorId: {} on date: {}", doctorId, date);
        
        List<Appointment> appointments = appointmentRepository.findByDoctorIdAndDate(doctorId, date);
        
        return appointments.stream().map(appointment -> {
            try {
                Patient patient = patientServiceClient.getPatientInfo(appointment.getPatientId());
                Doctor doctor = doctorServiceClient.getDoctorInfo(appointment.getDoctorId());
                return mapToDto(appointment, 
                              patient != null ? patient.getName() : "Unknown", 
                              doctor != null ? doctor.getName() : "Unknown",
                              doctor != null ? doctor.getSpecialization() : "Unknown");
            } catch (Exception e) {
                log.warn("Failed to fetch patient/doctor info for appointment: {}", appointment.getAppointmentId(), e);
                return mapToDto(appointment, "Unknown", "Unknown", "Unknown");
            }
        }).toList();
    }
    
    public AppointmentDto rescheduleAppointment(String appointmentId, RescheduleRequest request) {
        log.info("Rescheduling appointment: {}", appointmentId);
        
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException("Appointment not found: " + appointmentId));
        
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new InvalidAppointmentStatusException("Cannot reschedule a cancelled appointment");
        }
        
        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new InvalidAppointmentStatusException("Cannot reschedule a completed appointment");
        }
        
        // Check if new slot is available
        if (!isSlotAvailable(appointment.getDoctorId(), request.getNewAppointmentDateTime(), request.getDurationMinutes())) {
            throw new SlotNotAvailableException("New time slot is not available");
        }
        
        // Store original time for event
        LocalDateTime originalDateTime = appointment.getAppointmentDateTime();
        
        // Free up old time slot
        freeTimeSlot(appointment.getDoctorId(), originalDateTime, appointment.getDurationMinutes());
        
        // Update appointment
        appointment.setAppointmentDateTime(request.getNewAppointmentDateTime());
        appointment.setDurationMinutes(request.getDurationMinutes());
        if (request.getNotes() != null) {
            appointment.setNotes(request.getNotes());
        }
        
        appointment = appointmentRepository.save(appointment);
        
        // Block new time slot
        blockTimeSlot(appointment.getDoctorId(), request.getNewAppointmentDateTime(), 
                     request.getDurationMinutes(), appointment.getAppointmentId());
        
        // Publish reschedule event
        eventPublisher.publishAppointmentRescheduled(appointment, originalDateTime, "Patient requested reschedule");
        
        log.info("Successfully rescheduled appointment: {}", appointmentId);
        return mapToDto(appointment);
    }
    
    public void cancelAppointment(String appointmentId) {
        log.info("Cancelling appointment: {}", appointmentId);
        
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException("Appointment not found: " + appointmentId));
        
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new InvalidAppointmentStatusException("Appointment is already cancelled");
        }
        
        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new InvalidAppointmentStatusException("Cannot cancel a completed appointment");
        }
        
        // Free up time slot
        freeTimeSlot(appointment.getDoctorId(), appointment.getAppointmentDateTime(), appointment.getDurationMinutes());
        
        // Update appointment status
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);
        
        // Publish cancellation event
        eventPublisher.publishAppointmentCancelled(appointment, "Patient requested cancellation");
        
        log.info("Successfully cancelled appointment: {}", appointmentId);
    }
    
    public DoctorAvailabilityDto setDoctorAvailability(CreateAvailabilityRequest request) {
        log.info("Setting availability for doctorId: {}", request.getDoctorId());
        
        DoctorAvailability availability = DoctorAvailability.builder()
                .doctorId(request.getDoctorId())
                .availableDate(request.getAvailableDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .slotDurationMinutes(request.getSlotDurationMinutes())
                .isAvailable(request.getIsAvailable())
                .maxAppointments(request.getMaxAppointments())
                .build();
                
        availability = availabilityRepository.save(availability);
        
        log.info("Successfully set availability for doctorId: {}", request.getDoctorId());
        return mapToDto(availability);
    }
    
    public AppointmentDto getAppointment(String appointmentId) {
        log.info("Getting appointment: {}", appointmentId);
        
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException("Appointment not found: " + appointmentId));
        
        return mapToDto(appointment);
    }
    
    private boolean isSlotAvailable(Long doctorId, LocalDateTime startTime, Integer duration) {
        LocalDateTime endTime = startTime.plusMinutes(duration);
        
        List<TimeSlot> conflictingSlots = timeSlotRepository
                .findConflictingSlots(doctorId, startTime, endTime);
                
        return conflictingSlots.isEmpty();
    }
    
    private void blockTimeSlot(Long doctorId, LocalDateTime startTime, Integer duration, String appointmentId) {
        LocalDateTime endTime = startTime.plusMinutes(duration);
        
        TimeSlot timeSlot = TimeSlot.builder()
                .doctorId(doctorId)
                .startTime(startTime)
                .endTime(endTime)
                .isBooked(true)
                .appointmentId(appointmentId)
                .build();
                
        timeSlotRepository.save(timeSlot);
    }
    
    private void freeTimeSlot(Long doctorId, LocalDateTime startTime, Integer duration) {
        LocalDateTime endTime = startTime.plusMinutes(duration);
        
        List<TimeSlot> slots = timeSlotRepository.findByDoctorIdAndTimeRange(doctorId, startTime, endTime);
        for (TimeSlot slot : slots) {
            slot.setIsBooked(false);
            slot.setAppointmentId(null);
            timeSlotRepository.save(slot);
        }
    }
    
    private String generateAppointmentId() {
        return "APT-" + String.format("%05d", new Random().nextInt(100000));
    }
    
    private AppointmentDto mapToDto(Appointment appointment) {
        return AppointmentDto.builder()
                .appointmentId(appointment.getAppointmentId())
                .patientId(appointment.getPatientId())
                .doctorId(appointment.getDoctorId())
                .appointmentDateTime(appointment.getAppointmentDateTime())
                .durationMinutes(appointment.getDurationMinutes())
                .status(appointment.getStatus())
                .type(appointment.getType())
                .notes(appointment.getNotes())
                .createdAt(appointment.getCreatedAt())
                .updatedAt(appointment.getUpdatedAt())
                .build();
    }
    
    private AppointmentDto mapToDto(Appointment appointment, String patientName, String doctorName, String doctorSpecialization) {
        AppointmentDto dto = mapToDto(appointment);
        dto.setPatientName(patientName);
        dto.setDoctorName(doctorName);
        dto.setDoctorSpecialization(doctorSpecialization);
        return dto;
    }
    
    private DoctorAvailabilityDto mapToDto(DoctorAvailability availability) {
        return DoctorAvailabilityDto.builder()
                .availabilityId(availability.getAvailabilityId())
                .doctorId(availability.getDoctorId())
                .availableDate(availability.getAvailableDate())
                .startTime(availability.getStartTime())
                .endTime(availability.getEndTime())
                .slotDurationMinutes(availability.getSlotDurationMinutes())
                .isAvailable(availability.getIsAvailable())
                .maxAppointments(availability.getMaxAppointments())
                .build();
    }
}
