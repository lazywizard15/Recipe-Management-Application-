package com.portfolio.recipes;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean PasswordEncoder encoder() { return new BCryptPasswordEncoder(); }

    @Bean UserDetailsService users(PasswordEncoder encoder,
          @Value("${app.viewer-password}") String viewerPassword,
          @Value("${app.editor-password}") String editorPassword) {
        return new InMemoryUserDetailsManager(
            User.withUsername("viewer").password(encoder.encode(viewerPassword)).roles("VIEWER").build(),
            User.withUsername("editor").password(encoder.encode(editorPassword)).roles("EDITOR").build());
    }

    @Bean SecurityFilterChain filter(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/actuator/health", "/error").permitAll()
                .anyRequest().authenticated())
            .formLogin(login -> login.defaultSuccessUrl("/recipes", true))
            .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
            .build();
    }
}
