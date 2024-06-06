package com.sipl.mspvl.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.sipl.mspvl.utilites.JwtFilter1;
import com.sipl.mspvl.utilites.JwtRequestFilter;

@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean<JwtFilter1> greetingFilterRegistrationBean() {
        FilterRegistrationBean<JwtFilter1> registrationBean = new FilterRegistrationBean<JwtFilter1>();
        registrationBean.setName("JwtFilter1");
        JwtFilter1 greetingFilter = new JwtFilter1();
        registrationBean.setFilter(greetingFilter);
        registrationBean.setOrder(1);
        return registrationBean;
    }

    @Bean
    public FilterRegistrationBean<JwtRequestFilter> helloFilterRegistrationBean() {
        FilterRegistrationBean<JwtRequestFilter> registrationBean = new FilterRegistrationBean<JwtRequestFilter>();
        registrationBean.setName("JwtRequestFilter");
        JwtRequestFilter helloFilter = new JwtRequestFilter();
        registrationBean.setFilter(helloFilter);
        registrationBean.setOrder(2);
        return registrationBean;
    }
}
