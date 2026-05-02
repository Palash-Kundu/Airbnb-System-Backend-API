package com.ABL.AirBnb.Filter;

import com.ABL.AirBnb.Entity.Auth.User;
import com.ABL.AirBnb.Security.JwtService;
import com.ABL.AirBnb.Service.UserService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
@Configuration
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    private final UserService userService;
    private final JwtService jwtService;
    @Autowired
    @Qualifier("handlerExceptionResolver")
    private HandlerExceptionResolver handlerExceptionResolver;
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            String jwtTokenHeader = request.getHeader("Authorization");
            if (jwtTokenHeader == null || !jwtTokenHeader.startsWith("Bearer")) {
                filterChain.doFilter(request, response);
                return;
            } else {
                String jwtToken = jwtTokenHeader.split("Bearer ")[1];
                if (jwtToken != null) {
                    Long userId = this.jwtService.getUserIdFromJwtToke(jwtToken);
                    if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                        User user = this.userService.getUserById(userId);
                        if (user != null) {
                            UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                                    new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                            usernamePasswordAuthenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                            SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
                        }
                    }
                }
            }
            filterChain.doFilter(request, response);
        }
        catch (JwtException exception){
            handlerExceptionResolver.resolveException(request,response,null,exception);
        }
    }
}
