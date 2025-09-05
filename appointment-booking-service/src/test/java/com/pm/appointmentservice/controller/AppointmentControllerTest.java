package com.pm.appointmentservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pm.appointmentservice.dto.AppointmentDto;
import com.pm.appointmentservice.enums.AppointmentStatus;
import com.pm.appointmentservice.enums.AppointmentType;
import com.pm.appointmentservice.request.CreateAppointmentRequest;
import com.pm.appointmentservice.service.AppointmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AppointmentController.class)
class AppointmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AppointmentService appointmentService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void bookAppointment_Success() throws Exception {
        // Given
        CreateAppointmentRequest request = CreateAppointmentRequest.builder()
                .patientId(1L)
                .doctorId(1L)
                .appointmentDateTime(LocalDateTime.now().plusDays(1))
                .durationMinutes(30)
                .type(AppointmentType.CONSULTATION)
                .notes("Test appointment")
                .build();

        AppointmentDto response = AppointmentDto.builder()
                .appointmentId("APT-12345")
                .patientId(1L)
                .doctorId(1L)
                .appointmentDateTime(LocalDateTime.now().plusDays(1))
                .durationMinutes(30)
                .status(AppointmentStatus.REQUESTED)
                .type(AppointmentType.CONSULTATION)
                .notes("Test appointment")
                .build();

        when(appointmentService.bookAppointment(any(CreateAppointmentRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/v1/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.appointmentId").value("APT-12345"))
                .andExpect(jsonPath("$.patientId").value(1))
                .andExpect(jsonPath("$.doctorId").value(1))
                .andExpect(jsonPath("$.status").value("REQUESTED"))
                .andExpect(jsonPath("$.type").value("CONSULTATION"));
    }

    @Test
    void bookAppointment_InvalidRequest() throws Exception {
        // Given
        CreateAppointmentRequest request = CreateAppointmentRequest.builder()
                .patientId(null) // Invalid: null patient ID
                .doctorId(1L)
                .appointmentDateTime(LocalDateTime.now().plusDays(1))
                .durationMinutes(30)
                .type(AppointmentType.CONSULTATION)
                .build();

        // When & Then
        mockMvc.perform(post("/api/v1/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAppointment_Success() throws Exception {
        // Given
        AppointmentDto response = AppointmentDto.builder()
                .appointmentId("APT-12345")
                .patientId(1L)
                .doctorId(1L)
                .appointmentDateTime(LocalDateTime.now().plusDays(1))
                .durationMinutes(30)
                .status(AppointmentStatus.REQUESTED)
                .type(AppointmentType.CONSULTATION)
                .build();

        when(appointmentService.getAppointment("APT-12345")).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/v1/appointments/APT-12345"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.appointmentId").value("APT-12345"))
                .andExpect(jsonPath("$.patientId").value(1))
                .andExpect(jsonPath("$.doctorId").value(1))
                .andExpect(jsonPath("$.status").value("REQUESTED"));
    }

    @Test
    void getAvailableSlots_Success() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/appointments/availability")
                        .param("doctorId", "1")
                        .param("date", "2024-12-20")
                        .param("duration", "30"))
                .andExpect(status().isOk());
    }

    @Test
    void cancelAppointment_Success() throws Exception {
        // When & Then
        mockMvc.perform(put("/api/v1/appointments/APT-12345/cancel"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getPatientAppointments_Success() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/appointments/patient/1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk());
    }

    @Test
    void getDoctorAppointments_Success() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/appointments/doctor/1")
                        .param("date", "2024-12-20"))
                .andExpect(status().isOk());
    }
}
