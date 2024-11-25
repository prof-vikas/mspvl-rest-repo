package com.sipl.mspvl;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@EnableCaching
@ComponentScan(basePackages = { "com.sipl","com.sipl.mspvl.config"})
@SpringBootApplication
@EnableAspectJAutoProxy
public class MspvlGradingRestServiceMain extends SpringBootServletInitializer {
	public static void main(String[] args) {
		SpringApplication.run(MspvlGradingRestServiceMain.class, args);
	}
}
