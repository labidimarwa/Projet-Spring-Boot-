package com.smartcity.incident_management.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()
                .requestMatchers("/", "/login", "/inscription", "/public/**", "/h2-console/**").permitAll()
                .requestMatchers("/forgot-password", "/verify-code", "/reset-password", "/resend-code").permitAll()
                .requestMatchers("/admin-municipal/**").hasRole("ADMIN_MUNICIPAL")
                .requestMatchers("/agent/**").hasRole("AGENT_MUNICIPAL")
                .requestMatchers("/citoyen/**").hasRole("CITOYEN")
                .requestMatchers("/superAdmin/**").hasRole("SUPER_ADMIN")
                .anyRequest().authenticated()
            )

            // 🔥 Désactiver CSRF pour H2
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))

            // 🔥 Autoriser les frames
            .headers(headers -> headers.frameOptions(frame -> frame.disable()))

            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .permitAll()
            )
            .exceptionHandling(exception -> exception
                .accessDeniedPage("/access-denied")
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
