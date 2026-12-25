package com.securedevops.config;

import com.securedevops.entity.Role;
import com.securedevops.security.CustomUserDetailsService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationDetailsSource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider() {
            @Override
            protected void additionalAuthenticationChecks(UserDetails userDetails,
                                                        UsernamePasswordAuthenticationToken authentication)
                    throws AuthenticationException {
                super.additionalAuthenticationChecks(userDetails, authentication);
                if (authentication.getDetails() instanceof RoleAwareWebAuthenticationDetails details) {
                    String selectedRole = details.getSelectedRole();
                    if (selectedRole != null && !selectedRole.isBlank()) {
                        boolean hasRole = userDetails.getAuthorities().stream()
                                .anyMatch(auth -> selectedRole.equals(auth.getAuthority()));
                        if (!hasRole) {
                            String registeredRoleDisplay = userDetails.getAuthorities().stream()
                                    .map(auth -> formatRoleDisplay(auth.getAuthority()))
                                    .findFirst()
                                    .orElse("your registered role");
                            throw new RoleMismatchAuthenticationException(
                                    "Role mismatch: this account is registered as " + registeredRoleDisplay
                                            + ". Please select " + registeredRoleDisplay + " to sign in.");
                        }
                    }
                }
            }
        };
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationDetailsSource<HttpServletRequest, WebAuthenticationDetails> roleAwareDetailsSource() {
        return RoleAwareWebAuthenticationDetails::new;
    }

    @Bean
    public AuthenticationFailureHandler roleAwareFailureHandler() {
        return (request, response, exception) -> {
            if (exception instanceof RoleMismatchAuthenticationException) {
                request.getSession().setAttribute("LOGIN_ROLE_ERROR", exception.getMessage());
                String attemptedRole = request.getParameter("loginRole");
                if (attemptedRole != null && !attemptedRole.isBlank()) {
                    request.getSession().setAttribute("LOGIN_ATTEMPTED_ROLE", attemptedRole.trim());
                }
                response.sendRedirect(request.getContextPath() + "/login?roleError=true");
            } else {
                response.sendRedirect(request.getContextPath() + "/login?error=true");
            }
        };
    }

    private static String formatRoleDisplay(String roleName) {
        try {
            Role role = Role.valueOf(roleName);
            return role.getDisplayName() + " (" + role.name() + ")";
        } catch (IllegalArgumentException ex) {
            return roleName;
        }
    }

    public static class RoleAwareWebAuthenticationDetails extends WebAuthenticationDetails {
        private final String selectedRole;

        public RoleAwareWebAuthenticationDetails(HttpServletRequest request) {
            super(request);
            String roleParam = request.getParameter("loginRole");
            this.selectedRole = (roleParam != null) ? roleParam.trim() : null;
        }

        public String getSelectedRole() {
            return selectedRole;
        }
    }

    public static class RoleMismatchAuthenticationException extends AuthenticationException {
        public RoleMismatchAuthenticationException(String msg) {
            super(msg);
        }
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authenticationProvider(authenticationProvider())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**", "/h2-console/**", "/login", "/register").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/settings/**", "/api/settings/**").hasAnyRole("ADMIN", "DEVELOPER")
                .requestMatchers("/auditor/**").hasRole("AUDITOR")
                .requestMatchers("/reports/**", "/audit/**", "/audit-logs/**").hasAnyRole("ADMIN", "DEVELOPER", "AUDITOR")
                .requestMatchers(HttpMethod.GET, "/projects/new", "/projects/*/edit").hasAnyRole("ADMIN", "DEVELOPER")
                .requestMatchers(HttpMethod.POST, "/projects", "/projects/**").hasAnyRole("ADMIN", "DEVELOPER")
                .requestMatchers(HttpMethod.POST, "/findings/*/resolve").hasAnyRole("ADMIN", "DEVELOPER")
                .requestMatchers(HttpMethod.POST, "/pipelines/trigger/**").hasAnyRole("ADMIN", "DEVELOPER")
                .requestMatchers(HttpMethod.POST, "/deployments/*/start", "/deployments/*/stop").hasAnyRole("ADMIN", "DEVELOPER")
                .requestMatchers(HttpMethod.POST, "/api/projects/*/sync/**", "/api/projects/*/scan/**").hasAnyRole("ADMIN", "DEVELOPER")
                .requestMatchers("/projects/**", "/findings/**", "/pipelines/**", "/deployments/**", "/api/**").hasAnyRole("ADMIN", "DEVELOPER", "AUDITOR")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .authenticationDetailsSource(roleAwareDetailsSource())
                .defaultSuccessUrl("/dashboard", true)
                .failureHandler(roleAwareFailureHandler())
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/h2-console/**", "/api/**") // Allow API calls and H2 console
            )
            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin()) // Required for H2 console
            );

        return http.build();
    }
}
