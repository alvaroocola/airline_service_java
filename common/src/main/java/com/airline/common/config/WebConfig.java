package com.airline.common.config;

import com.airline.common.web.HttpLoggingFilter;
import com.airline.common.web.RateLimitFilter;
import com.airline.common.web.RateLimitProperties;
import java.time.Clock;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

/** @Bean se usa para crear objetos que no se pueden anotar con @Component (Clock) o que se configuran a mano. */
@Configuration
@EnableConfigurationProperties(RateLimitProperties.class)
public class WebConfig {

    /** El reloj se inyecta: en las pruebas se sustituye por uno fijo. */
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    FilterRegistrationBean<HttpLoggingFilter> loggingFilter() {
        FilterRegistrationBean<HttpLoggingFilter> bean = new FilterRegistrationBean<>(new HttpLoggingFilter());
        bean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return bean;
    }

    @Bean
    FilterRegistrationBean<RateLimitFilter> rateLimitFilter(RateLimitProperties limits, Clock clock) {
        FilterRegistrationBean<RateLimitFilter> bean = new FilterRegistrationBean<>(new RateLimitFilter(limits, clock));
        bean.setOrder(Ordered.HIGHEST_PRECEDENCE + 1);
        return bean;
    }
}
