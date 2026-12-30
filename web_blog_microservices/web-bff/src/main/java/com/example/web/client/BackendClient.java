package com.example.web.client;

import org.springframework.http.HttpHeaders;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.function.Consumer;
import java.util.function.Supplier;

// [MỚI] Lớp nền cho các client HTTP; thay thế cho việc inject trực tiếp service của module khác.
abstract class BackendClient {
    protected final RestClient client;

    protected BackendClient(String baseUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(1000);
        factory.setReadTimeout(5000);
        this.client = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    /** Gắn "Authorization: Bearer ..." nếu có token. */
    protected static Consumer<HttpHeaders> bearer(String token) {
        return headers -> {
            if (token != null) {
                headers.setBearerAuth(token);
            }
        };
    }

    /** Đổi 401/403 từ service thành UnauthorizedException. */
    protected <T> T call(Supplier<T> action) {
        try {
            return action.get();
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            throw new UnauthorizedException();
        }
    }
}
