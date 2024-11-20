package com.sipl.mspvl.utilites;

import java.io.PrintWriter;
import java.io.StringWriter;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Slf4j
@Component
public class ConversionUtil {

//    private final ObjectMapper objectMapper;

//
//    public <T> String getObjectAsJsonString(T obj) {
//        try {
//            return objectMapper.writeValueAsString(obj);
//        } catch (JsonProcessingException e) {
//            log.error("Error converting object to JSON string", e);
//            return obj.toString();
//        }
//    }
    
    public String convertStackTraceAsString(Exception e) {
    	log.info("convertStackTraceAsString");
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }
}

