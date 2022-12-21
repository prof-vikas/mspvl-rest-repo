package com.sipl.mspvl.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
//import org.springframework.boot.context.properties.ConfigurationProperties;
//import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
public class WriterRecordRfidConfig {
//	@Bean
//	@Primary
//	@ConfigurationProperties(prefix="spring.datasource")
//	public DataSource primaryDataSource1() {
//	    return DataSourceBuilder.create().build();
//	}
//
//	@Bean
//	@ConfigurationProperties(prefix="db2.datasource")
//	public DataSource secondaryDataSource2() {
//	    return DataSourceBuilder.create().build();
//	}

	@Value("${spring.datasource.url}")
	private String springUrl;

	@Value("${spring.datasource.driverClassName}")
	private String springDriverClassName;

	@Value("${spring.datasource.username}")
	private String springUserName;

	@Value("${spring.datasource.password}")
	private String springPassword;
	

	@Value("${db2.datasource.url}")
	private String db2Url;

	@Value("${db2.datasource.driverClassName}")
	private String db2DriverClassName;

	@Value("${db2.datasource.username}")
	private String db2UserName;

	@Value("${db2.datasource.password}")
	private String db2Password;

	@Primary
	@Bean
	@ConfigurationProperties(prefix="spring.datasource")
	public DataSource primaryDataSource() {
		log.info("calling primaryDataSource()");
		DriverManagerDataSource dataSource = new DriverManagerDataSource();
		dataSource.setDriverClassName(springDriverClassName);
		dataSource.setUrl(springUrl);
		dataSource.setUsername(springUserName);
		dataSource.setPassword(springPassword);
		log.debug("returns the primaryDataSource" + dataSource);
		log.info(" end primaryDataSource()");
		return dataSource;
	}
	
	@Bean
	@ConfigurationProperties(prefix="db2.datasource")
	public DataSource secondaryDataSource() {
		log.info("calling secondaryDataSource()");
		DriverManagerDataSource dataSource = new DriverManagerDataSource();
		dataSource.setDriverClassName(db2DriverClassName);
		dataSource.setUrl(db2Url);
		dataSource.setUsername(db2UserName);
		dataSource.setPassword(db2Password);
		log.debug("returns the secondaryDataSource" + dataSource);
		log.info(" end secondaryDataSource()");
		return dataSource;
	}

}
