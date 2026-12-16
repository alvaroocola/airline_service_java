package com.airline.flight.infrastructure.persistence;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/** Activa @CreatedDate y @LastModifiedDate. */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
