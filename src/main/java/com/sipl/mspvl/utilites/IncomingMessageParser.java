package com.sipl.mspvl.utilites;

import java.io.PrintWriter;
import java.io.StringWriter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sipl.mspvl.request.JwtRequest;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class IncomingMessageParser {
	@Autowired
	private ObjectMapper mapper;

	public String parseObjectToJsonString(Object object) throws JsonProcessingException {
		log.info("Start parsing {} to JwtRequest", object);
		String parsedValue = mapper.writeValueAsString(object);
		log.info("Successfully parsed");
		return parsedValue;
	}

	public JwtRequest parseJsonStringToJwtRequest(String message) throws JsonProcessingException {
		log.info("Start parsing {} to JwtRequest", message);
		JwtRequest dto = mapper.readValue(message, JwtRequest.class);
		log.info("Successfully parsed");
		return dto;
	}
	
    public String convertStackTraceAsString(Exception e) {
    	log.info("convertStackTraceAsString");
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }
}
