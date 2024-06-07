package com.sipl.mspvl.utilites;



import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class JwtRequestFilter extends OncePerRequestFilter {

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtTokenHelper jwtTokenHelper;

    @Value("${jwt.token.prefix}")
    public String tokenPrefix;

    @Value("${cached.tag.expiry.timeout}")
    private Long cachedTagExpiryTimeout;

    @Autowired
    @Qualifier("handlerExceptionResolver")
    private HandlerExceptionResolver resolver;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String requestToken = request.getHeader("Authorization");

        log.info("JwtRequestFilter - Request Token: {}", requestToken);

        String username = null;
        String token = null;

        if (requestToken != null && requestToken.startsWith(tokenPrefix)) {
            token = requestToken.substring(tokenPrefix.length()).trim(); // Adjusted to use tokenPrefix length
            try {
                username = this.jwtTokenHelper.getUsernameFromToken(token);
            } catch (IllegalArgumentException e) {
                log.info("JwtRequestFilter - Unable to get Jwt token");
            } catch (ExpiredJwtException e) {
                log.info("JwtRequestFilter - Jwt token has expired");
                resolver.resolveException(request, response, null, e);
                return;
            } catch (MalformedJwtException e) {
                log.info("JwtRequestFilter - Invalid jwt");
            }
        } else {
            log.info("JwtRequestFilter - Jwt token does not begin with Bearer");
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);
            if (this.jwtTokenHelper.validateToken(token, userDetails)) {
                UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                usernamePasswordAuthenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
            } else {
                log.info("JwtRequestFilter - Invalid jwt token");
            }
        } else {
            log.info("JwtRequestFilter - username is null or context is not null");
        }
        filterChain.doFilter(request, response);
    }
}

