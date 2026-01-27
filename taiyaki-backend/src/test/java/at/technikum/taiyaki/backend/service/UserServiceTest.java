package at.technikum.taiyaki.backend.service;

import at.technikum.taiyaki.backend.dto.UserDto;
import at.technikum.taiyaki.backend.dto.auth.RegisterDto;
import at.technikum.taiyaki.backend.dto.profile.ProfileDto;
import at.technikum.taiyaki.backend.dto.profile.UpdateProfileDto;
import at.technikum.taiyaki.backend.entity.Address;
import at.technikum.taiyaki.backend.entity.Image;
import at.technikum.taiyaki.backend.entity.User;
import at.technikum.taiyaki.backend.mappers.RegistrationMapper;
import at.technikum.taiyaki.backend.mappers.UserMapper;
import at.technikum.taiyaki.backend.repository.AddressRepository;
import at.technikum.taiyaki.backend.repository.ImageRepository;
import at.technikum.taiyaki.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private AddressRepository addressRepository;

    @Mock
    private ImageRepository imageRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RegistrationMapper registrationMapper;

    @InjectMocks
    private UserService userService;

    private static List<User> users = new ArrayList<>();
    private static List<UserDto> userDtos = new ArrayList<>();

    @BeforeAll
    static void setUp() {
        User user1 = new User();
        user1.setId(UUID.randomUUID());
        user1.setUsername("user1");
        users.add(user1);

        UserDto userDto1 = new UserDto();
        userDto1.setId(user1.getId());
        userDto1.setUsername(user1.getUsername());
        userDtos.add(userDto1);

        users.add(user1);
    }

    @Test
    void getUserByID_whenUserExists() {
        // give/arrange
        User user = users.get(0);
        UserDto userDto = userDtos.get(0);
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(userMapper.toDto(user)).thenReturn(userDto);

        // when/act
        Optional<UserDto> result = userService.getUserDtoById(user.getId());

        // then/assert
        assertThat(result).contains(userDto);
    }

    @Test
    void deleteUser_whenUserExists() {
        // give/arrange
        User user = users.get(0);

        // when/act
        userService.deleteUser(user.getId());

        // then/assert
        verify(userRepository).deleteById(user.getId());
    }

    @Test
    void updateUser_whenUserExists() {
        // give/arrange
        UserDto userDto = userDtos.get(0);
        User user = users.get(0);
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toDto(any(User.class))).thenReturn(userDto);

        // when/act
        UserDto result = userService.updateUser(user.getId(), userDto);

        // then/assert
        assertThat(result).isEqualTo(userDto);
    }

    @Test
    void getUsers_shouldReturnListOfUsers() {
        when(userRepository.findAll()).thenReturn(users);
        when(userMapper.toDto(users)).thenReturn(userDtos);

        List<UserDto> result = userService.getUsers();

        assertThat(result).isEqualTo(userDtos);
    }

    @Test
    void getUserById_shouldReturnUser_whenExists() {
        User user = users.get(0);
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

        User result = userService.getUserById(user.getId());

        assertThat(result).isEqualTo(user);
    }

    @Test
    void getUserProfile_shouldReturnProfile() {
        User user = users.get(0);
        UUID addressId = UUID.randomUUID();
        Address address = new Address();
        address.setId(addressId);
        user.setAddress(address);
        ProfileDto profileDto = new ProfileDto();

        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(addressRepository.findById(addressId)).thenReturn(Optional.of(address));
        when(userMapper.toProfileDto(user, address)).thenReturn(profileDto);

        ProfileDto result = userService.getUserProfile(user.getId());

        assertThat(result).isEqualTo(profileDto);
    }

    @Test
    void updateUserProfile_shouldUpdateAndReturnTrue() {
        User user = users.get(0);
        UUID addressId = UUID.randomUUID();
        Address address = new Address();
        address.setId(addressId);
        user.setAddress(address);
        UpdateProfileDto updateProfileDto = new UpdateProfileDto();

        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(addressRepository.findById(addressId)).thenReturn(Optional.of(address));

        boolean result = userService.updateUserProfile(user.getId(), updateProfileDto);

        assertThat(result).isTrue();
        verify(userMapper).updateUser(updateProfileDto, user);
        verify(userMapper).updateAddress(updateProfileDto, address);
        verify(addressRepository).save(address);
        verify(userRepository).save(user);
    }

    @Test
    void createUser_shouldCreateUserAndReturnTrue() {
        RegisterDto registerDto = new RegisterDto("Test",
                "User",
                "Mr.",
                "user1",
                "password",
                "test@test.com",
                "Teststreet",
                "Testcity",
                "1234",
                "Testcountry");
        User user = new User();

        when(registrationMapper.toEntity(registerDto)).thenReturn(user);
        when(userRepository.findByEmail(registerDto.getEmail())).thenReturn(null);
        when(userRepository.findByUsername(registerDto.getUsername())).thenReturn(null);
        when(passwordEncoder.encode(registerDto.getPassword())).thenReturn("encoded");

        boolean result = userService.createUser(registerDto);

        assertThat(result).isTrue();
        verify(userRepository).save(user);
        assertThat(user.getPassword()).isEqualTo("encoded");
        assertThat(user.getRole()).isEqualTo("ROLE_USER");
    }

    @Test
    void createUserByAdmin_shouldCreateUser() {
        UserDto inputDto = new UserDto();
        inputDto.setUsername("admincreated");
        inputDto.setEmail("admin@test.com");
        UserDto outputDto = new UserDto();

        when(userRepository.findByEmail(inputDto.getEmail())).thenReturn(null);
        when(userRepository.findByUsername(inputDto.getUsername())).thenReturn(null);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedDefault");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArguments()[0]);
        when(userMapper.toDto(any(User.class))).thenReturn(outputDto);

        UserDto result = userService.createUserByAdmin(inputDto);

        assertThat(result).isEqualTo(outputDto);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void toggleUserActive_shouldToggleStatus() {
        User user = users.get(0);
        user.setActive(true);
        UserDto userDto = new UserDto();
        userDto.setActive(false);

        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toDto(user)).thenReturn(userDto);

        UserDto result = userService.toggleUserActive(user.getId());

        assertThat(user.getActive()).isFalse();
        assertThat(result.getActive()).isFalse();
    }

    @Test
    void findByIdentifier_shouldReturnUser_whenEmailProvided() {
        String email = "test@test.com";
        User user = new User();
        when(userRepository.findByEmail(email)).thenReturn(user);

        User result = userService.findByIdentifier(email);

        assertThat(result).isEqualTo(user);
    }

    @Test
    void findByIdentifier_shouldReturnUser_whenUsernameProvided() {
        String username = "testuser";
        User user = new User();
        when(userRepository.findByUsername(username)).thenReturn(user);

        User result = userService.findByIdentifier(username);

        assertThat(result).isEqualTo(user);
    }

    @Test
    void updateUserImage_shouldUpdateImage() {
        User user = users.get(0);
        UUID imageId = UUID.randomUUID();
        Image image = new Image();

        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(imageRepository.findById(imageId)).thenReturn(Optional.of(image));

        boolean result = userService.updateUserImage(user.getId(), imageId);

        assertThat(result).isTrue();
        assertThat(user.getImage()).isEqualTo(image);
        verify(userRepository).save(user);
    }
}