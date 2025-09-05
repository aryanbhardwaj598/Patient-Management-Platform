package com.pm.appointmentservice.controller;

import com.pm.appointmentservice.dto.AppointmentDto;
import com.pm.appointmentservice.dto.AvailableSlotDto;
import com.pm.appointmentservice.dto.DoctorAvailabilityDto;
import com.pm.appointmentservice.request.CreateAppointmentRequest;
import com.pm.appointmentservice.request.CreateAvailabilityRequest;
import com.pm.appointmentservice.request.RescheduleRequest;
import com.pm.appointmentservice.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Appointment Management", description = "APIs for managing appointments")
public class AppointmentController {
    
    private final AppointmentService appointmentService;
    
    @GetMapping("/availability")
    @Operation(summary = "Get available appointment slots", 
               description = "Retrieve available time slots for a specific doctor on a given date")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Available slots retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
        @ApiResponse(responseCode = "404", description = "Doctor not found")
    })
    public ResponseEntity<List<AvailableSlotDto>> getAvailableSlots(
            @Parameter(description = "Doctor ID", required = true)
            @RequestParam Long doctorId,
            @Parameter(description = "Date to check availability (YYYY-MM-DD)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Parameter(description = "Duration in minutes", example = "30")
            @RequestParam(defaultValue = "30") Integer duration) {
        
        log.info("Getting available slots for doctorId: {}, date: {}, duration: {}", doctorId, date, duration);
        
        List<AvailableSlotDto> availableSlots = appointmentService.getAvailableSlots(doctorId, date, duration);
        
        return ResponseEntity.ok(availableSlots);
    }
    
    @PostMapping
    @Operation(summary = "Book a new appointment", 
               description = "Create a new appointment booking")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Appointment booked successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "404", description = "Patient or doctor not found"),
        @ApiResponse(responseCode = "409", description = "Time slot not available")
    })
    public ResponseEntity<AppointmentDto> bookAppointment(
            @Parameter(description = "Appointment booking request", required = true)
            @Valid @RequestBody CreateAppointmentRequest request) {
        
        log.info("Booking appointment for patientId: {}, doctorId: {}", request.getPatientId(), request.getDoctorId());
        
        AppointmentDto appointment = appointmentService.bookAppointment(request);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(appointment);
    }
    
    @GetMapping("/patient/{patientId}")
    @Operation(summary = "Get patient appointments", 
               description = "Retrieve all appointments for a specific patient with pagination")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Patient appointments retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Patient not found")
    })
    public ResponseEntity<Page<AppointmentDto>> getPatientAppointments(
            @Parameter(description = "Patient ID", required = true)
            @PathVariable Long patientId,
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "10")
            @RequestParam(defaultValue = "10") int size) {
        
        log.info("Getting appointments for patientId: {}, page: {}, size: {}", patientId, page, size);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<AppointmentDto> appointments = appointmentService.getPatientAppointments(patientId, pageable);
        
        return ResponseEntity.ok(appointments);
    }
    
    @GetMapping("/{appointmentId}")
    @Operation(summary = "Get appointment details", 
               description = "Retrieve details of a specific appointment")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Appointment details retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Appointment not found")
    })
    public ResponseEntity<AppointmentDto> getAppointment(
            @Parameter(description = "Appointment ID", required = true)
            @PathVariable String appointmentId) {
        
        log.info("Getting appointment: {}", appointmentId);
        
        AppointmentDto appointment = appointmentService.getAppointment(appointmentId);
        
        return ResponseEntity.ok(appointment);
    }
    
    @PutMapping("/{appointmentId}/reschedule")
    @Operation(summary = "Reschedule an appointment", 
               description = "Reschedule an existing appointment to a new time slot")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Appointment rescheduled successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "404", description = "Appointment not found"),
        @ApiResponse(responseCode = "409", description = "New time slot not available"),
        @ApiResponse(responseCode = "422", description = "Invalid appointment status for rescheduling")
    })
    public ResponseEntity<AppointmentDto> rescheduleAppointment(
            @Parameter(description = "Appointment ID", required = true)
            @PathVariable String appointmentId,
            @Parameter(description = "Reschedule request", required = true)
            @Valid @RequestBody RescheduleRequest request) {
        
        log.info("Rescheduling appointment: {}", appointmentId);
        
        AppointmentDto appointment = appointmentService.rescheduleAppointment(appointmentId, request);
        
        return ResponseEntity.ok(appointment);
    }
    
    @PutMapping("/{appointmentId}/cancel")
    @Operation(summary = "Cancel an appointment", 
               description = "Cancel an existing appointment")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Appointment cancelled successfully"),
        @ApiResponse(responseCode = "404", description = "Appointment not found"),
        @ApiResponse(responseCode = "422", description = "Invalid appointment status for cancellation")
    })
    public ResponseEntity<Void> cancelAppointment(
            @Parameter(description = "Appointment ID", required = true)
            @PathVariable String appointmentId) {
        
        log.info("Cancelling appointment: {}", appointmentId);
        
        appointmentService.cancelAppointment(appointmentId);
        
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/doctor/{doctorId}")
    @Operation(summary = "Get doctor appointments", 
               description = "Retrieve all appointments for a specific doctor on a given date")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Doctor appointments retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Doctor not found")
    })
    public ResponseEntity<List<AppointmentDto>> getDoctorAppointments(
            @Parameter(description = "Doctor ID", required = true)
            @PathVariable Long doctorId,
            @Parameter(description = "Date to get appointments (YYYY-MM-DD)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        log.info("Getting appointments for doctorId: {} on date: {}", doctorId, date);
        
        List<AppointmentDto> appointments = appointmentService.getDoctorAppointments(doctorId, date);
        
        return ResponseEntity.ok(appointments);
    }
    
    @PostMapping("/availability")
    @Operation(summary = "Set doctor availability", 
               description = "Set available time slots for a doctor")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Doctor availability set successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data"),
        @ApiResponse(responseCode = "404", description = "Doctor not found")
    })
    public ResponseEntity<DoctorAvailabilityDto> setDoctorAvailability(
            @Parameter(description = "Doctor availability request", required = true)
            @Valid @RequestBody CreateAvailabilityRequest request) {
        
        log.info("Setting availability for doctorId: {}", request.getDoctorId());
        
        DoctorAvailabilityDto availability = appointmentService.setDoctorAvailability(request);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(availability);
    }
}
