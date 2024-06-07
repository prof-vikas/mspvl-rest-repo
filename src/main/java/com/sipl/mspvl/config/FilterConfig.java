//package com.sipl.mspvl.config;
//
//import org.springframework.boot.web.servlet.FilterRegistrationBean;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//import com.sipl.mspvl.utilites.JwtFilter1;
//import com.sipl.mspvl.utilites.JwtRequestFilter;
//
//@Configuration
//public class FilterConfig {
//
//    @Bean
//    public FilterRegistrationBean<JwtFilter1> jwtFilter1RegistrationBean(JwtFilter1 jwtFilter1) {
//        FilterRegistrationBean<JwtFilter1> registrationBean = new FilterRegistrationBean<>(jwtFilter1);
//        registrationBean.setName("JwtFilter1");
//        registrationBean.setOrder(1); // Ensure this is the first filter
//        return registrationBean;
//    }
//
//    @Bean
//    public FilterRegistrationBean<JwtRequestFilter> jwtRequestFilterRegistrationBean(JwtRequestFilter jwtRequestFilter) {
//        FilterRegistrationBean<JwtRequestFilter> registrationBean = new FilterRegistrationBean<>(jwtRequestFilter);
//        registrationBean.setName("JwtRequestFilter");
//        registrationBean.setOrder(2); // Ensure this is the second filter
//        return registrationBean;
//    }
//}
//
