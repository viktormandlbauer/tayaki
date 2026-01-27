package at.technikum.taiyaki.backend.service;

import at.technikum.taiyaki.backend.dto.auth.AuthRequestDto;
import at.technikum.taiyaki.backend.dto.auth.RegisterDto;
import at.technikum.taiyaki.backend.dto.auth.TokenResponseDto;
import at.technikum.taiyaki.backend.entity.Address;
import at.technikum.taiyaki.backend.entity.User;
import at.technikum.taiyaki.backend.exceptions.RegistrationException;
import at.technikum.taiyaki.backend.mappers.AddressMapper;
import at.technikum.taiyaki.backend.mappers.RegistrationMapper;
import at.technikum.taiyaki.backend.repository.AddressRepository;
import at.technikum.taiyaki.backend.repository.UserRepository;
import at.technikum.taiyaki.backend.security.UserPrincipal;
import at.technikum.taiyaki.backend.security.jwt.TokenIssuer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock private AuthenticationManager authenticationManager;
    @Mock  private TokenIssuer tokenIssuer;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private UserRepository userRepository;
    @Mock private AddressRepository addressRepository;
    @Mock private RegistrationMapper registrationMapper;
    @Mock private AddressMapper addressMapper;

    @InjectMocks private AuthService authService;

    private List<User> users;
    private List<RegisterDto> registerDtos;
    private List<AuthRequestDto> authRequestDtos;

    @BeforeEach
    void setUp() {
        users = new ArrayList<>();
        registerDtos = new ArrayList<>();
        authRequestDtos = new ArrayList<>();

        User user1 = new User();
        user1.setId(UUID.randomUUID());
        user1.setUsername("user1");
        user1.setEmail("user1@example.com");
        user1.setPassword("encodedPassword");
        user1.setRole("ROLE_USER");
        users.add(user1);

        RegisterDto registerDto1 = new RegisterDto("Test",
                "User",
                "Mr.",
                "user1",
                "password",
                "test@test.com",
                "Teststreet",
                "Testcity",
                "1234",
                "Testcountry");
        registerDtos.add(registerDto1);

        AuthRequestDto authRequestDto1 = new AuthRequestDto("user1", "password");
        authRequestDtos.add(authRequestDto1);
    }

    @Test
    void authenticate_ShouldReturnToken_WhenCredentialsAreValid() {
        // Given / Arrange
        AuthRequestDto request = authRequestDtos.get(0);
        User user = users.get(0);
        String token = "jwt-token";

        Authentication authentication = mock(Authentication.class);
        UserPrincipal principal = mock(UserPrincipal.class);

        // When / Act
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(principal);

        when(principal.getId()).thenReturn(user.getId());
        when(principal.getUsername()).thenReturn(user.getUsername());
        when(principal.getRole()).thenReturn(user.getRole());
        when(tokenIssuer.issue(user.getId(), user.getUsername(), user.getRole())).thenReturn(token);

        TokenResponseDto response = authService.authenticate(request);

        // Then / Assert
        assertThat(response.getToken()).isEqualTo(token);
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    private void mockAuthenticationAndToken(RegisterDto registerDto, String token) {
        Authentication authentication = mock(Authentication.class);
        UserPrincipal principal = mock(UserPrincipal.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(principal);
        when(principal.getId()).thenReturn(UUID.randomUUID()); // Changed from 1L to UUID
        when(principal.getUsername()).thenReturn(registerDto.getUsername());
        when(principal.getRole()).thenReturn("ROLE_USER");
        when(tokenIssuer.issue(any(UUID.class), registerDto.getUsername(), "ROLE_USER")).thenReturn(token);
    }

    @Test
    void register_ShouldThrowException_WhenEmailExists() {
        // Given / Arrange
        RegisterDto registerDto = registerDtos.get(0);
        User user = users.get(0);

        // When / Act
        when(registrationMapper.toEntity(registerDto)).thenReturn(user);
        when(userRepository.findByEmail(registerDto.getEmail())).thenReturn(new User());

        // Then / Assert
        assertThatThrownBy(() -> authService.register(registerDto))
                .isInstanceOf(RegistrationException.class)
                .hasMessage("Email already exists");
    }

    @Test
    void register_ShouldThrowException_WhenUsernameExists() {
        // Given / Arrange
        RegisterDto registerDto = registerDtos.get(0);
        User user = users.get(0);

        // When / Act
        when(registrationMapper.toEntity(registerDto)).thenReturn(user);
        when(userRepository.findByEmail(registerDto.getEmail())).thenReturn(null);
        when(userRepository.findByUsername(registerDto.getUsername())).thenReturn(new User());

        // Then / Assert
        assertThatThrownBy(() -> authService.register(registerDto))
                .isInstanceOf(RegistrationException.class)
                .hasMessage("Username already exists");
    }
}