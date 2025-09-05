package com.pm.appointmentservice.client;

import patient.Patient;
import patient.PatientServiceGrpc;
import patient.GetPatientRequest;
import patient.GetPatientResponse;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PatientServiceClient {
    
    @GrpcClient("patient-service")
    private PatientServiceGrpc.PatientServiceBlockingStub patientServiceStub;
    
    public Patient getPatientInfo(Long patientId) {
        try {
            log.info("Fetching patient info for patientId: {}", patientId);
            
            GetPatientRequest request = GetPatientRequest.newBuilder()
                    .setPatientId(patientId)
                    .build();
                    
            GetPatientResponse response = patientServiceStub.getPatient(request);
            
            if (response.hasPatient()) {
                log.info("Successfully fetched patient info for patientId: {}", patientId);
                return response.getPatient();
            } else {
                log.warn("No patient found for patientId: {}", patientId);
                return null;
            }
            
        } catch (StatusRuntimeException e) {
            log.error("Error fetching patient info for patientId: {}, status: {}", patientId, e.getStatus());
            throw new RuntimeException("Failed to fetch patient information: " + e.getStatus().getDescription(), e);
        } catch (Exception e) {
            log.error("Unexpected error fetching patient info for patientId: {}", patientId, e);
            throw new RuntimeException("Unexpected error while fetching patient information", e);
        }
    }
    
    public boolean isPatientValid(Long patientId) {
        try {
            Patient patient = getPatientInfo(patientId);
            return patient != null;
        } catch (Exception e) {
            log.error("Error checking patient validity for patientId: {}", patientId, e);
            return false;
        }
    }
}
