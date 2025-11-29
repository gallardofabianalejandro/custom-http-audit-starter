package com.company.audit.autoconfigure;

import com.company.audit.core.RequestAuditFilter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;

/**
 * Auto-configuration for HTTP audit functionality.
 * Uses modern Spring Boot patterns with record-based configuration.
 */
@AutoConfiguration
@ConditionalOnWebApplication
@EnableConfigurationProperties(AuditProperties.class)
@ConditionalOnClass(RequestAuditFilter.class)
@ConditionalOnProperty(
        prefix = "company.audit",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class AuditAutoConfiguration {

    /**
     * Configures the audit filter registration bean.
     * Uses modern constructor injection and record patterns.
     */
    @Bean
    public FilterRegistrationBean<RequestAuditFilter> auditFilterRegistration(AuditProperties properties) {
        var filter = new RequestAuditFilter(
                properties.serviceName(),
                properties.includeHeaders()
        );

        var registration = new FilterRegistrationBean<RequestAuditFilter>();
        registration.setFilter(filter);
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
        registration.addUrlPatterns("/*");
        registration.setName("auditFilter");

        return registration;
    }
}
