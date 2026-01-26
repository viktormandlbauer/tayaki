package at.technikum.taiyaki.backend.service;

import at.technikum.taiyaki.backend.dto.profile.ProfileDto;
import at.technikum.taiyaki.backend.dto.UserDto;
import at.technikum.taiyaki.backend.dto.auth.RegisterDto;
import at.technikum.taiyaki.backend.dto.profile.UpdateProfileDto;
import at.technikum.taiyaki.backend.entity.Address;
import at.technikum.taiyaki.backend.entity.Image;
import at.technikum.taiyaki.backend.entity.User;
import at.technikum.taiyaki.backend.exceptions.AddressNotFoundException;
import at.technikum.taiyaki.backend.exceptions.RegistrationException;
import at.technikum.taiyaki.backend.exceptions.UserNotFoundException;
import at.technikum.taiyaki.backend.mappers.RegistrationMapper;
import at.technikum.taiyaki.backend.mappers.UserMapper;
import at.technikum.taiyaki.backend.repository.AddressRepository;
import at.technikum.taiyaki.backend.repository.ImageRepository;
import at.technikum.taiyaki.backend.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final ImageRepository imageRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RegistrationMapper registrationMapper;


    public List<UserDto> getUsers(){
        return userMapper.toDto(userRepository.findAll());
    }

    public Optional<UserDto> getUserDtoById(UUID id){
        return userRepository.findById(id).map(userMapper::toDto);
    }

    public User getUserById(UUID id){
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id.toString()));
    }

    public ProfileDto getUserProfile(UUID id){
        User user = userRepository.findById(id).orElseThrow(() ->new UserNotFoundException(id.toString()));
        Address address = addressRepository.findById(user.getAddress().getId()).orElseThrow(() ->new AddressNotFoundException((user.getAddress().toString())));
        return userMapper.toProfileDto(user, address);
    }

    public boolean updateUserProfile(UUID id, @Valid UpdateProfileDto updateProfileDto){

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id.toString()));

        Address address = addressRepository.findById(user.getAddress().getId())
                .orElseThrow(() -> new AddressNotFoundException(String.valueOf(user.getAddress().getId())));

        userMapper.updateUser(updateProfileDto, user);
        userMapper.updateAddress(updateProfileDto, address);

        addressRepository.save(address);
        userRepository.save(user);

        return true;
    }

    public boolean createUser(RegisterDto registerDto){
        User user = registrationMapper.toEntity(registerDto);

        if(userRepository.findByEmail(registerDto.getEmail()) != null) throw new RegistrationException("Email already exists");
        if(userRepository.findByUsername(registerDto.getUsername()) != null) throw new RegistrationException("Username already exists");

        String hashedPassword = passwordEncoder.encode(registerDto.getPassword());
        user.setPassword(hashedPassword);
        user.setRole("ROLE_USER");

        userRepository.save(user);

        return true;
    }

    public void deleteUser(UUID id){
        userRepository.deleteById(id);
    }

    public UserDto updateUser(UUID id, @Valid UserDto userDto){
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id.toString()));

        if (userDto.getFirstName() != null) user.setFirstName(userDto.getFirstName());
        if (userDto.getLastName() != null) user.setLastName(userDto.getLastName());
        if (userDto.getEmail() != null) user.setEmail(userDto.getEmail());
        if (userDto.getUsername() != null) user.setUsername(userDto.getUsername());
        if (userDto.getRole() != null) user.setRole(userDto.getRole());
        if (userDto.getSalutation() != null) user.setSalutation(userDto.getSalutation());
        if (userDto.getActive() != null) user.setActive(userDto.getActive());
        if (userDto.getImageId() != null) {
            Image image = imageRepository.findById(userDto.getImageId()).orElse(null);
            user.setImage(image);
        }

        return userMapper.toDto(userRepository.save(user));
    }

    public UserDto createUserByAdmin(UserDto userDto) {
        if (userRepository.findByEmail(userDto.getEmail()) != null) {
            throw new RegistrationException("Email already exists");
        }
        if (userRepository.findByUsername(userDto.getUsername()) != null) {
            throw new RegistrationException("Username already exists");
        }

        User user = new User();
        user.setFirstName(userDto.getFirstName());
        user.setLastName(userDto.getLastName());
        user.setEmail(userDto.getEmail());
        user.setUsername(userDto.getUsername());
        user.setSalutation(userDto.getSalutation() != null ? userDto.getSalutation() : "");
        user.setRole(userDto.getRole() != null ? userDto.getRole() : "ROLE_USER");
        user.setActive(userDto.getActive() != null ? userDto.getActive() : true);

        if (userDto.getImageId() != null) {
            Image image = imageRepository.findById(userDto.getImageId()).orElse(null);
            user.setImage(image);
        }

        String defaultPassword = userDto.getPassword() != null ? userDto.getPassword() : "ChangeMe123!";
        user.setPassword(passwordEncoder.encode(defaultPassword));

        return userMapper.toDto(userRepository.save(user));
    }

    public UserDto toggleUserActive(UUID id) {
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id.toString()));
        user.setActive(!user.getActive());
        return userMapper.toDto(userRepository.save(user));
    }

    public User findByIdentifier(String identifier) {
        if(identifier.contains("@")) {
            return userRepository.findByEmail(identifier);
        }
        else {
            return userRepository.findByUsername(identifier);
        }
    }

    public boolean updateUserImage(UUID id, UUID imageId) {
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id.toString()));
        Image image = imageRepository.findById(imageId).orElse(null);
        if (image == null) return false;
        user.setImage(image);
        userRepository.save(user);
        return true;
    }
}