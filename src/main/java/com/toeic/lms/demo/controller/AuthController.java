package com.toeic.lms.demo.controller;

import com.toeic.lms.demo.security.jwt.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserDetailsService userDetailsService;

    @GetMapping("/token")
    public String getToken () {
        UserDetails userDetails = userDetailsService.loadUserByUsername("admin");
        return jwtService.generateToken(userDetails);
    }



    /*
    get the error: the dependencies of some of the beans in the application context form a cycle:
    jwtAuthenticationFilter
    securityConfig

    2 bean was created
    + 1 bean at security config
    + 1 bean at jwtAuthenticationFilter (autowried jwtService)
     */
}
