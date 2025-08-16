package com.gmatsika.forexservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "auth", url = "${app.auth-service.url:http://localhost:8081}",
        fallbackFactory = AuthServiceClientFallback.class)
public interface AuthServiceClient {

    @GetMapping("/api/auth/validate")
    ResponseEntity<UserInfo> validateToken(@RequestHeader("Authorization") String authorization);

    record UserInfo(String id,
                    String email,
                    String name,
                    boolean active
    ) {
    }
}
