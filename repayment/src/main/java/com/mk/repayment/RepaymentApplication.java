package com.mk.repayment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@EnableScheduling
public class RepaymentApplication {

	public static void main(String[] args) {
		SpringApplication.run(RepaymentApplication.class, args);
		callDigiLockerDetailsApi("937256826095049493");
	}

	public static String callDigiLockerDetailsApi(String transactionId) {

		try {

			// URL
			String url = "https://apidemo.digitap.work/ent/v1/kyc/get-digilocker-details";

			// Request Body
			Map<String, Object> requestBodyMap = new LinkedHashMap<>();
			requestBodyMap.put("transactionId", transactionId);

			// Credentials
			String username = "33907422";
			String password = "VYGMLJ2c1bSEnOIACEjjaNPmuo1oDleI";

			String authString = username.trim() + ":" + password.trim();

			String authCredentials = Base64.getEncoder()
					.encodeToString(authString.getBytes(StandardCharsets.UTF_8));

			// Headers
			HttpHeaders headers = new HttpHeaders();

			headers.setContentType(MediaType.APPLICATION_JSON);
			headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

			headers.set("ent_authorization", authCredentials);

			// Optional (to mimic Postman)
			headers.add("User-Agent", "PostmanRuntime/7.54.0");
			headers.add("Accept", "*/*");

			// Logs
			System.out.println("URL : " + url);
			System.out.println("HEADERS : " + headers);
			System.out.println("BODY : " + requestBodyMap);
			System.out.println("AUTH : " + authCredentials);

			// RestTemplate
			RestTemplate restTemplate = new RestTemplate();

			HttpEntity<Map<String, Object>> entity =
					new HttpEntity<>(requestBodyMap, headers);

			ResponseEntity<String> response = restTemplate.exchange(
					url,
					HttpMethod.POST,
					entity,
					String.class
			);

			System.out.println("STATUS CODE : " + response.getStatusCodeValue());
			System.out.println("RESPONSE : " + response.getBody());

			return response.getBody();

		} catch (HttpClientErrorException ex) {

			System.out.println("STATUS : " + ex.getStatusCode());
			System.out.println("ERROR BODY : " + ex.getResponseBodyAsString());
			System.out.println("ERROR HEADERS : " + ex.getResponseHeaders());

			ex.printStackTrace();

		} catch (Exception e) {

			e.printStackTrace();
		}

		return null;
	}

}
