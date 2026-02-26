package com.example.routing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.core5.util.Timeout;

@SpringBootApplication
@EnableDiscoveryClient
public class RoutingApplication {

	public static void main(String[] args) {
		SpringApplication.run(RoutingApplication.class, args);
	}

	@Bean
	public RestTemplate restTemplate() {
		// Configure request timeouts
		RequestConfig requestConfig = RequestConfig.custom()
			.setConnectTimeout(Timeout.ofMilliseconds(5000))
			.setResponseTimeout(Timeout.ofMilliseconds(10000))
			.build();
		
		// Create HttpClient with request config
		var httpClient = HttpClients.custom()
			.setDefaultRequestConfig(requestConfig)
			.build();
		
		// Use HttpComponentsClientHttpRequestFactory to support PATCH method
		HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory(httpClient);
		
		return new RestTemplate(requestFactory);
	}

}
