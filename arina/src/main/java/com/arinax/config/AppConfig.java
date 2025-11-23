package com.arinax.config;

import java.util.Properties;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.web.client.RestTemplate;
@Configuration
public class AppConfig {

	 @Bean
	    public RestTemplate restTemplate() {
	        return new RestTemplate();
	    }
	 
//	 
//	    @Bean
//	    public JavaMailSender javaMailSender() {
//	        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
//	        mailSender.setHost("smtp.zoho.com");
//	        mailSender.setPort(587);
//	        mailSender.setUsername("info@mytufan.com");
//	        mailSender.setPassword("KaQCieCKtdsG");
//
//	        Properties props = mailSender.getJavaMailProperties();
//	        props.put("mail.transport.protocol", "smtp");
//	        props.put("mail.smtp.auth", "true");
//	        props.put("mail.smtp.starttls.enable", "true");
//	        props.put("mail.debug", "true");
//
//	        return mailSender;
//	    }
}
