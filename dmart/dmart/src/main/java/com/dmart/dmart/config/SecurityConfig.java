package com.dmart.dmart.config;

import java.util.List;
import java.util.Locale;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import com.dmart.dmart.repository.AccountRepository;
import com.dmart.dmart.repository.AuthorityRepository;

@Configuration
public class SecurityConfig {
    @Bean
    UserDetailsService userDetailsService(
            AccountRepository accounts, AuthorityRepository authorities) {
        return username -> {
            var account = accounts.findById(username)
                    .orElseThrow(() -> new UsernameNotFoundException("Account not found"));
            List<SimpleGrantedAuthority> roles = authorities.findByUsername(username)
                    .stream()
                    .map(authority -> mapRole(authority.getRoleId()))
                    .toList();
            if (roles.isEmpty()) {
                throw new UsernameNotFoundException("Account has no role");
            }
            return User.withUsername(account.getUsername())
                    .password(account.getPassword())
                    .authorities(roles)
                    .build();
        };
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf
                    .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                    .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers("/", "/index.html", "/products.html",
                        "/product-detail.html", "/login.html", "/register.html",
                        "/js/**", "/images/**",
                        "/api/products/**", "/api/categories",
                        "/api/manufactures", "/api/chatbot/ask",
                        "/api/auth/csrf", "/api/auth/register",
                        "/api/auth/me")
                    .permitAll()
                .requestMatchers("/admin-accounts.html", "/api/admin/accounts/**")
                    .hasRole("ADMIN")
                .requestMatchers("/admin-*.html", "/api/admin/**",
                        "/api/orders/admin/**").hasAnyRole("ADMIN", "STAFF")
                .requestMatchers("/api/orders/checkout", "/api/orders/history",
                        "/api/auth/profile/**", "/history.html", "/profile.html")
                    .authenticated()
                .requestMatchers("/test-db").hasRole("ADMIN")
                .anyRequest().permitAll())
            .formLogin(form -> form
                .loginPage("/login.html")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login.html?error")
                .permitAll())
            .logout(logout -> logout
                .logoutSuccessUrl("/login.html?logout")
                .permitAll());
        return http.build();
    }

    private SimpleGrantedAuthority mapRole(String roleId) {
        String role = roleId.toUpperCase(Locale.ROOT);
        return switch (role) {
            case "ADMIN" -> new SimpleGrantedAuthority("ROLE_ADMIN");
            case "STAF", "STAFF" -> new SimpleGrantedAuthority("ROLE_STAFF");
            default -> new SimpleGrantedAuthority("ROLE_CUSTOMER");
        };
    }
}
