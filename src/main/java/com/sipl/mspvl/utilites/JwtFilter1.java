package com.sipl.mspvl.utilites;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.ExpiredJwtException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class JwtFilter1 implements Filter {

	 private final JwtTokenHelper jwtTokenHelper;
	 private final String tokenPrefix;
    
    @Autowired
    public JwtFilter1(JwtTokenHelper jwtTokenHelper, @Value("${jwt.token.prefix}") String tokenPrefix) {
        this.jwtTokenHelper = jwtTokenHelper;
        this.tokenPrefix = tokenPrefix;
    }
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String requestToken = req.getHeader("Authorization");
        
        log.info("JwtFilter1 - Request Token: {}", requestToken);
        
        String username = null;
        String token = null;
        log.info("tokenPrefix {} ",tokenPrefix);
        if (requestToken != null && requestToken.startsWith(tokenPrefix)) {
            token = requestToken.substring(tokenPrefix.length()).trim();
            log.info("JwtFilter1 - Extracted Token: {}", token);
            try {
                log.info("JwtFilter1 - Is token expired: {}", jwtTokenHelper.isTokenExpired(token));
                username = this.jwtTokenHelper.getUsernameFromToken(token);
            } catch (ExpiredJwtException e) {
                log.info("JwtFilter1 - Jwt token has expired");
                res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                res.getOutputStream().write("Due to inactivity your session has been expired".getBytes());
                return;
            }
        } else {
            log.info("JwtFilter1 - Jwt token does not begin with Bearer");
        }
        chain.doFilter(request, response);
    }
}
