package com.payflow.audit.autoconfigure;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnClass(AuditService.class)
@EnableConfigurationProperties(AuditConfiguration.class)

public class AuditAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(AuditService.class)
    @ConditionalOnProperty(
            prefix = "payflow.audit",
            name = "enabled",
            havingValue = "true",
            matchIfMissing = true
    )
    public AuditService auditService(
            AuditConfiguration auditConfiguration) {
        return new AuditService(
                auditConfiguration.getApplicationName()
        );
    }
}