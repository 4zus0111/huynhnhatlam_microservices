package com.bhms.rental.config;

import com.bhms.rental.client.PropertyClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableFeignClients(basePackageClasses = PropertyClient.class)
public class FeignConfig {}
