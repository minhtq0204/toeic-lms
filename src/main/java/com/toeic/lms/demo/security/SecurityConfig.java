package com.toeic.lms.demo.security;

import com.toeic.lms.demo.security.jwt.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// spider architecture
@Configuration
// turn on web security => must have
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;


    @Bean
    public UserDetailsService userDetailsService () {
        UserDetails userDetails = User.builder()
                .username("admin")
                // need to be bycrypted => use password encoder to encode password
                .password("$2a$12$xcILXsTisWRvT9EQk594euvSjawAonyNLJHyboswRZjvsO7nXBE2K")
                .roles("ADMIN")
                .build();

        return new InMemoryUserDetailsManager(userDetails);
    }
    // tao 1 cai pheu de loc
    @Bean
    public org.springframework.security.web.SecurityFilterChain securityFilterChain (HttpSecurity http) {

        // tat csrf vi sao ?
        // de FE co the goi duoc API
        http
                .csrf(AbstractHttpConfigurer::disable)
                // cấu hình cho phép FE có thể truy cập vào các API nào của BE
                .cors(Customizer.withDefaults())
                // cấu hình phân quyền
                .authorizeHttpRequests(auth -> auth
                        // request matchers: các đường dẫn mà FE có thể truy cập
                        // permitAll: cho phép truy cập mà không cần đăng nhập
                        // anyRequest: các đường dẫn còn lại, cần phải đăng nhập mới truy cập được
                        // authenticated: đã đăng nhập
                        .requestMatchers("/api/v1/auth/**", "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**")
                        // Swagger UI + OpenAPI spec
                        .permitAll()
                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session
                        // stateless
                        .sessionCreationPolicy(org.springframework.security.config.http.SessionCreationPolicy.STATELESS)
                )
                // need to have jwt authentication filter and username password authentication filter
                // to make sure filter verify the jwt token first so that others filter don't interrupt the flow
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        ;

        return http.build();
    }

    /*
    tại sao phải tắt csrf
    - cơ chế chống tấn công giả mạo
    - sinh ra để bảo vệ hệ thống dùng session và cookie
    - khi use rest api or mobile app, we use authentication token on header => csrf is no need anymore
    - also it prevents access from POST/PUT/DELETE requests from other domains
    */

    /*
    stateless session ?
    - like usual, spring will create a session which saves on server's memory (RAM).
    - but following the RESTful API design is stateless
    => have to stateless on session creation policy to tell Spring not to save any things on that memory
    - everytime a request comes, we will include the authentication token for spring to check it
    => help our system can easily scale up without worrying about duplication login session
    */

    /*
    can not lazily => FetchType.EAGER
    */



}
