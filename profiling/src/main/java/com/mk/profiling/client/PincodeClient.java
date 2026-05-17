package com.mk.profiling.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class PincodeClient {

    private final RestTemplate restTemplate;

    /**
     * Uses India Post's public pincode API to validate and fetch location details.
     * API: https://api.postalpincode.in/pincode/{pincode}
     */
    @SuppressWarnings("unchecked")
    public PincodeDetails fetchPincodeDetails(String pincode) {
        try {
            String url = "https://api.postalpincode.in/pincode/" + pincode;
            List<Map<String, Object>> response = restTemplate.getForObject(url, List.class);

            if (response != null && !response.isEmpty()) {
                Map<String, Object> result = response.get(0);
                String status = (String) result.get("Status");
                if ("Success".equalsIgnoreCase(status)) {
                    List<Map<String, Object>> postOffices = (List<Map<String, Object>>) result.get("PostOffice");
                    if (postOffices != null && !postOffices.isEmpty()) {
                        Map<String, Object> po = postOffices.get(0);
                        return PincodeDetails.builder()
                                .valid(true)
                                .district((String) po.get("District"))
                                .state((String) po.get("State"))
                                .pincode(pincode)
                                .build();
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Pincode lookup failed for {}: {}", pincode, e.getMessage());
        }
        return PincodeDetails.builder().valid(false).pincode(pincode).build();
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class PincodeDetails {
        private boolean valid;
        private String pincode;
        private String district;
        private String state;
    }
}
