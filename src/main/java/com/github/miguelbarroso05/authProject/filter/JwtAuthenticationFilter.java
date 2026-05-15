package com.github.miguelbarroso05.authProject.filter;

import com.github.miguelbarroso05.authProject.service.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends HttpFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    public void doFilter(
            ServletRequest req,
            ServletResponse res,
            FilterChain chain
    ) throws IOException, ServletException {

        HttpServletRequest httpReq = (HttpServletRequest) req;

        String bearerToken = httpReq.getHeader("Authorization");

        if (bearerToken == null || bearerToken.isBlank()) {
            chain.doFilter(req, res);
            return;
        }
        String jwtToken = bearerToken.substring("Bearer ".length());

        try {
            Jws<Claims> claimsJws = jwtService.validateToken(jwtToken);
            UserDetails userDetails = userDetailsService.loadUserByUsername(
                    claimsJws.getPayload()
                            .getSubject()
            );
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(
                            userDetails.getUsername(),
                            null,
                            userDetails.getAuthorities()
                    );
            SecurityContextHolder.getContext()
                    .setAuthentication(authToken);
        } catch (JwtException e) {
            chain.doFilter(req, res);
            return;
        }


        chain.doFilter(req, res);
    }
}
