package com.hospital.config;

import com.hospital.security.JwtAuthFilter;
import com.hospital.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration cfg) throws Exception {
        return cfg.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // static
                .requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()

                // public pages
                .requestMatchers("/", "/index", "/login", "/register").permitAll()

                // html pages (opened directly; JS enforces token)
                .requestMatchers("/admin-dashboard", "/doctor-dashboard", "/nurse-dashboard", "/patient-dashboard").permitAll()
                .requestMatchers("/medical-history").permitAll()
                .requestMatchers("/billing").permitAll()

                // auth APIs
                .requestMatchers("/auth/**").permitAll()

                // role-based prefixes
                .requestMatchers("/admin/**").hasAuthority("ROLE_ADMIN")
                .requestMatchers("/doctor/**").hasAuthority("ROLE_DOCTOR")
                .requestMatchers("/nurse/**").hasAuthority("ROLE_NURSE")
                .requestMatchers("/patient/**").hasAuthority("ROLE_PATIENT")
                .requestMatchers("/appointments").permitAll()


                // Medical History APIs
                .requestMatchers(HttpMethod.GET, "/api/medical-history/patient/**")
                    .hasAnyAuthority("ROLE_PATIENT","ROLE_DOCTOR","ROLE_NURSE","ROLE_ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/medical-history/all")
                    .hasAnyAuthority("ROLE_DOCTOR","ROLE_NURSE","ROLE_ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/medical-history")
                    .hasAnyAuthority("ROLE_DOCTOR","ROLE_NURSE","ROLE_ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/medical-history/**")
                    .hasAnyAuthority("ROLE_DOCTOR","ROLE_NURSE","ROLE_ADMIN")

                // Appointments
                .requestMatchers("/api/appointments/**")
                    .hasAnyAuthority("ROLE_ADMIN","ROLE_DOCTOR","ROLE_PATIENT","ROLE_NURSE")

                // Patients APIs
                .requestMatchers("/api/patients/**")
                    .hasAnyAuthority("ROLE_ADMIN","ROLE_DOCTOR","ROLE_NURSE")

                // Nurses APIs (Medical Records)
                .requestMatchers("/api/medical-records/**")
                    .hasAnyAuthority("ROLE_ADMIN","ROLE_DOCTOR","ROLE_NURSE")

                // Billing APIs
                .requestMatchers(HttpMethod.GET, "/api/billing/patient/**")
                    .hasAnyAuthority("ROLE_PATIENT","ROLE_ADMIN","ROLE_DOCTOR","ROLE_NURSE")
                .requestMatchers(HttpMethod.GET, "/api/billing/all")
                    .hasAnyAuthority("ROLE_ADMIN","ROLE_DOCTOR","ROLE_NURSE")
                .requestMatchers(HttpMethod.GET, "/api/billing/status/**")   // ✅ added: real status endpoint
                    .hasAnyAuthority("ROLE_ADMIN","ROLE_DOCTOR","ROLE_NURSE")
                .requestMatchers(HttpMethod.POST, "/api/billing")
                    .hasAnyAuthority("ROLE_ADMIN","ROLE_DOCTOR","ROLE_NURSE")
                .requestMatchers(HttpMethod.PUT, "/api/billing/**")
                    .hasAnyAuthority("ROLE_ADMIN","ROLE_DOCTOR","ROLE_NURSE")
                .requestMatchers(HttpMethod.DELETE, "/api/billing/**")
                    .hasAuthority("ROLE_ADMIN")

                // (legacy) old path if any code still calls it
                .requestMatchers(HttpMethod.GET, "/billing/status/**")
                    .hasAnyAuthority("ROLE_ADMIN","ROLE_DOCTOR","ROLE_NURSE")

                // must be last
                .anyRequest().authenticated()
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(List.of(
            "http://localhost:8080",
            "http://localhost:3000"
        ));
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type", "Cache-Control"));
        cors.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cors);
        return source;
    }
}
