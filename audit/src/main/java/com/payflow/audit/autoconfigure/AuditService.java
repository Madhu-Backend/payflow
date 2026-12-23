package com.payflow.audit.autoconfigure;

public class AuditService {

    private final String applicationName;

    public AuditService(String applicationName) {
        this.applicationName = applicationName;
    }

    public void log(String message) {
        System.out.println(
                "[" + applicationName + "] " + message
        );
    }
}