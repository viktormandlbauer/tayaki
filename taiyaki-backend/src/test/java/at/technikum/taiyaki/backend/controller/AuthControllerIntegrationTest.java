package at.technikum.taiyaki.backend.controller;

import at.technikum.taiyaki.backend.dto.auth.AuthRequestDto;
import at.technikum.taiyaki.backend.dto.auth.RegisterDto;
import at.technikum.taiyaki.backend.dto.auth.TokenResponseDto;
import at.technikum.taiyaki.backend.exceptions.GlobalRestExceptionHandler;
import at.technikum.taiyaki.backend.exceptions.RegistrationException;
import at.technikum.taiyaki.backend.security.jwt.JwtAuthenticationFilter;
import at.technikum.taiyaki.backend.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalRestExceptionHandler.class)
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    private RegisterDto validRegisterDto;
    private AuthRequestDto validAuthRequestDto;
    private TokenResponseDto tokenResponseDto;

    @BeforeEach
    void setUp() {
        validRegisterDto = new RegisterDto(
                "John",
                "Doe",
                "Mr.",
                "johndoe",
                "SecurePassword123!",
                "john.doe@example.com",
                "123 Main Street",
                "Vienna",
                "1010",
                "Austria"
        );

        validAuthRequestDto = new AuthRequestDto("johndoe", "SecurePassword123!");

        tokenResponseDto = new TokenResponseDto("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.test-token");
    }

    // ==================== POST /api/auth/register ====================

    @Test
    void register_withValidData_shouldReturnTokenAndSuccess() throws Exception {
        when(authService.register(any(RegisterDto.class))).thenReturn(tokenResponseDto);

        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRegisterDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("success")))
                .andExpect(jsonPath("$.token", is(tokenResponseDto.getToken())));

        verify(authService).register(any(RegisterDto.class));
    }

    @Test
    void register_withExistingEmail_shouldReturnError() throws Exception {
        when(authService.register(any(RegisterDto.class)))
                .thenThrow(new RegistrationException("Email already exists"));

        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRegisterDto)))
                .andExpect(status().isConflict());

        verify(authService).register(any(RegisterDto.class));
    }

    @Test
    void register_withExistingUsername_shouldReturnError() throws Exception {
        when(authService.register(any(RegisterDto.class)))
                .thenThrow(new RegistrationException("Username already exists"));

        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRegisterDto)))
                .andExpect(status().isConflict());

        verify(authService).register(any(RegisterDto.class));
    }

    @Test
    void register_withMissingFirstName_shouldReturnBadRequest() throws Exception {
        RegisterDto invalidDto = new RegisterDto(
                "",  // empty firstName
                "Doe",
                "Mr.",
                "johndoe",
                "SecurePassword123!",
                "john.doe@example.com",
                "123 Main Street",
                "Vienna",
                "1010",
                "Austria"
        );

        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest());

        verify(authService, never()).register(any(RegisterDto.class));
    }

    // ==================== POST /api/auth/login ====================

    @Test
    void login_withValidCredentials_shouldReturnTokenAndSuccess() throws Exception {
        when(authService.authenticate(any(AuthRequestDto.class))).thenReturn(tokenResponseDto);

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validAuthRequestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("success")))
                .andExpect(jsonPath("$.token", is(tokenResponseDto.getToken())));

        verify(authService).authenticate(any(AuthRequestDto.class));
    }

    @Test
    void login_withInvalidCredentials_shouldReturnUnauthorized() throws Exception {
        when(authService.authenticate(any(AuthRequestDto.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validAuthRequestDto)))
                .andExpect(status().isUnauthorized());

        verify(authService).authenticate(any(AuthRequestDto.class));
    }

    @Test
    void login_withMissingIdentifier_shouldReturnBadRequest() throws Exception {
        AuthRequestDto invalidDto = new AuthRequestDto("", "SecurePassword123!");

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest());

        verify(authService, never()).authenticate(any(AuthRequestDto.class));
    }

    @Test
    void login_withMissingPassword_shouldReturnBadRequest() throws Exception {
        AuthRequestDto invalidDto = new AuthRequestDto("johndoe", "");

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest());

        verify(authService, never()).authenticate(any(AuthRequestDto.class));
    }

    @Test
    void login_withNullIdentifier_shouldReturnBadRequest() throws Exception {
        String jsonWithNullIdentifier = "{\"identifier\": null, \"password\": \"SecurePassword123!\"}";

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonWithNullIdentifier))
                .andExpect(status().isBadRequest());

        verify(authService, never()).authenticate(any(AuthRequestDto.class));
    }

    @Test
    void login_withNullPassword_shouldReturnBadRequest() throws Exception {
        String jsonWithNullPassword = "{\"identifier\": \"johndoe\", \"password\": null}";

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonWithNullPassword))
                .andExpect(status().isBadRequest());

        verify(authService, never()).authenticate(any(AuthRequestDto.class));
    }

    @Test
    void login_withEmailAsIdentifier_shouldReturnTokenAndSuccess() throws Exception {
        AuthRequestDto emailLoginDto = new AuthRequestDto("john.doe@example.com", "SecurePassword123!");
        when(authService.authenticate(any(AuthRequestDto.class))).thenReturn(tokenResponseDto);

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(emailLoginDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("success")))
                .andExpect(jsonPath("$.token", notNullValue()));

        verify(authService).authenticate(any(AuthRequestDto.class));
    }
}
