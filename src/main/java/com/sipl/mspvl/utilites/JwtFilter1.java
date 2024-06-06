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
	
	@Value("${jwt.token.prefix}")
	public String tokenPrefix;

	
	@Autowired
	private JwtTokenHelper jwtTokenHelper;

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest req = (HttpServletRequest) request;
		String requestToken = req.getHeader("X-API-KEY");
	//	String requestToken = req.getHeader("Authorization");
		log.info("Request Tocken:   " + requestToken);
		String username = null;
		String token = null;
		if (requestToken != null && requestToken.startsWith(tokenPrefix)) {
			token = requestToken.substring(6);
			try {
				log.info("Is token Expired ", jwtTokenHelper.isTokenExpired(token));
				username = this.jwtTokenHelper.getUsernameFromToken(token);
			} catch (ExpiredJwtException e) {
				log.info("Jwt token has expired");
				((HttpServletResponse) response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
				response.getOutputStream().write("Due to inactivity your session has been expired".getBytes());
				return;
			}
		}
	}
}
