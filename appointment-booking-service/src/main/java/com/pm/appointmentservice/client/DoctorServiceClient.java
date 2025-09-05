package com.pm.appointmentservice.client;

import doctor.Doctor;
import doctor.DoctorServiceGrpc;
import doctor.GetDoctorRequest;
import doctor.GetDoctorResponse;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DoctorServiceClient {
    
    @GrpcClient("doctor-service")
    private DoctorServiceGrpc.DoctorServiceBlockingStub doctorServiceStub;
    
    public Doctor getDoctorInfo(Long doctorId) {
        try {
            log.info("Fetching doctor info for doctorId: {}", doctorId);
            
            GetDoctorRequest request = GetDoctorRequest.newBuilder()
                    .setDoctorId(doctorId)
                    .build();
                    
            GetDoctorResponse response = doctorServiceStub.getDoctor(request);
            
            if (response.hasDoctor()) {
                log.info("Successfully fetched doctor info for doctorId: {}", doctorId);
                return response.getDoctor();
            } else {
                log.warn("No doctor found for doctorId: {}", doctorId);
                return null;
            }
            
        } catch (StatusRuntimeException e) {
            log.error("Error fetching doctor info for doctorId: {}, status: {}", doctorId, e.getStatus());
            throw new RuntimeException("Failed to fetch doctor information: " + e.getStatus().getDescription(), e);
        } catch (Exception e) {
            log.error("Unexpected error fetching doctor info for doctorId: {}", doctorId, e);
            throw new RuntimeException("Unexpected error while fetching doctor information", e);
        }
    }
    
    public boolean isDoctorAvailable(Long doctorId) {
        try {
            Doctor doctor = getDoctorInfo(doctorId);
            return doctor != null;
        } catch (Exception e) {
            log.error("Error checking doctor availability for doctorId: {}", doctorId, e);
            return false;
        }
    }
}
