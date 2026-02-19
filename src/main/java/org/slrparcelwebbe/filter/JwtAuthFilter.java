package org.slrparcelwebbe.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import org.slf4j.MDC;
import org.slrparcelwebbe.service.AuthUserDetailsService;
import org.slrparcelwebbe.entities.User;
import org.slrparcelwebbe.enums.UserStatus;
import org.slrparcelwebbe.exceptions.UserDisabledException;
import org.slrparcelwebbe.models.response.DefaultResponse;
import org.slrparcelwebbe.repository.UserRepository;
import org.slrparcelwebbe.utils.AppConstants;
import org.slrparcelwebbe.utils.JWTUtility;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final AuthUserDetailsService authUserDetailsService;
    private final JWTUtility jwtUtility;
    private final UserRepository userRepository;

    public static final String MDC_UID_KEY = "uid";
    private static final Logger LOGGER = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);

    public JwtAuthFilter(AuthUserDetailsService authUserDetailsService, JWTUtility jwtUtility,
                         UserRepository userRepository) {
        this.authUserDetailsService = authUserDetailsService;
        this.jwtUtility = jwtUtility;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain) throws IOException {

        try {
            String authorization = request.getHeader("Authorization");
            String token = null;
            String userName = null;

            if (null != authorization && authorization.startsWith("Bearer ")) {
                token = authorization.substring(7);
                userName = jwtUtility.getUsernameFromToken(token);
            }

            if (userName != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                UserDetails userDetails = authUserDetailsService.loadUserByUsername(userName);
                if (Boolean.TRUE.equals(jwtUtility.validateToken(token, userDetails))) {
                    UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

                    usernamePasswordAuthenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    List<User> userList = userRepository.findAllByUsername(userName);

                    if (userList.size() == 1) {
                        User user = userList.getFirst();
                        if (user.getUserStatus().equals(UserStatus.DISABLED.name())) {
                            throw new UserDisabledException("User Disabled");
                        }
                    }
                }


            }

            filterChain.doFilter(request, response);
        } catch (UserDisabledException userDisabledException) {
            LOGGER.log(Level.WARNING, () -> "User disabled -> " + userDisabledException.getMessage());
            HashMap<String, Object> data = new HashMap<>();
            data.put("code", AppConstants.DISABLED_USER_CODE);
            data.put("hotline", "");
            data.put("disabled_reason", userDisabledException.getMessage());
            DefaultResponse defaultResponse = new DefaultResponse(400, "Oops!", "Seems like you are not an active user anymore. Please call us to re-activate", data);

            PrintWriter writer = response.getWriter();
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writer.print(convertObjectToJson(defaultResponse));

        } catch (JwtException exception) {
            LOGGER.log(Level.SEVERE, "JWT Expired...Session timed out");
            DefaultResponse defaultResponse = new DefaultResponse(401, "Failed", "Session timed out");
            PrintWriter writer = response.getWriter();
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            writer.print(convertObjectToJson(defaultResponse));
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, e, () -> "Exception: " + e.getMessage());
        } finally {
            MDC.remove(MDC_UID_KEY);
        }
    }

    public String convertObjectToJson(Object object) throws JsonProcessingException {
        if (object == null) {
            return null;
        }
        ObjectMapper mapper = new ObjectMapper();
        return mapper.writeValueAsString(object);
    }
}
