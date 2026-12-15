package com.babel.employee.config;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import static com.babel.employee.constants.ApiConstants.EMPLOYEES_PATH;
import static com.babel.employee.constants.SecurityConstants.H2_CONSOLE_PATH;
import static com.babel.employee.constants.SecurityConstants.HEALTH_PATH;
import static com.babel.employee.constants.SecurityConstants.ROLE_ADMIN;
import static com.babel.employee.constants.SecurityConstants.ROLE_USER;
import static com.babel.employee.constants.SecurityConstants.SWAGGER_PATHS;

@Slf4j
@AllArgsConstructor
@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(SecurityProperties.class)
public class SecurityConfig {

    private RestAccessDeniedHandler restAccessDeniedHandler;
    private RestAuthenticationEntryPoint restAuthenticationEntryPoint;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(headers -> headers.frameOptions().sameOrigin())
                .authorizeHttpRequests(auth -> auth
                        .antMatchers(SWAGGER_PATHS).permitAll()
                        .antMatchers(HttpMethod.GET, HEALTH_PATH).permitAll()
                        .antMatchers(H2_CONSOLE_PATH).permitAll()
                        .antMatchers(HttpMethod.GET, EMPLOYEES_PATH, EMPLOYEES_PATH + "/**").hasAnyRole(ROLE_USER, ROLE_ADMIN)
                        .antMatchers(EMPLOYEES_PATH, EMPLOYEES_PATH + "/**").hasRole(ROLE_ADMIN)
                        .anyRequest().denyAll())
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(restAuthenticationEntryPoint)
                        .accessDeniedHandler(restAccessDeniedHandler))
                .httpBasic(basic -> basic.authenticationEntryPoint(restAuthenticationEntryPoint));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder, SecurityProperties properties) {
        UserDetails user = User.builder()
                .username(properties.user().username())
                .password(passwordEncoder.encode(properties.user().password()))
                .roles(ROLE_USER)
                .build();

        UserDetails admin = User.builder()
                .username(properties.admin().username())
                .password(passwordEncoder.encode(properties.admin().password()))
                .roles(ROLE_ADMIN)
                .build();

        log.info("Loaded in-memory users: '{}' (role {}), '{}' (role {})",
                user.getUsername(), ROLE_USER, admin.getUsername(), ROLE_ADMIN);
        return new InMemoryUserDetailsManager(user, admin);
    }
}
