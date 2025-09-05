package com.pm.billingservice.grpc;

import billing.BillingRequest;
import billing.BillingResponse;
import billing.BillingServiceGrpc.BillingServiceImplBase;
import com.pm.billingservice.model.BillingAccount;
import com.pm.billingservice.repository.BillingAccountRepository;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

@GrpcService
public class BillingGrpcService extends BillingServiceImplBase {

    private static final Logger log = LoggerFactory.getLogger(BillingGrpcService.class);

    @Autowired
    private BillingAccountRepository repository;

    @Override
    public void createBillingAccount(BillingRequest billingRequest,
                                     StreamObserver<BillingResponse> responseObserver) {

        log.info("createBillingAccount request received {}", billingRequest.toString());

        // Save to DB
        BillingAccount billingAccount = new BillingAccount(
                billingRequest.getPatientId(),
                billingRequest.getName(),
                billingRequest.getEmail(),
                "ACTIVE"
        );

        BillingAccount saved = repository.save(billingAccount);

        // Prepare gRPC response
        BillingResponse response = BillingResponse.newBuilder()
                .setAccountId(saved.getAccountId())
                .setStatus(saved.getStatus())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
