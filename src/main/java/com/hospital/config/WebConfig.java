package com.hospital.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // Map HTML pages in /templates
        registry.addViewController("/billing").setViewName("billing");
        registry.addViewController("/appointments").setViewName("appointments");
        registry.addViewController("/medical-history").setViewName("medical-history");

        // dashboards too (if they’re in templates/, not static/)
        registry.addViewController("/admin-dashboard").setViewName("admin-dashboard");
        registry.addViewController("/doctor-dashboard").setViewName("doctor-dashboard");
        registry.addViewController("/nurse-dashboard").setViewName("nurse-dashboard");
        registry.addViewController("/patient-dashboard").setViewName("patient-dashboard");
    }
}
