package com.pm.appointmentservice.service;

import com.pm.appointmentservice.client.DoctorServiceClient;
import com.pm.appointmentservice.client.PatientServiceClient;
import com.pm.appointmentservice.dto.AppointmentDto;
import com.pm.appointmentservice.entity.Appointment;
import com.pm.appointmentservice.enums.AppointmentStatus;
import com.pm.appointmentservice.enums.AppointmentType;
import com.pm.appointmentservice.event.AppointmentEventPublisher;
import com.pm.appointmentservice.exception.*;
import com.pm.appointmentservice.repository.AppointmentRepository;
import com.pm.appointmentservice.repository.DoctorAvailabilityRepository;
import com.pm.appointmentservice.repository.TimeSlotRepository;
import com.pm.appointmentservice.request.CreateAppointmentRequest;
import doctor.Doctor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import patient.Patient;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private DoctorAvailabilityRepository availabilityRepository;

    @Mock
    private TimeSlotRepository timeSlotRepository;

    @Mock
    private DoctorServiceClient doctorServiceClient;

    @Mock
    private PatientServiceClient patientServiceClient;

    @Mock
    private AppointmentEventPublisher eventPublisher;

    @InjectMocks
    private AppointmentService appointmentService;

    private CreateAppointmentRequest createRequest;
    private Patient patient;
    private Doctor doctor;
    private Appointment appointment;

    @BeforeEach
    void setUp() {
        createRequest = CreateAppointmentRequest.builder()
                .patientId(1L)
                .doctorId(1L)
                .appointmentDateTime(LocalDateTime.now().plusDays(1))
                .durationMinutes(30)
                .type(AppointmentType.CONSULTATION)
                .notes("Test appointment")
                .build();

        patient = Patient.newBuilder()
                .setId(1L)
                .setName("John Doe")
                .setEmail("john@example.com")
                .build();

        doctor = Doctor.newBuilder()
                .setId(1L)
                .setName("Dr. Smith")
                .setSpecialization("Cardiology")
                .build();

        appointment = Appointment.builder()
                .appointmentId("APT-12345")
                .patientId(1L)
                .doctorId(1L)
                .appointmentDateTime(LocalDateTime.now().plusDays(1))
                .durationMinutes(30)
                .type(AppointmentType.CONSULTATION)
                .status(AppointmentStatus.REQUESTED)
                .notes("Test appointment")
                .build();
    }

    @Test
    void bookAppointment_Success() {
        // Given
        when(patientServiceClient.getPatientInfo(1L)).thenReturn(patient);
        when(doctorServiceClient.getDoctorInfo(1L)).thenReturn(doctor);
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(appointment);

        // When
        AppointmentDto result = appointmentService.bookAppointment(createRequest);

        // Then
        assertNotNull(result);
        assertEquals("APT-12345", result.getAppointmentId());
        assertEquals(1L, result.getPatientId());
        assertEquals(1L, result.getDoctorId());
        assertEquals(AppointmentStatus.REQUESTED, result.getStatus());

        verify(patientServiceClient).getPatientInfo(1L);
        verify(doctorServiceClient).getDoctorInfo(1L);
        verify(appointmentRepository).save(any(Appointment.class));
        verify(eventPublisher).publishAppointmentBooked(any(Appointment.class));
    }

    @Test
    void bookAppointment_PatientNotFound() {
        // Given
        when(patientServiceClient.getPatientInfo(1L)).thenReturn(null);

        // When & Then
        assertThrows(PatientNotFoundException.class, () -> {
            appointmentService.bookAppointment(createRequest);
        });

        verify(patientServiceClient).getPatientInfo(1L);
        verify(doctorServiceClient, never()).getDoctorInfo(anyLong());
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    @Test
    void bookAppointment_DoctorNotFound() {
        // Given
        when(patientServiceClient.getPatientInfo(1L)).thenReturn(patient);
        when(doctorServiceClient.getDoctorInfo(1L)).thenReturn(null);

        // When & Then
        assertThrows(DoctorNotFoundException.class, () -> {
            appointmentService.bookAppointment(createRequest);
        });

        verify(patientServiceClient).getPatientInfo(1L);
        verify(doctorServiceClient).getDoctorInfo(1L);
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    @Test
    void cancelAppointment_Success() {
        // Given
        when(appointmentRepository.findById("APT-12345")).thenReturn(Optional.of(appointment));

        // When
        appointmentService.cancelAppointment("APT-12345");

        // Then
        verify(appointmentRepository).findById("APT-12345");
        verify(appointmentRepository).save(any(Appointment.class));
        verify(eventPublisher).publishAppointmentCancelled(any(Appointment.class), anyString());
    }

    @Test
    void cancelAppointment_NotFound() {
        // Given
        when(appointmentRepository.findById("APT-12345")).thenReturn(Optional.empty());

        // When & Then
        assertThrows(AppointmentNotFoundException.class, () -> {
            appointmentService.cancelAppointment("APT-12345");
        });

        verify(appointmentRepository).findById("APT-12345");
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    @Test
    void getAppointment_Success() {
        // Given
        when(appointmentRepository.findById("APT-12345")).thenReturn(Optional.of(appointment));

        // When
        AppointmentDto result = appointmentService.getAppointment("APT-12345");

        // Then
        assertNotNull(result);
        assertEquals("APT-12345", result.getAppointmentId());
        assertEquals(1L, result.getPatientId());
        assertEquals(1L, result.getDoctorId());

        verify(appointmentRepository).findById("APT-12345");
    }

    @Test
    void getAppointment_NotFound() {
        // Given
        when(appointmentRepository.findById("APT-12345")).thenReturn(Optional.empty());

        // When & Then
        assertThrows(AppointmentNotFoundException.class, () -> {
            appointmentService.getAppointment("APT-12345");
        });

        verify(appointmentRepository).findById("APT-12345");
    }
}
