package org.slr.TrainParcelAdvisorSL.service.impl;

import lombok.AllArgsConstructor;
import org.slr.TrainParcelAdvisorSL.entities.User;
import org.slr.TrainParcelAdvisorSL.enums.UserRole;
import org.slr.TrainParcelAdvisorSL.enums.UserStatus;
import org.slr.TrainParcelAdvisorSL.models.request.admin.ChangeUserStatusRequest;
import org.slr.TrainParcelAdvisorSL.models.request.login.UserLoginCredentialsRequest;
import org.slr.TrainParcelAdvisorSL.models.request.signup.SignUpRequest;
import org.slr.TrainParcelAdvisorSL.models.response.DefaultResponse;
import org.slr.TrainParcelAdvisorSL.models.response.admin.DashboardStatsResponse;
import org.slr.TrainParcelAdvisorSL.models.response.admin.UserListResponse;
import org.slr.TrainParcelAdvisorSL.models.response.login.LoginResponseDto;
import org.slr.TrainParcelAdvisorSL.repository.*;
import org.slr.TrainParcelAdvisorSL.service.CustomObjectMapper;
import org.slr.TrainParcelAdvisorSL.service.UserService;
import org.slr.TrainParcelAdvisorSL.utils.JWTUtility;
import org.slr.TrainParcelAdvisorSL.utils.LogConstantsUtil;
import org.slr.TrainParcelAdvisorSL.utils.MessageConstantsUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.logging.Level;
import java.util.logging.Logger;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final DestinationRepository destinationRepository;
    private final TrainRepository trainRepository;
    private final ParcelRepository parcelRepository;
    private final JWTUtility jwtUtility;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final CustomObjectMapper customObjectMapper;
    private static final Logger LOGGER = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);

    @Override
    public DefaultResponse login(UserLoginCredentialsRequest request) {
        try {
            User user = userRepository.findByUsername(request.getUsername());
            if (user == null) {
                return DefaultResponse.error(MessageConstantsUtil.INVALID_CREDENTIALS);
            }

            if (UserStatus.PENDING.getUserStat().equals(user.getUserStatus())) {
                return DefaultResponse.error(MessageConstantsUtil.USER_STATUS_PENDING);
            }

            if (UserStatus.DISABLED.getUserStat().equals(user.getUserStatus())) {
                return DefaultResponse.error(MessageConstantsUtil.USER_STATUS_DISABLED);
            }

            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());

            Map<String, Object> claims = Map.of(
                    "role", user.getRole() != null ? user.getRole().name() : "",
                    "station", user.getStation() != null ? user.getStation() : ""
            );

            String token = jwtUtility.generateToken(userDetails, claims);
            String refreshToken = jwtUtility.generateRefreshToken(userDetails);

            user.setFailedLoginAttempts(0);
            userRepository.save(user);

            LoginResponseDto loginResponse = customObjectMapper.loginResponseDto(
                    token, refreshToken, user.getUsername(), user.getEmail(),
                    user.getMobileNumber(), user.getRole(), user.getStation());

            return DefaultResponse.success(MessageConstantsUtil.LOGIN_SUCCESSFUL, loginResponse);
        } catch (BadCredentialsException e) {
            try {
                User user = userRepository.findByUsername(request.getUsername());
                if (user != null) {
                    user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
                    userRepository.save(user);
                }
            } catch (Exception ex) {
                LOGGER.log(Level.WARNING, "Failed to update login attempts: " + ex.getMessage());
            }
            return DefaultResponse.error(MessageConstantsUtil.INVALID_CREDENTIALS);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Login error: " + e.getMessage(), e);
            return DefaultResponse.error(MessageConstantsUtil.INVALID_CREDENTIALS);
        }
    }

    @Override
    @Transactional
    public DefaultResponse signUp(SignUpRequest request) {
        try {
            if (userRepository.existsByUsername(request.getUsername())) {
                return DefaultResponse.error(MessageConstantsUtil.USERNAME_ALREADY_EXISTS);
            }
            if (userRepository.existsByEmail(request.getEmail())) {
                return DefaultResponse.error(MessageConstantsUtil.EMAIL_ALREADY_EXISTS);
            }
            if (userRepository.existsByNic(request.getNic())) {
                return DefaultResponse.error(MessageConstantsUtil.NIC_ALREADY_EXISTS);
            }
            if (userRepository.existsByMobileNumber(request.getMobileNumber())) {
                return DefaultResponse.error(MessageConstantsUtil.MOBILE_ALREADY_EXISTS);
            }

            User user = new User();
            user.setUsername(request.getUsername());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setEmail(request.getEmail());
            user.setFullName(request.getFullName());
            user.setNic(request.getNic());
            user.setMobileNumber(request.getMobileNumber());
            user.setUserStatus(UserStatus.PENDING.getUserStat());
            user.setStation(request.getStation());
            user.setFailedLoginAttempts(0);

            UserRole roleEnum = UserRole.valueOf(request.getRole().toUpperCase());
            user.setRole(roleEnum);
            List<String> roles = new ArrayList<>();
            roles.add(roleEnum.getRole());
            user.setRoles(roles);

            userRepository.save(user);
            return DefaultResponse.success(MessageConstantsUtil.SIGN_UP_SUCCESSFUL);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "SignUp error: " + e.getMessage(), e);
            return DefaultResponse.error("Registration failed. Please try again.");
        }
    }

    @Override
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    public DashboardStatsResponse getDashboardStats() {
        return DashboardStatsResponse.builder()
                .totalUsers(userRepository.count())
                .activeUsers(userRepository.countByUserStatus(UserStatus.ACTIVE.getUserStat()))
                .totalParcels(parcelRepository.count())
                .totalStations(destinationRepository.count())
                .activeStations(destinationRepository.countByActive(true))
                .totalTrains(trainRepository.count())
                .activeTrains(trainRepository.countByActive(true))
                .build();
    }

    @Override
    public List<UserListResponse> getUserList() {
        return userRepository.findAll().stream()
                .map(user -> UserListResponse.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .fullName(user.getFullName())
                        .nic(user.getNic())
                        .mobileNumber(user.getMobileNumber())
                        .role(user.getRole() != null ? user.getRole().name() : "")
                        .status(user.getUserStatus())
                        .station(user.getStation())
                        .createdDateTime(user.getCreatedDateTime())
                        .updatedDateTime(user.getUpdatedDateTime())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DefaultResponse changeUserStatus(ChangeUserStatusRequest request) {
        return userRepository.findById(request.getUserId())
                .map(user -> {
                    user.setUserStatus(request.getStatus());
                    userRepository.save(user);
                    return DefaultResponse.success("User status updated successfully");
                })
                .orElse(DefaultResponse.error("User not found"));
    }
}
