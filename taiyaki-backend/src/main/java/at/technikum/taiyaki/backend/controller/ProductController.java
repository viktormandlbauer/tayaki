package at.technikum.taiyaki.backend.controller;

import at.technikum.taiyaki.backend.dto.FlavourDto;
import at.technikum.taiyaki.backend.dto.ProductDto;
import at.technikum.taiyaki.backend.dto.ReviewDto;
import at.technikum.taiyaki.backend.entity.Review;
import at.technikum.taiyaki.backend.entity.User;
import at.technikum.taiyaki.backend.mappers.ProductMapper;
import at.technikum.taiyaki.backend.security.UserPrincipal;
import at.technikum.taiyaki.backend.service.ProductService;
import at.technikum.taiyaki.backend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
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
import java.util.UUID;

@RestController
@CrossOrigin("*")
@RequiredArgsConstructor
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService productService;
    private final UserService userService;

    @GetMapping
    public List<ProductDto> getAllProducts() {
        return this.productService.getAll();
    }

    @GetMapping("/{productId}")
    public ProductDto getProductById(@PathVariable UUID productId) {
        return productService.getProduct(productId);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ProductDto createProduct(@RequestBody @Valid ProductDto productDto) {
        return productService.createProduct(productDto);
    }

    @DeleteMapping("/{productId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public void deleteProduct(@PathVariable UUID productId) {
        productService.deleteProduct(productId);
    }

    @PutMapping("/{productId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ProductDto UpdateProduct(@PathVariable UUID productId, @RequestBody @Valid ProductDto productDto) {
        return productService.updateProduct(productId, productDto);
    }

    // Uploading images
    @PostMapping("/image")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ProductDto upload(@RequestParam("file") MultipartFile toUpload, @RequestParam UUID productId) {
        return productService.upload(toUpload, productId);
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<Resource> retrieve(@PathVariable UUID id) {
        ProductDto product = productService.getProduct(id);
        InputStream inputStream = productService.getProductImage(id);
        Resource resource = new org.springframework.core.io.InputStreamResource(inputStream);

        return ResponseEntity
                .ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(resource);
    }

    // Mapping for reviews
    @GetMapping("/review/{productId}")
    public List<ReviewDto> findReviewByProduct(@PathVariable UUID productId) {
        return productService.findReviewByProduct(productId);
    }

    @PostMapping("/review/{productId}")
    public ReviewDto addReview(@PathVariable UUID productId, @RequestBody @Valid ReviewDto reviewDto) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userService.findByIdentifier(userPrincipal.getUsername());
        return productService.addReview(productId, reviewDto, user);
    }

    @DeleteMapping("/review/{reviewId}")
    public void deleteReview(@PathVariable UUID reviewId) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userService.findByIdentifier(userPrincipal.getUsername());
        boolean isAdmin = user.getRole().equals("ROLE_ADMIN");
        productService.deleteProductReview(reviewId, user.getId(), isAdmin);
    }

    @PutMapping("/review/{reviewId}")
    public ReviewDto updateReview(@PathVariable UUID reviewId, @RequestBody @Valid ReviewDto reviewDto) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userService.findByIdentifier(userPrincipal.getUsername());
        boolean isAdmin = user.getRole().equals("ROLE_ADMIN");
        return productService.updateProductReview(reviewId, reviewDto, user.getId(), isAdmin);
    }

    // Mapping for flavours

    @GetMapping("/flavours")
    public List<FlavourDto> findAllFlavours() {
        return productService.getAllFlavours();
    }

    @PostMapping("/flavours")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public FlavourDto addFlavour(@RequestBody @Valid FlavourDto flavourDto) {
        return productService.addFlavour(flavourDto);
    }

    @GetMapping("/flavours/{flavourId}")
    public FlavourDto getFlavourById(@PathVariable UUID flavourId) {
        return productService.getFlavour(flavourId);
    }

    @PutMapping("/flavours/{flavourId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public FlavourDto updateFlavour(@PathVariable UUID flavourId, @RequestBody @Valid FlavourDto flavourDto) {
        return productService.updateFlavour(flavourId, flavourDto);
    }

    @DeleteMapping("/flavours/{flavourId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public void deleteFlavour(@PathVariable UUID flavourId) {
        productService.deleteFlavour(flavourId);
    }

    // Review image endpoints
    @PostMapping("/review/{reviewId}/image")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("isAuthenticated()")
    public ReviewDto uploadReviewImage(@PathVariable UUID reviewId, @RequestParam("file") MultipartFile file) {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userService.findByIdentifier(userPrincipal.getUsername());
        boolean isAdmin = user.getRole().equals("ROLE_ADMIN");
        return productService.uploadReviewImage(reviewId, file, user.getId(), isAdmin);
    }

    @GetMapping("/review/{reviewId}/image")
    public ResponseEntity<Resource> getReviewImage(@PathVariable UUID reviewId) {
        InputStream inputStream = productService.getReviewImage(reviewId);
        Resource resource = new org.springframework.core.io.InputStreamResource(inputStream);

        return ResponseEntity
                .ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(resource);
    }
}
