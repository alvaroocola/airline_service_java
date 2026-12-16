package com.airline.common.web;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class RateLimitFilterTest {

    private final RateLimitFilter filter = new RateLimitFilter(
            new RateLimitProperties(100, Map.of("POST /payments/tokens", 2)),
            Clock.fixed(Instant.parse("2030-01-01T00:00:00Z"), ZoneOffset.UTC));

    private int call(String ip) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/payments/tokens");
        request.addHeader("X-Forwarded-For", ip);
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, new MockFilterChain());
        return response.getStatus();
    }

    @Test
    void blocksAfterTheRouteLimitAndCountsEachIpApart() throws Exception {
        assertEquals(200, call("10.0.0.1"));
        assertEquals(200, call("10.0.0.1"));
        assertEquals(429, call("10.0.0.1"));
        assertEquals(200, call("10.0.0.2"));
    }
}
