package com.pm.appointmentservice.grpc;

import appointment.*;
import com.pm.appointmentservice.dto.AppointmentDto;
import com.pm.appointmentservice.dto.AvailableSlotDto;
import com.pm.appointmentservice.request.CreateAppointmentRequest;
import com.pm.appointmentservice.request.CreateAvailabilityRequest;
import com.pm.appointmentservice.request.RescheduleRequest;
import com.pm.appointmentservice.service.AppointmentService;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class AppointmentGrpcService extends AppointmentServiceGrpc.AppointmentServiceImplBase {
    
    private final AppointmentService appointmentService;
    
    @Override
    public void bookAppointment(BookAppointmentRequest request, StreamObserver<BookAppointmentResponse> responseObserver) {
        try {
            log.info("gRPC: Booking appointment for patientId: {}, doctorId: {}", request.getPatientId(), request.getDoctorId());
            
            CreateAppointmentRequest createRequest = CreateAppointmentRequest.builder()
                    .patientId(request.getPatientId())
                    .doctorId(request.getDoctorId())
                    .appointmentDateTime(LocalDateTime.parse(request.getAppointmentDateTime()))
                    .durationMinutes(request.getDurationMinutes())
                    .type(com.pm.appointmentservice.enums.AppointmentType.valueOf(request.getAppointmentType()))
                    .notes(request.getNotes())
                    .build();
            
            AppointmentDto appointment = appointmentService.bookAppointment(createRequest);
            
            BookAppointmentResponse response = BookAppointmentResponse.newBuilder()
                    .setAppointmentId(appointment.getAppointmentId())
                    .setStatus("SUCCESS")
                    .setMessage("Appointment booked successfully")
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            log.error("gRPC: Error booking appointment", e);
            
            BookAppointmentResponse response = BookAppointmentResponse.newBuilder()
                    .setAppointmentId("")
                    .setStatus("ERROR")
                    .setMessage(e.getMessage())
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        }
    }
    
    @Override
    public void getAvailableSlots(AvailabilityRequest request, StreamObserver<AvailabilityResponse> responseObserver) {
        try {
            log.info("gRPC: Getting available slots for doctorId: {}, date: {}", request.getDoctorId(), request.getDate());
            
            LocalDate date = LocalDate.parse(request.getDate());
            java.util.List<AvailableSlotDto> slots = appointmentService.getAvailableSlots(
                    request.getDoctorId(), date, request.getDuration());
            
            AvailabilityResponse.Builder responseBuilder = AvailabilityResponse.newBuilder();
            
            for (AvailableSlotDto slot : slots) {
                AvailableSlot grpcSlot = AvailableSlot.newBuilder()
                        .setDoctorId(slot.getDoctorId())
                        .setStartTime(slot.getStartTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                        .setEndTime(slot.getEndTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                        .setAvailable(slot.getAvailable())
                        .build();
                
                responseBuilder.addAvailableSlots(grpcSlot);
            }
            
            responseObserver.onNext(responseBuilder.build());
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            log.error("gRPC: Error getting available slots", e);
            responseObserver.onError(e);
        }
    }
    
    @Override
    public void cancelAppointment(CancelRequest request, StreamObserver<CancelResponse> responseObserver) {
        try {
            log.info("gRPC: Cancelling appointment: {}", request.getAppointmentId());
            
            appointmentService.cancelAppointment(request.getAppointmentId());
            
            CancelResponse response = CancelResponse.newBuilder()
                    .setStatus("SUCCESS")
                    .setMessage("Appointment cancelled successfully")
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            log.error("gRPC: Error cancelling appointment", e);
            
            CancelResponse response = CancelResponse.newBuilder()
                    .setStatus("ERROR")
                    .setMessage(e.getMessage())
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        }
    }
    
    @Override
    public void rescheduleAppointment(RescheduleRequest request, StreamObserver<RescheduleResponse> responseObserver) {
        try {
            log.info("gRPC: Rescheduling appointment: {}", request.getAppointmentId());
            
            RescheduleRequest rescheduleRequest = RescheduleRequest.builder()
                    .newAppointmentDateTime(LocalDateTime.parse(request.getNewAppointmentDateTime()))
                    .durationMinutes(request.getDurationMinutes())
                    .build();
            
            AppointmentDto appointment = appointmentService.rescheduleAppointment(request.getAppointmentId(), rescheduleRequest);
            
            RescheduleResponse response = RescheduleResponse.newBuilder()
                    .setAppointmentId(appointment.getAppointmentId())
                    .setStatus("SUCCESS")
                    .setMessage("Appointment rescheduled successfully")
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            log.error("gRPC: Error rescheduling appointment", e);
            
            RescheduleResponse response = RescheduleResponse.newBuilder()
                    .setAppointmentId("")
                    .setStatus("ERROR")
                    .setMessage(e.getMessage())
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        }
    }
    
    @Override
    public void getAppointment(GetAppointmentRequest request, StreamObserver<GetAppointmentResponse> responseObserver) {
        try {
            log.info("gRPC: Getting appointment: {}", request.getAppointmentId());
            
            AppointmentDto appointment = appointmentService.getAppointment(request.getAppointmentId());
            
            Appointment grpcAppointment = Appointment.newBuilder()
                    .setAppointmentId(appointment.getAppointmentId())
                    .setPatientId(appointment.getPatientId())
                    .setDoctorId(appointment.getDoctorId())
                    .setAppointmentDateTime(appointment.getAppointmentDateTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                    .setDurationMinutes(appointment.getDurationMinutes())
                    .setStatus(appointment.getStatus().name())
                    .setType(appointment.getType().name())
                    .setNotes(appointment.getNotes() != null ? appointment.getNotes() : "")
                    .setCreatedAt(appointment.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                    .setUpdatedAt(appointment.getUpdatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                    .build();
            
            GetAppointmentResponse response = GetAppointmentResponse.newBuilder()
                    .setAppointment(grpcAppointment)
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            log.error("gRPC: Error getting appointment", e);
            responseObserver.onError(e);
        }
    }
    
    @Override
    public void getPatientAppointments(GetPatientAppointmentsRequest request, StreamObserver<GetPatientAppointmentsResponse> responseObserver) {
        try {
            log.info("gRPC: Getting appointments for patientId: {}", request.getPatientId());
            
            Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
            org.springframework.data.domain.Page<AppointmentDto> appointments = 
                    appointmentService.getPatientAppointments(request.getPatientId(), pageable);
            
            GetPatientAppointmentsResponse.Builder responseBuilder = GetPatientAppointmentsResponse.newBuilder();
            
            for (AppointmentDto appointment : appointments.getContent()) {
                Appointment grpcAppointment = Appointment.newBuilder()
                        .setAppointmentId(appointment.getAppointmentId())
                        .setPatientId(appointment.getPatientId())
                        .setDoctorId(appointment.getDoctorId())
                        .setAppointmentDateTime(appointment.getAppointmentDateTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                        .setDurationMinutes(appointment.getDurationMinutes())
                        .setStatus(appointment.getStatus().name())
                        .setType(appointment.getType().name())
                        .setNotes(appointment.getNotes() != null ? appointment.getNotes() : "")
                        .setCreatedAt(appointment.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                        .setUpdatedAt(appointment.getUpdatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                        .build();
                
                responseBuilder.addAppointments(grpcAppointment);
            }
            
            responseBuilder.setTotalPages(appointments.getTotalPages());
            responseBuilder.setTotalElements(appointments.getTotalElements());
            
            responseObserver.onNext(responseBuilder.build());
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            log.error("gRPC: Error getting patient appointments", e);
            responseObserver.onError(e);
        }
    }
    
    @Override
    public void getDoctorAppointments(GetDoctorAppointmentsRequest request, StreamObserver<GetDoctorAppointmentsResponse> responseObserver) {
        try {
            log.info("gRPC: Getting appointments for doctorId: {} on date: {}", request.getDoctorId(), request.getDate());
            
            LocalDate date = LocalDate.parse(request.getDate());
            java.util.List<AppointmentDto> appointments = appointmentService.getDoctorAppointments(request.getDoctorId(), date);
            
            GetDoctorAppointmentsResponse.Builder responseBuilder = GetDoctorAppointmentsResponse.newBuilder();
            
            for (AppointmentDto appointment : appointments) {
                Appointment grpcAppointment = Appointment.newBuilder()
                        .setAppointmentId(appointment.getAppointmentId())
                        .setPatientId(appointment.getPatientId())
                        .setDoctorId(appointment.getDoctorId())
                        .setAppointmentDateTime(appointment.getAppointmentDateTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                        .setDurationMinutes(appointment.getDurationMinutes())
                        .setStatus(appointment.getStatus().name())
                        .setType(appointment.getType().name())
                        .setNotes(appointment.getNotes() != null ? appointment.getNotes() : "")
                        .setCreatedAt(appointment.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                        .setUpdatedAt(appointment.getUpdatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                        .build();
                
                responseBuilder.addAppointments(grpcAppointment);
            }
            
            responseObserver.onNext(responseBuilder.build());
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            log.error("gRPC: Error getting doctor appointments", e);
            responseObserver.onError(e);
        }
    }
}
