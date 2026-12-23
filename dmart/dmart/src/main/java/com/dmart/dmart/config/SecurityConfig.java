package com.dmart.dmart.config;

import org.springframework.http.HttpMethod;
import java.util.List;
import java.util.Locale;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import com.dmart.dmart.repository.AccountRepository;
import com.dmart.dmart.repository.AuthorityRepository;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    UserDetailsService userDetailsService(
            AccountRepository accounts, AuthorityRepository authorities) {
        return username -> {
            var account = accounts.findById(username)
                    .orElseThrow(() -> new UsernameNotFoundException("Tài khoản không tồn tại"));
            List<SimpleGrantedAuthority> roles = authorities.findByUsername(username)
                    .stream()
                    .map(authority -> mapRole(authority.getRoleId()))
                    .toList();
            if (roles.isEmpty()) {
                throw new UsernameNotFoundException("Tài khoản chưa được cấp quyền");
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
                // 1. Công khai
                .requestMatchers(HttpMethod.GET, "/api/comments/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/comments").authenticated()
                .requestMatchers("/", "/index.html", "/products.html",
                        "/product-detail.html", "/cart.html", "/checkout.html",
                        "/login.html", "/register.html",
                        "/js/**", "/css/**", "/images/**",
                        "/api/products/**", "/api/categories",
                        "/api/manufactures", "/api/cart/**",
                        "/api/chatbot/ask",
                        "/api/auth/csrf", "/api/auth/register", "/api/auth/me")
                    .permitAll()

                // 2. Chỉ ADMIN được quản lý tài khoản & phân quyền
                .requestMatchers("/admin-accounts.html", "/api/admin/accounts/**", "/test-db")
                    .hasRole("ADMIN")

                // 3. ADMIN và STAFF được truy cập các trang/API quản lý sản phẩm, danh mục, đơn hàng
                .requestMatchers("/admin-*.html", "/api/admin/**", "/api/orders/admin/**")
                    .hasAnyRole("ADMIN", "STAFF")

                // 4. Bắt buộc đăng nhập (Khách hàng, Nhân viên, Admin)
                .requestMatchers("/profile.html", "/history.html",
                        "/api/auth/profile/**", "/api/auth/change-password",
                        "/api/orders/checkout", "/api/orders/history")
                    .authenticated()

                .anyRequest().permitAll())
            .formLogin(form -> form
                .loginPage("/login.html")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login.html?error")
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login.html?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll());

        return http.build();
    }

    private SimpleGrantedAuthority mapRole(String roleId) {
        String role = roleId.toUpperCase(Locale.ROOT).trim();
        return switch (role) {
            case "ADMIN" -> new SimpleGrantedAuthority("ROLE_ADMIN");
            case "STAF", "STAFF" -> new SimpleGrantedAuthority("ROLE_STAFF");
            default -> new SimpleGrantedAuthority("ROLE_CUSTOMER");
        };
    }
}