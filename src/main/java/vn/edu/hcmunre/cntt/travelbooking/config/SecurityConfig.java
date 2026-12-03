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
                // Public views & lookup (catalog, login, register)
                .requestMatchers("/", "/search", "/catalog", "/lookup", "/login", "/register", "/about").permitAll()
                // Booking, payment, E-Ticket, history & cancellation (Workflow 1 & 3: requires one of 4 RBAC roles)
                .requestMatchers("/bookings/**", "/reservations/**", "/my-bookings", "/payments/**")
                    .hasAnyAuthority("ROLE_TRAVELER", "ROLE_AGENT", "ROLE_OPERATOR", "ROLE_ADMIN")
                // Appointment consultation (Workflow 4)
                .requestMatchers("/appointments/manage/*/status").hasAnyAuthority("ROLE_OPERATOR", "ROLE_ADMIN")
                .requestMatchers("/appointments/manage/**").hasAnyAuthority("ROLE_AGENT", "ROLE_OPERATOR", "ROLE_ADMIN")
                .requestMatchers("/appointments/**")
                    .hasAnyAuthority("ROLE_TRAVELER", "ROLE_AGENT", "ROLE_OPERATOR", "ROLE_ADMIN")
                // Operator & Admin counter desk / check-in
                .requestMatchers("/staff/**").hasAnyAuthority("ROLE_OPERATOR", "ROLE_ADMIN")
                // User & RBAC management (Admin only - must come before /admin/**)
                .requestMatchers("/admin/users/**").hasAuthority("ROLE_ADMIN")
                // Admin & Operator management dashboard & booking approval
                .requestMatchers("/admin/**").hasAnyAuthority("ROLE_OPERATOR", "ROLE_ADMIN")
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
