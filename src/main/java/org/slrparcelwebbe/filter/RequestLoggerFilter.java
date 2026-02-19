package org.slrparcelwebbe.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.*;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import org.apache.commons.io.output.TeeOutputStream;
import org.json.JSONObject;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.*;
import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.HashMap;
import java.util.Locale;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class RequestLoggerFilter extends OncePerRequestFilter {
    private static final Logger logWriter = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);
    private final ObjectMapper objectMapper;


    public RequestLoggerFilter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain) {

        Instant start = Instant.now();
        final String requestId = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        MDC.put("req-id", requestId);
        try {
            if (skipRequestLogging(request)) {
                filterChain.doFilter(request, response);
                return;
            }

            BufferedRequestWrapper bufferedRequest = new BufferedRequestWrapper(request);


            BufferedResponseWrapper bufferedResponse = new BufferedResponseWrapper(response);
            String remoteAddress = request.getHeader("X-Forwarded-For");

            HashMap<String, Object> requestLogMessage = new HashMap<>();
            requestLogMessage.put("HTTP METHOD", request.getMethod());
            requestLogMessage.put("PATH", request.getServletPath());
            requestLogMessage.put("REMOTE ADDRESS", StringUtils.hasLength(remoteAddress) ? remoteAddress.split(",")[0].trim() : request.getRemoteAddr());


            logRequestBody(bufferedRequest, requestLogMessage, request);

            logWriter.log(Level.INFO, "Request: {0}", objectMapper.writeValueAsString(requestLogMessage));

            filterChain.doFilter(bufferedRequest, bufferedResponse);

            JSONObject responseObject = new JSONObject(bufferedResponse.getContent());

            //skip logging data object
            boolean allowSkippingResponse = shouldSkipResponseLogging(request);
            if (allowSkippingResponse && request.getMethod().equals("POST")) {
                responseObject.put("data", "Data length - " + responseObject.get("data").toString().length());
            }

            logWriter.log(Level.INFO, "Response: {0}", objectMapper.writeValueAsString(responseObject.toMap()));

        } catch (Exception e) {
            logWriter.log(Level.SEVERE, e,e::getMessage);
        } finally {
            Instant finish = Instant.now();
            long time = Duration.between(start, finish).toMillis();
            logWriter.log(Level.INFO, () -> "Time spent to respond: " + time + " ms");
            MDC.remove("req-id");
        }
    }

    private void logRequestBody(BufferedRequestWrapper bufferedRequest, HashMap<String, Object> requestLogMessage, HttpServletRequest request) {
        try {
            // Skip body logging for OPTIONS requests
            if ("OPTIONS".equals(request.getMethod())) {
                return;
            }

            String body = bufferedRequest.getRequestBody();
            if (body != null && !body.trim().isEmpty()) {
                JSONObject requestDataObject = new JSONObject(body);
                requestLogMessage.put("REQUEST BODY", requestDataObject.toMap());
            }
        } catch (Exception e) {
            if (!request.getMethod().equals("GET") && !request.getMethod().equals("OPTIONS")) {
                logWriter.log(Level.INFO, "REQUEST BODY: Not a valid JSON string");
            }
        }
    }


    private boolean skipRequestLogging(HttpServletRequest httpServletRequest) {
        //Add request path if you want to bypass writing the request body to log
        String[] regs = {
                "/api/resource/(.*?)"
        };
        Matcher matcher;
        for (String pathExpr : regs) {
            matcher = Pattern.compile(pathExpr).matcher(httpServletRequest.getServletPath());
            if (matcher.find()) {
                logWriter.log(Level.INFO, () -> "Request: PATH: " + httpServletRequest.getServletPath());
                return true;
            }
        }
        return false;
    }

    private boolean shouldSkipResponseLogging(HttpServletRequest httpServletRequest) {
        //Add request path if you want to bypass writing the response body to log
        String[] regs = {
                "/api/config/check-update",
                "/forgot-password/get-security-question",
        };
        Matcher matcher;
        for (String pathExpr : regs) {
            matcher = Pattern.compile(pathExpr).matcher(httpServletRequest.getServletPath());
            if (matcher.find()) {
                return true;
            }
        }
        return false;
    }


    private static final class BufferedRequestWrapper extends HttpServletRequestWrapper {

        private final byte[] buffer;

        public BufferedRequestWrapper(HttpServletRequest req) throws IOException {
            super(req);
            // Read InputStream and store its content in a buffer.
            InputStream is = req.getInputStream();
            final ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[1024];
            int read;
            while ((read = is.read(buf)) > 0) {
                baos.write(buf, 0, read);
            }
            this.buffer = baos.toByteArray();
        }

        @Override
        public ServletInputStream getInputStream() {
            return new BufferedServletInputStream(new ByteArrayInputStream(this.buffer));
        }

        String getRequestBody() throws IOException {
            BufferedReader reader = new BufferedReader(new InputStreamReader(this.getInputStream()));
            String line;
            StringBuilder inputBuffer = new StringBuilder();
            do {
                line = reader.readLine();
                if (null != line) {
                    inputBuffer.append(line.trim());
                }
            } while (line != null);
            reader.close();
            return inputBuffer.toString().trim();
        }
    }

    private static final class BufferedServletInputStream extends ServletInputStream {

        private final ByteArrayInputStream bais;

        public BufferedServletInputStream(ByteArrayInputStream bais) {
            this.bais = bais;
        }

        @Override
        public int available() {
            return this.bais.available();
        }

        @Override
        public int read() {
            return this.bais.read();
        }

        @Override
        public int read(byte @NonNull [] buf, int off, int len) {
            return this.bais.read(buf, off, len);
        }

        @Override
        public boolean isFinished() {
            return false;
        }

        @Override
        public boolean isReady() {
            return true;
        }

        @Override
        public void setReadListener(ReadListener readListener) {
            //Later use
        }
    }

    public static class TeeServletOutputStream extends ServletOutputStream {

        private final TeeOutputStream targetStream;

        public TeeServletOutputStream(OutputStream one, OutputStream two) {
            targetStream = new TeeOutputStream(one, two);
        }

        @Override
        public void write(int arg0) throws IOException {
            this.targetStream.write(arg0);
        }

        @Override
        public void flush() throws IOException {
            super.flush();
            this.targetStream.flush();
        }

        @Override
        public void close() throws IOException {
            super.close();
            this.targetStream.close();
        }

        @Override
        public boolean isReady() {
            return false;
        }

        @Override
        public void setWriteListener(WriteListener writeListener) {
            //Later use
        }
    }

    public static class BufferedResponseWrapper implements HttpServletResponse {

        HttpServletResponse original;
        TeeServletOutputStream tee;
        ByteArrayOutputStream bos;

        public BufferedResponseWrapper(HttpServletResponse response) {
            original = response;
            bos = new ByteArrayOutputStream();
        }

        public String getContent() {
            if (bos == null) {
                return "";
            }
            return bos.toString();
        }

        public PrintWriter getWriter() throws IOException {
            return original.getWriter();
        }

        public ServletOutputStream getOutputStream() throws IOException {
            if (tee == null) {
                tee = new TeeServletOutputStream(original.getOutputStream(), bos);
            }
            return tee;
        }

        @Override
        public String getCharacterEncoding() {
            return original.getCharacterEncoding();
        }

        @Override
        public void setCharacterEncoding(String charset) {
            original.setCharacterEncoding(charset);
        }

        @Override
        public String getContentType() {
            return original.getContentType();
        }

        @Override
        public void setContentType(String type) {
            original.setContentType(type);
        }

        @Override
        public void setContentLength(int len) {
            original.setContentLength(len);
        }

        @Override
        public void setContentLengthLong(long l) {
            original.setContentLengthLong(l);
        }

        @Override
        public int getBufferSize() {
            return original.getBufferSize();
        }

        @Override
        public void setBufferSize(int size) {
            original.setBufferSize(size);
        }

        @Override
        public void flushBuffer() throws IOException {
            tee.flush();
        }

        @Override
        public void resetBuffer() {
            original.resetBuffer();
        }

        @Override
        public boolean isCommitted() {
            return original.isCommitted();
        }

        @Override
        public void reset() {
            original.reset();
        }

        @Override
        public Locale getLocale() {
            return original.getLocale();
        }

        @Override
        public void setLocale(Locale loc) {
            original.setLocale(loc);
        }

        @Override
        public void addCookie(Cookie cookie) {
            original.addCookie(cookie);
        }

        @Override
        public boolean containsHeader(String name) {
            return original.containsHeader(name);
        }

        @Override
        public String encodeURL(String url) {
            return original.encodeURL(url);
        }

        @Override
        public String encodeRedirectURL(String url) {
            return original.encodeRedirectURL(url);
        }


        @Override
        public void sendError(int sc, String msg) throws IOException {
            original.sendError(sc, msg);
        }

        @Override
        public void sendError(int sc) throws IOException {
            original.sendError(sc);
        }

        @Override
        public void sendRedirect(String location) throws IOException {
            original.sendRedirect(location);
        }

        @Override
        public void setDateHeader(String name, long date) {
            original.setDateHeader(name, date);
        }

        @Override
        public void addDateHeader(String name, long date) {
            original.addDateHeader(name, date);
        }

        @Override
        public void setHeader(String name, String value) {
            original.setHeader(name, value);
        }

        @Override
        public void addHeader(String name, String value) {
            original.addHeader(name, value);
        }

        @Override
        public void setIntHeader(String name, int value) {
            original.setIntHeader(name, value);
        }

        @Override
        public void addIntHeader(String name, int value) {
            original.addIntHeader(name, value);
        }


        @Override
        public String getHeader(String arg0) {
            return original.getHeader(arg0);
        }

        @Override
        public Collection<String> getHeaderNames() {
            return original.getHeaderNames();
        }

        @Override
        public Collection<String> getHeaders(String arg0) {
            return original.getHeaders(arg0);
        }

        @Override
        public int getStatus() {
            return original.getStatus();
        }

        @Override
        public void setStatus(int sc) {
            original.setStatus(sc);
        }
    }
}
