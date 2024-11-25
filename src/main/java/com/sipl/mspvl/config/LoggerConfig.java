package com.sipl.mspvl.config;

import java.time.Duration;
import java.time.Instant;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sipl.mspvl.utilites.IncomingMessageParser;

import lombok.extern.slf4j.Slf4j;

@Aspect
@Component
@Slf4j
public class LoggerConfig {
	
	@Autowired
	private IncomingMessageParser incomingMessgaeParser;
	
//	@Around("execution(* com.sipl.mspvl.dao.service.*.*(..))"
//			+ "&& !within(com.sipl.mspvl.config.ThresholdParamtersConfig)"
//			+ "&& !within(com.sipl.mspvl.dao.service.ThresholdSerivce)")
//	public Object log(ProceedingJoinPoint joinPoint) throws Throwable {
//		log.info(joinPoint.getSignature().getName() + " method execution start");
//		Instant start = Instant.now();
//		Object result = joinPoint.proceed();
//		Instant finish = Instant.now();
//		long timeElapsed = Duration.between(start, finish).toMillis();
//		log.info("Time took to execute the method : " + timeElapsed);
//		log.info(joinPoint.getSignature().getName() + " method execution end");
//		return result;
//	}
	
	
	@Around("execution(* com.sipl.mspvl.dao.service.*.*(..))"+  
	        "&& !within(com.sipl.mspvl.config.ThresholdParamtersConfig)"+  
	        "&& !within(com.sipl.mspvl.dao.service.ThresholdSerivce)")  
	public Object log(ProceedingJoinPoint joinPoint) throws Throwable {  
	    log.info(joinPoint.getSignature().getName() + " method execution start");  
	    Object[] args = joinPoint.getArgs();  
	    String requestJson = toJson(args);  
	    log.info("Request: {}", requestJson);  
	    Instant start = Instant.now();  
	    try {  
	        Object result = joinPoint.proceed();  
	        String responseJson = toJson(result);  
	        log.info("Response: {}", responseJson);  
	        Instant finish = Instant.now();  
	        long timeElapsed = Duration.between(start, finish).toMillis();  
	        log.info("Time took to execute the method: {} ms", timeElapsed);  
	        log.info(joinPoint.getSignature().getName() + " method execution end");  
	        return result;  
	    } catch (Throwable e) {  
	        log.error("Exception occurred in " + joinPoint.getSignature().getName() + " method: ", e);  
	        throw e;  
	    }  
	}
	
	@Around("@annotation(com.sipl.mspvl.config.LogThirdPartyApiCall)")
	public Object logData(ProceedingJoinPoint joinPoint) throws Throwable {
		Object data=log(joinPoint);
		return data;
	}
	
	
	private String toJson(Object obj) {  
	    try {  
	    	return incomingMessgaeParser.parseObjectToJsonString(obj);  
	    } catch (JsonProcessingException e) {  
	        log.error("Error converting object to JSON: ", e);  
	        return "Error converting to JSON";  
	    }
	}  
}
