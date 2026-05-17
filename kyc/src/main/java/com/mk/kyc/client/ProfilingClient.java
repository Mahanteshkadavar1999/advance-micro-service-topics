package com.mk.kyc.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "profiling-service", url = "${feign.client.config.profiling-service.url:}")
public interface ProfilingClient {

    @PatchMapping("/api/v1/profile/internal/{userId}/pan-verified")
    void markPanVerified(@PathVariable Long userId);
}
