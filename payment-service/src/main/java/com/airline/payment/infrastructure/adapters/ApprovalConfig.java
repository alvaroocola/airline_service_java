package com.airline.payment.infrastructure.adapters;

import com.airline.payment.domain.ports.ApprovalPolicy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Hay dos beans ApprovalPolicy. Sin @Primary el arranque fallaría (NoUniqueBeanDefinitionException);
 * aquí @Qualifier elige cada uno por nombre y el @Primary es el que reciben los casos de uso.
 */
@Configuration
public class ApprovalConfig {

    @Bean
    @Primary
    ApprovalPolicy activeApproval(@Qualifier("simulatedApproval") ApprovalPolicy simulated,
                                  @Qualifier("rejectAllApproval") ApprovalPolicy rejectAll,
                                  @Value("${airline.payment-mode:simulated}") String mode) {
        return "reject-all".equals(mode) ? rejectAll : simulated;
    }
}
