package com.company.audit.autoconfigure;

import com.company.audit.core.RequestAuditFilter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;

@AutoConfiguration
@ConditionalOnWebApplication
@EnableConfigurationProperties(AuditProperties.class)
@ConditionalOnClass(RequestAuditFilter.class)
@ConditionalOnExpression("${company.audit.enabled:true}")
public class AuditAutoConfiguration {

    private final AuditProperties properties;

    public AuditAutoConfiguration(AuditProperties properties) {
        this.properties = properties;
    }

    @Bean
    public FilterRegistrationBean<RequestAuditFilter> auditFilterRegistration() {
        FilterRegistrationBean<RequestAuditFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new RequestAuditFilter(
            properties.getServiceName(),
            properties.isIncludeHeaders()
        ));
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
        registration.addUrlPatterns("/*");
        return registration;
    }
}
