package com.pm.appointmentservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class AppointmentBookingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AppointmentBookingServiceApplication.class, args);
    }

}
