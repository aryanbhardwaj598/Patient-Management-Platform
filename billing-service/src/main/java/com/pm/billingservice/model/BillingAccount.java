package com.pm.billingservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class BillingAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String accountId;

    private String patientId;
    private String name;
    private String email;
    private String status; // ACTIVE, PENDING, etc.

    // Constructors
    public BillingAccount() {
    }

    public BillingAccount(String patientId, String name, String email, String status) {
        this.patientId = patientId;
        this.name = name;
        this.email = email;
        this.status = status;
    }

    // Getters & Setters

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
