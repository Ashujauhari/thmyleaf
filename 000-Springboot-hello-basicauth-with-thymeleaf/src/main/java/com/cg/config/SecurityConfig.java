package com.cg.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    // Password encoder bean
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // In-memory user details service
    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {
        UserDetails admin = User.withUsername("admin")
                                .password(encoder.encode("admin"))
                                .roles("ADMIN")  // Assign ADMIN role
                                .build();

        UserDetails user = User.withUsername("user")
                               .password(encoder.encode("user"))
                               .roles("USER")   // Assign USER role
                               .build();

        return new InMemoryUserDetailsManager(admin, user);
    }

    // Security filter chain configuration
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Disable CSRF for simplicity
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/public/**").permitAll()      // Public endpoints
                .requestMatchers("/secure/admin").hasRole("ADMIN") // Admin-only endpoint
                .requestMatchers("/secure/**").authenticated()     // Other secure endpoints
                .anyRequest().authenticated()                      // Fallback
            )
            .httpBasic(); // Enable HTTP Basic authentication

        return http.build();
    }
}
