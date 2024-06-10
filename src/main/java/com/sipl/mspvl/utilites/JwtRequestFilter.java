package com.sipl.mspvl.utilites;



import java.io.IOException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import com.sipl.mspvl.dao.service.RedisUserDetailsCacheService;
import com.sipl.mspvl.exception.CustomRuntimeException;
import com.sipl.mspvl.request.JwtRequest;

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

    @Value("${session.timeout}")
    private Long cachedTagExpiryTimeout;

    @Autowired
    @Qualifier("handlerExceptionResolver")
    private HandlerExceptionResolver resolver;
    
    @Autowired
    private IncomingMessageParser incomingMessageParser;
    
	@Autowired
	private RedisUserDetailsCacheService redisUserDetailsCacheService;
    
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
//			   if (redisUserDetailsCacheService.isBlacklistedToken(username,token)) {
//	                log.info("JwtRequestFilter - Token is blacklisted");
//	             //   redisUserDetailsCacheService.blacklistToken(username,token);
//					throw new CustomRuntimeException(
//							"Due to inactivity your session has been expired please relogin",
//							HttpStatus.REQUEST_TIMEOUT);
//	            }
				JwtRequest cachedValue = redisUserDetailsCacheService.getObjectFromCache(username, JwtRequest.class);
				if (cachedValue != null) {
					LocalDateTime lastActivityTime = cachedValue.getLastActivityTime();
					LocalDateTime currentTime = LocalDateTime.now();
					long minutesDifference = ChronoUnit.MINUTES.between(lastActivityTime, currentTime);
					log.info("time difference {}", minutesDifference);
					log.info("cacheTimeOut {}", cachedTagExpiryTimeout);
					if (minutesDifference >= cachedTagExpiryTimeout) {
						log.info("Session timeout: {}", minutesDifference);
					//	redisUserDetailsCacheService.blacklistToken(username,token);
						throw new CustomRuntimeException(
								"Due to inactivity your session has been expired please relogin",
								HttpStatus.REQUEST_TIMEOUT);
					} else {
						cachedValue.setLastActivityTime(LocalDateTime.now());
						String userData = incomingMessageParser.parseObjectToJsonString(cachedValue);
						log.info("UserData is {}", userData);
						redisUserDetailsCacheService.put(username, userData);
					}
				}
			} catch (IllegalArgumentException e) {
				log.info("JwtRequestFilter - Unable to get Jwt token");
			} catch (CustomRuntimeException e) {
				log.info("JwtRequestFilter - Your session has been expired");
				UserDetails userDetails = userDetailsService.loadUserByUsername(username);
				redisUserDetailsCacheService.remove(this.jwtTokenHelper.getUsernameFromToken(token));
				response.setHeader("token", this.jwtTokenHelper.generateToken(userDetails));
				resolver.resolveException(request, response, null, e);
				return;
			} catch (ExpiredJwtException e) {
				log.info("JwtRequestFilter - Jwt token has expired");
				redisUserDetailsCacheService.remove(this.jwtTokenHelper.getUsernameFromToken(token));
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
				usernamePasswordAuthenticationToken
						.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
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

