//package com.sipl.mspvl.config;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.scheduling.annotation.EnableAsync;
//import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
//
//@EnableAsync
//public class AsyncConfiguration {
//	@Bean(name = "asyncExecutor")
//	public ThreadPoolTaskExecutor asyncExecutor() {
//		ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
//		executor.setCorePoolSize(10); // Set the desired core pool size
//		executor.setMaxPoolSize(20); // Set the maximum pool size
//		executor.setQueueCapacity(100); // Set the queue capacity
//		executor.setThreadNamePrefix("AsyncExecutor-");
//		executor.initialize();
//		return executor;
//	}
//}	