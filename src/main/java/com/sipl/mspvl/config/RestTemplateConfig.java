package com.sipl.mspvl.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.support.BasicAuthenticationInterceptor;
import org.springframework.web.client.RestTemplate;

import com.sipl.mspvl.dao.entities.Settings;
import com.sipl.mspvl.dao.repositories.SettingsRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
public class RestTemplateConfig {

	@Autowired
	private SettingsRepository settingsRepository;

	@Bean
	public RestTemplate customRestTemplate() {
		RestTemplate restTemplate = new RestTemplate();
		configureBasicAuth(restTemplate);
		return restTemplate;
	}

	private void configureBasicAuth(RestTemplate restTemplate) {
		log.info("Fetching credentials dynamically from the settings table");
		Settings settings = settingsRepository.findBySettingKey("PostSapApi");
		if (settings != null) {
			String username = settings.getUserName();
			String password = settings.getPassword();
			log.info("Fetched credentials for settings key: PostSapApi");
			restTemplate.getInterceptors().add(new BasicAuthenticationInterceptor(username, password));
		} else {
			log.warn("No credentials found for settings key: PostSapApi");
			throw new IllegalStateException("Settings for key PostSapApi not found.");
		}
	}
}