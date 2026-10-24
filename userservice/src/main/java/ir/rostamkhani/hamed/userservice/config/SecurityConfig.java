package ir.rostamkhani.hamed.userservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable) // For simplicity in prototype
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/login").permitAll()  // public
                        .anyRequest().permitAll() // no security here, Gateway handles authorization
                )
                .httpBasic(Customizer.withDefaults()) // Basic disabled, but required by Spring
                .formLogin(AbstractHttpConfigurer::disable);

        return http.build();
    }
}