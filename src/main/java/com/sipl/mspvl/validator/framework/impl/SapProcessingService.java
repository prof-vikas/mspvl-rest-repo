package com.sipl.mspvl.validator.framework.impl;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.sipl.mspvl.dao.entities.CommonInterface;
import com.sipl.mspvl.dao.entities.Settings;
import com.sipl.mspvl.dao.repositories.CommonInterfaceRepository;
import com.sipl.mspvl.dao.repositories.SettingsRepository;
import com.sipl.mspvl.enums.RequestStatus;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SapProcessingService {
	
    @Autowired
    private final RestTemplate restTemplate;
    
	@Autowired
	private CommonInterfaceRepository commonInterfaceRepository;
    
    @Autowired
	public SapProcessingService(@Qualifier("customRestTemplate") RestTemplate customRestTemplate,
			SettingsRepository settingsRepository) {
		this.restTemplate = customRestTemplate;
	}

    @Async
	public void callSapApi(String jsonPayload, Settings settings, CommonInterface commonInterface) {
		log.info("Preparing to call SAP API with settingsKey: {}", settings);

		if (settings == null) {
			log.error("Settings not found for key: {}", settings);
			throw new IllegalArgumentException("Settings not found for key: " + settings);
		}
		String url = settings.getUrl();
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		HttpEntity<String> requestEntity = new HttpEntity<>(jsonPayload, headers);

		log.info("Calling SAP API at URL: {}", url);
		try {
			ResponseEntity<String> sapResponse =  restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);
			commonInterface.setRequestUrl(settings.getUrl());
			if (sapResponse.getStatusCode().is2xxSuccessful()) {
				commonInterface.setIsPosted(true);
			} else {
				log.warn("SAP API call failed. Setting status as PENDING.");
				commonInterface.setResponseObject("Failed to call SAP API: " + sapResponse.getBody());
				commonInterface.setIsPosted(false);
			}
			processSapApiResponse(sapResponse, commonInterface);
			commonInterfaceRepository.save(commonInterface);
		} catch (RestClientException ex) {
			log.error("SAP API call failed for URL: {}. Error: {}", url, ex.getMessage());
			return;
		}
	}
    
	private void processSapApiResponse(ResponseEntity<String> sapResponse, CommonInterface commonInterface) {
		log.info("Processing SAP API response with status code: {}", sapResponse.getStatusCode());
		commonInterface.setResponseObject(sapResponse.getBody());
		log.info("ResponseObject for final grade {}", sapResponse.getBody());
		commonInterface.setResponseTimestamp(LocalDateTime.now());
		if (sapResponse.getStatusCode().is2xxSuccessful()) {
			log.info("SAP API response indicates success.");
			commonInterface.setStatus(RequestStatus.SUCCESSFUL);
		} else if (sapResponse.getStatusCode().is4xxClientError()) {
			log.warn("Client error returned by SAP API: {}", sapResponse.getStatusCode());
			commonInterface.setStatus(RequestStatus.REST_CLIENT_EXCEPTION);
		} else if (sapResponse.getStatusCode().is5xxServerError()) {
			log.error("Server error returned by SAP API: {}", sapResponse.getStatusCode());
			commonInterface.setStatus(RequestStatus.SERVICE_NOT_AVIALABLE);
		} else {
			log.error("Unexpected status code from SAP API: {}", sapResponse.getStatusCode());
			commonInterface.setStatus(RequestStatus.SEND_FAILED);
		}
		commonInterfaceRepository.save(commonInterface);
	}
}
