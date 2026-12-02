package vn.edu.hcmunre.cntt.travelbooking.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Static resources & error
                .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**", "/favicon.ico", "/error").permitAll()
                .requestMatchers("/h2-console/**").permitAll()
                // Public views & guest ticket booking flow (no login required to book!)
                .requestMatchers("/", "/search", "/lookup", "/login", "/register", "/about").permitAll()
                .requestMatchers("/bookings/new-air", "/bookings/new-bus", "/bookings/book",
                                 "/bookings/*/payment", "/bookings/*/pay", "/bookings/*/e-ticket").permitAll()
                // Staff check-in & counter desk (Role: ROLE_STAFF or ROLE_ADMIN)
                .requestMatchers("/staff/**").hasAnyAuthority("ROLE_STAFF", "ROLE_ADMIN")
                // Admin management (Role: ROLE_ADMIN)
                .requestMatchers("/admin/**").hasAuthority("ROLE_ADMIN")
                // Account booking history & cancellation (requires login)
                .requestMatchers("/bookings/*/cancel", "/my-bookings").authenticated()
                // Any other
                .anyRequest().authenticated()
            )
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/h2-console/**")
            )
            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", false)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .exceptionHandling(ex -> ex
                .accessDeniedPage("/access-denied")
            )
            .sessionManagement(sm -> sm
                .sessionCreationPolicy(SessionCreationPolicy.ALWAYS)
            )
            .rememberMe(rm -> rm
                .key("TravelBooking2026SecretKey")
                .tokenValiditySeconds(86400 * 7)
            );

        return http.build();
    }
}
