package org.slr.TrainParcelAdvisorSL.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slr.TrainParcelAdvisorSL.entities.User;
import org.slr.TrainParcelAdvisorSL.enums.UserRole;
import org.slr.TrainParcelAdvisorSL.enums.UserStatus;
import org.slr.TrainParcelAdvisorSL.models.request.admin.ChangeUserStatusRequest;
import org.slr.TrainParcelAdvisorSL.models.request.login.UserLoginCredentialsRequest;
import org.slr.TrainParcelAdvisorSL.models.request.signup.SignUpRequest;
import org.slr.TrainParcelAdvisorSL.models.response.DefaultResponse;
import org.slr.TrainParcelAdvisorSL.models.response.admin.UserListResponse;
import org.slr.TrainParcelAdvisorSL.repository.*;
import org.slr.TrainParcelAdvisorSL.service.CustomObjectMapper;
import org.slr.TrainParcelAdvisorSL.service.impl.UserServiceImpl;
import org.slr.TrainParcelAdvisorSL.utils.JWTUtility;
import org.slr.TrainParcelAdvisorSL.utils.MessageConstantsUtil;
import org.slr.TrainParcelAdvisorSL.utils.ResponseUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Unit Tests")
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private DestinationRepository destinationRepository;
    @Mock private TrainRepository trainRepository;
    @Mock private ParcelRepository parcelRepository;
    @Mock private JWTUtility jwtUtility;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private UserDetailsService userDetailsService;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private CustomObjectMapper customObjectMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private User activeUser;

    @BeforeEach
    void setUp() {
        activeUser = User.builder()
                .id(1L)
                .username("admin")
                .email("admin@test.com")
                .fullName("Admin User")
                .nic("123456789V")
                .mobileNumber("0771234567")
                .password("encoded_password")
                .userStatus(UserStatus.ACTIVE.getUserStat())
                .role(UserRole.ADMIN)
                .failedLoginAttempts(0)
                .build();
    }

    // ───────────────────────────── login ────────────────────────────

    @Nested
    @DisplayName("login")
    class Login {

        @Test
        @DisplayName("Should return success response for valid credentials")
        void shouldLoginSuccessfully() {
            UserLoginCredentialsRequest request = new UserLoginCredentialsRequest("admin", "password");

            when(userRepository.findByUsername("admin")).thenReturn(activeUser);
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(null);
            UserDetails mockDetails = mock(UserDetails.class);
            when(userDetailsService.loadUserByUsername("admin")).thenReturn(mockDetails);
            when(jwtUtility.generateToken(any(UserDetails.class), anyMap())).thenReturn("jwt-token");
            when(jwtUtility.generateRefreshToken(any(UserDetails.class))).thenReturn("refresh-token");
            when(userRepository.save(any(User.class))).thenReturn(activeUser);
            when(customObjectMapper.loginResponseDto(anyString(), anyString(), anyString(), anyString(),
                    anyString(), any(UserRole.class), anyString())).thenReturn(null);

            DefaultResponse response = userService.login(request);

            assertThat(response.getStatusCode()).isEqualTo(ResponseUtil.SUCCESS_CODE);
            assertThat(response.getMessage()).isEqualTo(MessageConstantsUtil.LOGIN_SUCCESSFUL);
        }

        @Test
        @DisplayName("Should return error when user not found")
        void shouldReturnErrorWhenUserNotFound() {
            UserLoginCredentialsRequest request = new UserLoginCredentialsRequest("unknown", "password");
            when(userRepository.findByUsername("unknown")).thenReturn(null);

            DefaultResponse response = userService.login(request);

            assertThat(response.getStatusCode()).isEqualTo(ResponseUtil.FAILED_CODE);
            assertThat(response.getMessage()).isEqualTo(MessageConstantsUtil.INVALID_CREDENTIALS);
        }

        @Test
        @DisplayName("Should return error when user status is PENDING")
        void shouldReturnErrorWhenUserIsPending() {
            activeUser.setUserStatus(UserStatus.PENDING.getUserStat());
            UserLoginCredentialsRequest request = new UserLoginCredentialsRequest("admin", "password");
            when(userRepository.findByUsername("admin")).thenReturn(activeUser);

            DefaultResponse response = userService.login(request);

            assertThat(response.getStatusCode()).isEqualTo(ResponseUtil.FAILED_CODE);
            assertThat(response.getMessage()).isEqualTo(MessageConstantsUtil.USER_STATUS_PENDING);
        }

        @Test
        @DisplayName("Should return error when user status is DISABLED")
        void shouldReturnErrorWhenUserIsDisabled() {
            activeUser.setUserStatus(UserStatus.DISABLED.getUserStat());
            UserLoginCredentialsRequest request = new UserLoginCredentialsRequest("admin", "password");
            when(userRepository.findByUsername("admin")).thenReturn(activeUser);

            DefaultResponse response = userService.login(request);

            assertThat(response.getStatusCode()).isEqualTo(ResponseUtil.FAILED_CODE);
            assertThat(response.getMessage()).isEqualTo(MessageConstantsUtil.USER_STATUS_DISABLED);
        }

        @Test
        @DisplayName("Should increment failed attempts on BadCredentialsException")
        void shouldIncrementFailedAttemptsOnBadCredentials() {
            UserLoginCredentialsRequest request = new UserLoginCredentialsRequest("admin", "wrongpassword");
            when(userRepository.findByUsername("admin")).thenReturn(activeUser);
            doThrow(new BadCredentialsException("Bad credentials"))
                    .when(authenticationManager).authenticate(any());
            when(userRepository.save(any(User.class))).thenReturn(activeUser);

            DefaultResponse response = userService.login(request);

            assertThat(response.getStatusCode()).isEqualTo(ResponseUtil.FAILED_CODE);
            assertThat(response.getMessage()).isEqualTo(MessageConstantsUtil.INVALID_CREDENTIALS);
            assertThat(activeUser.getFailedLoginAttempts()).isEqualTo(1);
        }
    }

    // ──────────────────────────── signUp ────────────────────────────

    @Nested
    @DisplayName("signUp")
    class SignUp {

        private SignUpRequest validRequest;

        @BeforeEach
        void setUp() {
            validRequest = new SignUpRequest("newuser", "password", "new@test.com",
                    "New User", "987654321V", "0771111111", "STATION_MASTER", "CMB");
        }

        @Test
        @DisplayName("Should register user successfully")
        void shouldRegisterUserSuccessfully() {
            when(userRepository.existsByUsername("newuser")).thenReturn(false);
            when(userRepository.existsByEmail("new@test.com")).thenReturn(false);
            when(userRepository.existsByNic("987654321V")).thenReturn(false);
            when(userRepository.existsByMobileNumber("0771111111")).thenReturn(false);
            when(passwordEncoder.encode("password")).thenReturn("encoded");
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

            DefaultResponse response = userService.signUp(validRequest);

            assertThat(response.getStatusCode()).isEqualTo(ResponseUtil.SUCCESS_CODE);
            assertThat(response.getMessage()).isEqualTo(MessageConstantsUtil.SIGN_UP_SUCCESSFUL);
        }

        @Test
        @DisplayName("Should return error when username already exists")
        void shouldReturnErrorWhenUsernameExists() {
            when(userRepository.existsByUsername("newuser")).thenReturn(true);

            DefaultResponse response = userService.signUp(validRequest);

            assertThat(response.getStatusCode()).isEqualTo(ResponseUtil.FAILED_CODE);
            assertThat(response.getMessage()).isEqualTo(MessageConstantsUtil.USERNAME_ALREADY_EXISTS);
        }

        @Test
        @DisplayName("Should return error when email already exists")
        void shouldReturnErrorWhenEmailExists() {
            when(userRepository.existsByUsername("newuser")).thenReturn(false);
            when(userRepository.existsByEmail("new@test.com")).thenReturn(true);

            DefaultResponse response = userService.signUp(validRequest);

            assertThat(response.getStatusCode()).isEqualTo(ResponseUtil.FAILED_CODE);
            assertThat(response.getMessage()).isEqualTo(MessageConstantsUtil.EMAIL_ALREADY_EXISTS);
        }

        @Test
        @DisplayName("Should return error when NIC already exists")
        void shouldReturnErrorWhenNicExists() {
            when(userRepository.existsByUsername("newuser")).thenReturn(false);
            when(userRepository.existsByEmail("new@test.com")).thenReturn(false);
            when(userRepository.existsByNic("987654321V")).thenReturn(true);

            DefaultResponse response = userService.signUp(validRequest);

            assertThat(response.getStatusCode()).isEqualTo(ResponseUtil.FAILED_CODE);
            assertThat(response.getMessage()).isEqualTo(MessageConstantsUtil.NIC_ALREADY_EXISTS);
        }

        @Test
        @DisplayName("Should return error when mobile already exists")
        void shouldReturnErrorWhenMobileExists() {
            when(userRepository.existsByUsername("newuser")).thenReturn(false);
            when(userRepository.existsByEmail("new@test.com")).thenReturn(false);
            when(userRepository.existsByNic("987654321V")).thenReturn(false);
            when(userRepository.existsByMobileNumber("0771111111")).thenReturn(true);

            DefaultResponse response = userService.signUp(validRequest);

            assertThat(response.getStatusCode()).isEqualTo(ResponseUtil.FAILED_CODE);
            assertThat(response.getMessage()).isEqualTo(MessageConstantsUtil.MOBILE_ALREADY_EXISTS);
        }
    }

    // ─────────────────────── changeUserStatus ───────────────────────

    @Nested
    @DisplayName("changeUserStatus")
    class ChangeUserStatus {

        @Test
        @DisplayName("Should change user status successfully")
        void shouldChangeStatusSuccessfully() {
            ChangeUserStatusRequest request = new ChangeUserStatusRequest(1L, "DISABLED");
            when(userRepository.findById(1L)).thenReturn(Optional.of(activeUser));
            when(userRepository.save(any(User.class))).thenReturn(activeUser);

            DefaultResponse response = userService.changeUserStatus(request);

            assertThat(response.getStatusCode()).isEqualTo(ResponseUtil.SUCCESS_CODE);
            assertThat(activeUser.getUserStatus()).isEqualTo("DISABLED");
        }

        @Test
        @DisplayName("Should return error when user not found")
        void shouldReturnErrorWhenUserNotFound() {
            ChangeUserStatusRequest request = new ChangeUserStatusRequest(999L, "DISABLED");
            when(userRepository.findById(999L)).thenReturn(Optional.empty());

            DefaultResponse response = userService.changeUserStatus(request);

            assertThat(response.getStatusCode()).isEqualTo(ResponseUtil.FAILED_CODE);
        }
    }

    // ────────────────────────── getUserList ─────────────────────────

    @Nested
    @DisplayName("getUserList")
    class GetUserList {

        @Test
        @DisplayName("Should return list of all users")
        void shouldReturnUserList() {
            when(userRepository.findAll()).thenReturn(List.of(activeUser));

            List<UserListResponse> result = userService.getUserList();

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getUsername()).isEqualTo("admin");
        }

        @Test
        @DisplayName("Should return empty list when no users exist")
        void shouldReturnEmptyList() {
            when(userRepository.findAll()).thenReturn(List.of());

            List<UserListResponse> result = userService.getUserList();

            assertThat(result).isEmpty();
        }
    }
}

