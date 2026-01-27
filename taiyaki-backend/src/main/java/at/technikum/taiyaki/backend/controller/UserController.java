package at.technikum.taiyaki.backend.controller;

import at.technikum.taiyaki.backend.dto.UserDto;
import at.technikum.taiyaki.backend.dto.profile.UpdateProfileDto;
import at.technikum.taiyaki.backend.entity.Image;
import at.technikum.taiyaki.backend.entity.User;
import at.technikum.taiyaki.backend.repository.ImageRepository;
import at.technikum.taiyaki.backend.security.UserPrincipal;
import at.technikum.taiyaki.backend.service.UserService;
import at.technikum.taiyaki.backend.storage.FileStorage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@CrossOrigin("*")
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    private final FileStorage fileStorage;
    private final ImageRepository imageRepository;

    private final Logger logger = LoggerFactory.getLogger(UserController.class);

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public List<UserDto> getAllUsers(){
        return userService.getUsers();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public UserDto getUserById(@PathVariable UUID id) {
        return userService.getUserDtoById(id).orElse(null);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Boolean deleteUser(@PathVariable UUID id){
        userService.deleteUser(id);
        return true;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<UserDto> createUser(@RequestBody @Valid UserDto userDto) {
        UserDto createdUser = userService.createUserByAdmin(userDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasPermission(#id, T(at.technikum.taiyaki.backend.entity.User).getName(),'update') || hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<UserDto> updateUser(@PathVariable UUID id, @RequestBody @Valid UserDto userDto){
        UserDto updatedUser = userService.updateUser(id, userDto);
        return ResponseEntity.ok(updatedUser);
    }

    @PatchMapping("/{id}/toggle-active")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<UserDto> toggleUserActive(@PathVariable UUID id) {
        UserDto updatedUser = userService.toggleUserActive(id);
        return ResponseEntity.ok(updatedUser);
    }

    @PostMapping("/image")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<Map<String, Object>> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return ResponseEntity.badRequest().body(Map.of(
                        "status", "error",
                        "message", "Only image files are allowed"
                ));
            }

            String minioObjectId = fileStorage.upload(file);
            Image image = new Image(minioObjectId, file.getOriginalFilename(),
                    file.getContentType(), file.getSize(), "files");
            Image savedImage = imageRepository.save(image);


            UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

            User user = userService.findByIdentifier(userPrincipal.getUsername());
            userService.updateUserImage(user.getId(), savedImage.getId());

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Image uploaded successfully",
                    "imageId", savedImage.getId()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "status", "error",
                    "message", "Failed to upload image: " + e.getMessage()
            ));
        }
    }

    @GetMapping("/{id}/image")
    @PreAuthorize("hasPermission(#id, T(at.technikum.taiyaki.backend.entity.User).getName(),'read') || hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Resource> getUserImage(@PathVariable UUID id) {

        User user = userService.getUserById(id);

        if (user == null || user.getImage() == null) {
            logger.error("User or image not found for ID: {}", id);
            return ResponseEntity.notFound().build();
        }

        Image image = imageRepository.findById(user.getImage().getId()).orElse(null);
        if (image == null) {
            logger.error("Image not found for ID: {}", user.getImage().getId());
            return ResponseEntity.notFound().build();
        }

        InputStream inputStream = fileStorage.load(image.getMinioObjectId());
        Resource resource = new InputStreamResource(inputStream);

        return ResponseEntity
                .ok()
                .contentType(MediaType.parseMediaType(image.getContentType()))
                .body(resource);
    }

    @GetMapping("/{id}/profile")
    @PreAuthorize("hasPermission(#id, T(at.technikum.taiyaki.backend.entity.User).getName(),'read')")
    public ResponseEntity<Map<String, Object>> getProfileByUserId(@PathVariable UUID id) {
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", userService.getUserProfile(id)
        ));
    }

    @PutMapping("/{id}/profile")
    @PreAuthorize("hasPermission(#id, T(at.technikum.taiyaki.backend.entity.User).getName(),'update')")
    public ResponseEntity<Map<String, Object>> updateProfile(@PathVariable UUID id, @RequestBody @Valid UpdateProfileDto updateProfileDto){
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", userService.updateUserProfile(id, updateProfileDto)
        ));
    }

    // Review management endpoints
    @GetMapping("/{id}/reviews")
    @PreAuthorize("hasPermission(#id, T(at.technikum.taiyaki.backend.entity.User).getName(),'read')")
    public ResponseEntity<Map<String, Object>> getUserReviews(@PathVariable UUID id) {
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", userService.getUserReviews(id)
        ));
    }

    @PutMapping("/{id}/reviews/{reviewId}")
    @PreAuthorize("hasPermission(#id, T(at.technikum.taiyaki.backend.entity.User).getName(),'update')")
    public ResponseEntity<Map<String, Object>> updateUserReview(@PathVariable UUID id, @PathVariable UUID reviewId, @RequestBody @Valid at.technikum.taiyaki.backend.dto.ReviewDto reviewDto) {
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", userService.updateUserReview(id, reviewId, reviewDto)
        ));
    }

    @DeleteMapping("/{id}/reviews/{reviewId}")
    @PreAuthorize("hasPermission(#id, T(at.technikum.taiyaki.backend.entity.User).getName(),'update')")
    public ResponseEntity<Map<String, Object>> deleteUserReview(@PathVariable UUID id, @PathVariable UUID reviewId) {
        userService.deleteUserReview(id, reviewId);
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Review deleted successfully"
        ));
    }
}