package com.toeic.lms.demo.security.jwt;

import com.toeic.lms.demo.utils.DataUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;

    // this service is used to load user details from the database based on the username extracted from the JWT token
    @Autowired
    private UserDetailsService userDetailsService;


    // method to filter incoming requests and validate JWT tokens
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // get authorization header from the request => token
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username;

        // valid header is existed and starts with Bearer
        if (DataUtils.isNull(authHeader) || !authHeader.startsWith("Bearer ")) {
            // do filter is used for continue the filter chain and pass the request and response to the next filter in the chain
            filterChain.doFilter(request, response);
            // return to stop further processing of the request
            // 403 bad request
            return;
        }

        // get jwt token from header by removing "Bearer " prefix
        jwt = authHeader.substring(7);
        try {
            // get username from jwt token
            username = jwtService.extractUsername(jwt);

            /*
            + check if username is not null and user is not authenticated yet
            + load user details from the database based on the username
            + validate the jwt token with user details
            + if valid, set authentication in the security context
             */
            if (!DataUtils.isNull(username) && SecurityContextHolder.getContext().getAuthentication() == null) {
                // this is a reference variable that point to itself, help to access attributes and methods from class without creating a new instance of the class
                // load user details from the database based on the username
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);
                // valid token with user details
                if (jwtService.validateToken(jwt, userDetails)) {
                    // save information into SecurityContextHolder to use in the next request

                    // create an authentication token with the user details and authorities
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

                    // set details of the authentication token with the request
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // set authentication in security context
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }

        } catch (Exception e) {
            // used logging in here to check
            log.error("Error jwt check token: " + e.getMessage());
        }

        // java servelet filter
        // doFilter is used to continue the filter chain and pass the request and response to the next filter in the chain
        filterChain.doFilter(request, response);
    }
}

/*
authentication principal can be used to get the username of authenticated user in the controller
 */