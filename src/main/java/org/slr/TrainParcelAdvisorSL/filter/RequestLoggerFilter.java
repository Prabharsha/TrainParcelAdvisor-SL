package org.slr.TrainParcelAdvisorSL.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Component
@Order(1)
public class RequestLoggerFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggerFilter.class);

    private static final int MAX_BODY_LOG_SIZE = 2000; // characters

    // Paths to skip body logging (e.g. multipart / binary uploads)
    private static final String[] SKIP_BODY_PATHS = {"/actuator"};

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String requestId = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        MDC.put("requestId", requestId);

        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

        long startTime = System.currentTimeMillis();

        try {
            filterChain.doFilter(wrappedRequest, wrappedResponse);
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            int status = wrappedResponse.getStatus();

            String requestBody = getRequestBody(wrappedRequest);
            String responseBody = getResponseBody(wrappedResponse);

            if (status >= 500) {
                log.error(buildLogMessage(requestId, request, status, duration, requestBody, responseBody));
            } else if (status >= 400) {
                log.warn(buildLogMessage(requestId, request, status, duration, requestBody, responseBody));
            } else {
                log.info(buildLogMessage(requestId, request, status, duration, requestBody, responseBody));
            }

            // Copy response body back so the client still receives it
            wrappedResponse.copyBodyToResponse();
            MDC.clear();
        }
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private String buildLogMessage(String requestId,
                                   HttpServletRequest request,
                                   int status,
                                   long duration,
                                   String requestBody,
                                   String responseBody) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n┌─────────────────────────────────────────────────────────\n");
        sb.append(String.format("│ [%s] %s %s%n",
                requestId,
                request.getMethod(),
                request.getRequestURI()));

        if (request.getQueryString() != null) {
            sb.append(String.format("│ Query     : %s%n", request.getQueryString()));
        }

        sb.append(String.format("│ Client IP : %s%n", getClientIp(request)));
        sb.append(String.format("│ User-Agent: %s%n", truncate(request.getHeader("User-Agent"), 120)));
        sb.append(String.format("│ Status    : %d%n", status));
        sb.append(String.format("│ Duration  : %d ms%n", duration));

        if (!requestBody.isBlank()) {
            sb.append(String.format("│ Req Body  : %s%n", truncate(requestBody, MAX_BODY_LOG_SIZE)));
        }
        if (!responseBody.isBlank()) {
            sb.append(String.format("│ Res Body  : %s%n", truncate(responseBody, MAX_BODY_LOG_SIZE)));
        }

        sb.append("└─────────────────────────────────────────────────────────");
        return sb.toString();
    }

    private String getRequestBody(ContentCachingRequestWrapper request) {
        if (shouldSkipBody(request.getRequestURI())) return "";
        byte[] content = request.getContentAsByteArray();
        if (content.length == 0) return "";
        return new String(content, StandardCharsets.UTF_8).trim();
    }

    private String getResponseBody(ContentCachingResponseWrapper response) {
        byte[] content = response.getContentAsByteArray();
        if (content.length == 0) return "";
        String contentType = response.getContentType();
        // Only log text/JSON responses
        if (contentType != null && (contentType.contains("application/json") || contentType.contains("text/"))) {
            return new String(content, StandardCharsets.UTF_8).trim();
        }
        return "[binary / non-text response]";
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // X-Forwarded-For may contain comma-separated list; take the first
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip != null ? ip : "unknown";
    }

    private boolean shouldSkipBody(String uri) {
        for (String skip : SKIP_BODY_PATHS) {
            if (uri.startsWith(skip)) return true;
        }
        return false;
    }

    private String truncate(String value, int maxLen) {
        if (value == null) return "";
        return value.length() <= maxLen ? value : value.substring(0, maxLen) + "... [truncated]";
    }
}
