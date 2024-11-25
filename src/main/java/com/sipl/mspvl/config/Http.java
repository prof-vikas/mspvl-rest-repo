package com.sipl.mspvl.config;

import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;

import javax.net.ssl.SSLContext;

import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.http.ssl.TrustStrategy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.client.support.BasicAuthenticationInterceptor;
import org.springframework.web.client.RestTemplate;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
public class Http {
	
	@Value("${SAPUsername}")
	private String SAPUsername;

	@Value("${SAPPassword}")
	private String SAPPassword;
	
	
	@Bean  
	public RestTemplate restTemplate() throws KeyStoreException, NoSuchAlgorithmException, KeyManagementException {  
	    log.info("Creating instance of RestTemplate with ignore certificate verification");  

	    // Create SSL context that ignores certificate verification  
	    SSLContext ignoreCertsSslContext = org.apache.http.ssl.SSLContexts.custom()  
	            .loadTrustMaterial(null, (X509Certificate[] chain, String authType) -> true)  
	            .build();  

	    // Configure HTTP client with SSL support  
	    CloseableHttpClient httpClient = HttpClients.custom()  
	            .setSSLSocketFactory(new SSLConnectionSocketFactory(ignoreCertsSslContext))  
	            .build();  

	    // Set timeout settings  
	    HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory(httpClient);  
	    requestFactory.setConnectTimeout(5000);
	    requestFactory.setReadTimeout(5000);

	    log.info("Created instance of RestTemplate");  
	    return new RestTemplate(requestFactory);  
	}
	
	@Bean("sapRestTemplate")  
	public RestTemplate restTemplateWithTimeoutAndSSL() throws Exception {  
	    TrustStrategy acceptingTrustStrategy = (certChain, authType) -> true;  

	    SSLContext sslContext = SSLContextBuilder.create()  
	            .loadTrustMaterial(null, acceptingTrustStrategy)  
	            .build();  

	    CloseableHttpClient httpClient = HttpClients.custom()  
	            .setSslcontext(sslContext)  
	            .setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)  
	            .build();  
	    HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory(httpClient);  
	    requestFactory.setConnectTimeout(5000); // 5 seconds connection timeout  
	    requestFactory.setReadTimeout(5000);    

	    RestTemplate restTemplate = new RestTemplate(requestFactory);  
	    log.info("<<<<<<<Creating Basic Auth object>>>>>>>");
	    restTemplate.getInterceptors().add(new BasicAuthenticationInterceptor(SAPUsername, SAPPassword));  
	    return restTemplate;  
	}  
}
