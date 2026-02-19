package org.slrparcelwebbe.service.impl;

import org.slrparcelwebbe.entities.User;
import org.slrparcelwebbe.enums.UserRole;
import org.slrparcelwebbe.enums.UserStatus;
import org.slrparcelwebbe.exceptions.ApiBadRequestException;
import org.slrparcelwebbe.models.request.Login.UserLoginCredentialsRequest;
import org.slrparcelwebbe.models.request.SignUp.SignUpRequest;
import org.slrparcelwebbe.models.request.admin.ChangeUserStatusRequest;
import org.slrparcelwebbe.models.response.DefaultResponse;
import org.slrparcelwebbe.models.response.admin.DashboardStatsResponse;
import org.slrparcelwebbe.models.response.admin.UserListResponse;
import org.slrparcelwebbe.models.response.login.LoginResponseDto;
import org.slrparcelwebbe.repository.DestinationRepository;
import org.slrparcelwebbe.repository.TrainRepository;
import org.slrparcelwebbe.repository.UserRepository;
import org.slrparcelwebbe.service.AuthUserDetailsService;
import org.slrparcelwebbe.service.CustomObjectMapper;
import org.slrparcelwebbe.service.UserService;
import org.slrparcelwebbe.utils.JWTUtility;
import org.slrparcelwebbe.utils.LogConstantsUtil;
import org.slrparcelwebbe.utils.MessageConstantsUtil;
import org.slrparcelwebbe.utils.ResponseUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final AuthUserDetailsService authUserDetailsService;
    private final JWTUtility jwtUtility;
    private final CustomObjectMapper customObjectMapper;
    private final PasswordEncoder passwordEncoder;
    private final DestinationRepository destinationRepository;
    private final TrainRepository trainRepository;

    private static final Logger LOGGER = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);

    public UserServiceImpl(
            UserRepository userRepository,
            AuthenticationManager authenticationManager,
            AuthUserDetailsService authUserDetailsService,
            JWTUtility jwtUtility,
            CustomObjectMapper customObjectMapper,
            PasswordEncoder passwordEncoder,
            DestinationRepository destinationRepository,
            TrainRepository trainRepository) {
        this.userRepository = userRepository;
        this.authenticationManager = authenticationManager;
        this.authUserDetailsService = authUserDetailsService;
        this.jwtUtility = jwtUtility;
        this.customObjectMapper = customObjectMapper;
        this.passwordEncoder = passwordEncoder;
        this.destinationRepository = destinationRepository;
        this.trainRepository = trainRepository;
    }

    @Override
    public DefaultResponse login(UserLoginCredentialsRequest userLoginCredentialsRequest) {
        try {
            final String username = userLoginCredentialsRequest.getUsername();
            final String password = userLoginCredentialsRequest.getPassword();

            User user = userRepository.findByUsername(username);

            if (user == null) {
                LOGGER.log(Level.SEVERE, LogConstantsUtil.INVALID_USERNAME + username);
                return createErrorResponse(ResponseUtil.FAILED_CODE, MessageConstantsUtil.INVALID_USERNAME);
            }

            // Check if user is a customer
            if (user.getRole() == UserRole.CUSTOMER) {
                LOGGER.log(Level.SEVERE, "Customer login attempt: " + username);
                return createErrorResponse(ResponseUtil.FAILED_CODE, "Customer login is not allowed");
            }

            if (!isValidUserStatus(user)) {
                return handleInvalidUserStatus(user, username);
            }

            return authenticateAndLogUser(username, password, user);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, LogConstantsUtil.EXCEPTION_ERROR + e.getMessage());
            return createErrorResponse(ResponseUtil.INTERNAL_SERVER_ERROR_CODE, ResponseUtil.INTERNAL_SERVER_ERROR);
        }
    }

    private boolean isValidUserStatus(User user) {
        return !UserStatus.PENDING.getUserStat().equals(user.getUserStatus())
                && !UserStatus.DISABLED.getUserStat().equals(user.getUserStatus());
    }

    private DefaultResponse handleInvalidUserStatus(User user, String username) {
        if (UserStatus.PENDING.getUserStat().equals(user.getUserStatus())) {
            LOGGER.log(Level.SEVERE, LogConstantsUtil.PENDING_USER + username);
            return createErrorResponse(ResponseUtil.FAILED_CODE, MessageConstantsUtil.USER_STATUS_PENDING);
        } else if (UserStatus.DISABLED.getUserStat().equals(user.getUserStatus())) {
            LOGGER.log(Level.SEVERE, LogConstantsUtil.DISABLED_USER + username);
            return createErrorResponse(ResponseUtil.FAILED_CODE, MessageConstantsUtil.USER_STATUS_DISABLED);
        }
        return null;
    }

    private DefaultResponse authenticateAndLogUser(String username, String password, User user) {
        LocalDateTime currentTime = LocalDateTime.now();
        LocalDateTime resetTime = user.getUpdatedDateTime().plusMinutes(5);

        try {
            if (currentTime.isAfter(resetTime)) {
                user.setLoginAttempts(0);
            }

            if (user.getLoginAttempts() < 3) {
                authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
            } else {
                return handleExcessiveLoginAttempts(user, currentTime, resetTime);
            }
        } catch (BadCredentialsException e) {
            LOGGER.log(Level.SEVERE, e.getMessage());
            return handleInvalidCredentials(user);
        }

        return handleSuccessfulLogin(user, username);
    }

    private DefaultResponse handleExcessiveLoginAttempts(User user, LocalDateTime currentTime, LocalDateTime resetTime) {
        Duration duration = Duration.between(currentTime, resetTime);
        long remainingMinutes = Math.abs(duration.toMinutes());
        long remainingSeconds = Math.abs(duration.getSeconds());

        LOGGER.log(Level.WARNING, LogConstantsUtil.LOGIN_ATTEMPTS_EXCEEDED);

        if (remainingSeconds < 60) {
            return createErrorResponse(ResponseUtil.FAILED_CODE,
                    MessageConstantsUtil.LOGIN_ATTEMPTS_EXCEEDED_PREFIX
                            + remainingSeconds
                            + MessageConstantsUtil.LOGIN_ATTEMPTS_EXCEEDED_SUFFIX_SEC);
        } else {
            return createErrorResponse(ResponseUtil.FAILED_CODE,
                    MessageConstantsUtil.LOGIN_ATTEMPTS_EXCEEDED_PREFIX
                            + remainingMinutes
                            + MessageConstantsUtil.LOGIN_ATTEMPTS_EXCEEDED_SUFFIX_MIN);
        }
    }

    private DefaultResponse handleInvalidCredentials(User user) {
        user.setLoginAttempts(user.getLoginAttempts() + 1);
        userRepository.save(user);

        LOGGER.log(Level.SEVERE, LogConstantsUtil.INVALID_USERNAME_PASSWORD);
        return createErrorResponse(ResponseUtil.FAILED_CODE, MessageConstantsUtil.INVALID_CREDENTIALS);
    }

    private DefaultResponse handleSuccessfulLogin(User user, String username) {
        user.setLoginAttempts(0);
        userRepository.save(user);

        org.springframework.security.core.userdetails.UserDetails userDetails = authUserDetailsService.loadUserByUsername(username);
        String token = jwtUtility.generateToken(userDetails);
        String refreshToken = jwtUtility.generateRefreshToken(userDetails);

        // Get the role from the user entity directly
        UserRole userRole = user.getRole();

        LoginResponseDto loginResponseDto = customObjectMapper.loginResponseDto(
                token, refreshToken, user.getUsername(), user.getEmail(), user.getMobileNumber(), userRole, user.getStation());

        return DefaultResponse.builder()
                .code(ResponseUtil.SUCCESS_CODE)
                .title(ResponseUtil.SUCCESS)
                .message(MessageConstantsUtil.LOGIN_SUCCESSFUL)
                .data(loginResponseDto)
                .build();
    }

    private DefaultResponse createErrorResponse(int code, String message) {
        return DefaultResponse.builder()
                .code(ResponseUtil.FAILED_CODE)
                .title(ResponseUtil.FAILED)
                .message(message)
                .build();
    }

    public DefaultResponse signUp(SignUpRequest signUpRequest) {
        try {
            validateSignUpRequest(signUpRequest);
            String hashedPassword = passwordEncoder.encode(signUpRequest.getPassword());
            User newUser = createNewUser(signUpRequest, hashedPassword);
            userRepository.save(newUser);

            return DefaultResponse.builder()
                    .code(ResponseUtil.SUCCESS_CODE)
                    .title(ResponseUtil.SUCCESS)
                    .message(MessageConstantsUtil.SIGN_UP_SUCCESSFUL)
                    .build();
        } catch (ApiBadRequestException e) {
            LOGGER.log(Level.SEVERE, e.getMessage());
            return DefaultResponse.builder()
                    .code(ResponseUtil.FAILED_CODE)
                    .title(ResponseUtil.FAILED)
                    .message(e.getMessage())
                    .build();
        }
    }

    private void validateSignUpRequest(SignUpRequest signUpRequest) {
        if (userRepository.existsByUsername(signUpRequest.getUsername())) {
            throw new ApiBadRequestException(MessageConstantsUtil.USERNAME_ALREADY_EXISTS);
        }
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            throw new ApiBadRequestException(MessageConstantsUtil.EMAIL_ALREADY_EXISTS);
        }
        if (userRepository.existsByNic(signUpRequest.getNic())) {
            throw new ApiBadRequestException(MessageConstantsUtil.NIC_ALREADY_EXISTS);
        }
        if (userRepository.existsByMobileNumber(signUpRequest.getMobileNumber())) {
            throw new ApiBadRequestException(MessageConstantsUtil.MOBILE_ALREADY_EXISTS);
        }
    }

    private User createNewUser(SignUpRequest signUpRequest, String hashedPassword) {
        // Only allow ADMIN and STATION_MASTER roles during signup
        if (signUpRequest.getRole() == UserRole.CUSTOMER) {
            throw new ApiBadRequestException("Customer registration is not allowed through this endpoint");
        }

        return User.builder()
                .username(signUpRequest.getUsername())
                .fullName(signUpRequest.getFullName())
                .email(signUpRequest.getEmail())
                .password(hashedPassword)
                .nic(signUpRequest.getNic())
                .mobileNumber(signUpRequest.getMobileNumber())
                .station(signUpRequest.getStation())
                .role(signUpRequest.getRole())
                .userStatus(UserStatus.PENDING.getUserStat())
                .build();
    }

    @Override
    public User getUserByUsername(String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new ApiBadRequestException("User not found: " + username);
        }
        return user;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardStatsResponse getDashboardStats() {
        try {
            // Get user statistics
            long totalUsers = userRepository.count();
            long activeUsers = userRepository.countByUserStatus(UserStatus.ACTIVE.getUserStat());
            long pendingUsers = userRepository.countByUserStatus(UserStatus.PENDING.getUserStat());
            long disabledUsers = userRepository.countByUserStatus(UserStatus.DISABLED.getUserStat());

            // Get destination statistics
            long totalDestinations = destinationRepository.count();
            long activeDestinations = destinationRepository.countByActive(true);

            // Get train statistics
            long totalTrains = trainRepository.count();
            long activeTrains = trainRepository.countByActive(true);

            return DashboardStatsResponse.builder()
                    .totalUsers(totalUsers)
                    .activeUsers(activeUsers)
                    .pendingUsers(pendingUsers)
                    .disabledUsers(disabledUsers)
                    .totalDestinations(totalDestinations)
                    .activeDestinations(activeDestinations)
                    .totalTrains(totalTrains)
                    .activeTrains(activeTrains)
                    .build();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error getting dashboard stats: " + e.getMessage(), e);
            throw new RuntimeException("Failed to retrieve dashboard statistics", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserListResponse> getUserList() {
        try {
            List<User> users = userRepository.findAll();
            return users.stream()
                    .map(user -> UserListResponse.builder()
                            .id(user.getId())
                            .username(user.getUsername())
                            .fullName(user.getFullName())
                            .email(user.getEmail())
                            .nic(user.getNic())
                            .mobileNumber(user.getMobileNumber())
                            .station(user.getStation())
                            .role(user.getRole().name())
                            .status(user.getUserStatus())
                            .createdDateTime(user.getCreatedDateTime())
                            .lastModifiedDateTime(user.getUpdatedDateTime())
                            .build())
                    .collect(Collectors.toList());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving user list: " + e.getMessage(), e);
            throw new RuntimeException("Failed to retrieve user list", e);
        }
    }

    @Override
    @Transactional
    public DefaultResponse changeUserStatus(ChangeUserStatusRequest request) {
        try {
            User user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new ApiBadRequestException("User not found with ID: " + request.getUserId()));
            
            // Validate the status
            if (!isValidUserStatus(request.getStatus())) {
                return DefaultResponse.builder()
                        .code(ResponseUtil.FAILED_CODE)
                        .title(ResponseUtil.FAILED)
                        .message("Invalid status: " + request.getStatus())
                        .build();
            }
            
            // Don't allow changing admin status
            if (user.getRole() == UserRole.ADMIN) {
                return DefaultResponse.builder()
                        .code(ResponseUtil.FAILED_CODE)
                        .title(ResponseUtil.FAILED)
                        .message("Cannot change status of admin user")
                        .build();
            }
            
            // Update the user status
            user.setUserStatus(request.getStatus());
            userRepository.save(user);
            
            return DefaultResponse.builder()
                    .code(ResponseUtil.SUCCESS_CODE)
                    .title(ResponseUtil.SUCCESS)
                    .message("User status updated successfully")
                    .build();
        } catch (ApiBadRequestException e) {
            LOGGER.log(Level.SEVERE, "Error changing user status: " + e.getMessage(), e);
            return DefaultResponse.builder()
                    .code(ResponseUtil.FAILED_CODE)
                    .title(ResponseUtil.FAILED)
                    .message(e.getMessage())
                    .build();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error changing user status: " + e.getMessage(), e);
            return DefaultResponse.builder()
                    .code(ResponseUtil.INTERNAL_SERVER_ERROR_CODE)
                    .title(ResponseUtil.INTERNAL_SERVER_ERROR)
                    .message("Failed to update user status")
                    .build();
        }
    }
    
    private boolean isValidUserStatus(String status) {
        try {
            UserStatus.valueOf(status);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}

