package at.technikum.taiyaki.backend.service;

import at.technikum.taiyaki.backend.dto.FlavourDto;
import at.technikum.taiyaki.backend.dto.ProductDto;
import at.technikum.taiyaki.backend.dto.ReviewDto;
import at.technikum.taiyaki.backend.entity.Flavour;
import at.technikum.taiyaki.backend.entity.Image;
import at.technikum.taiyaki.backend.entity.Product;
import at.technikum.taiyaki.backend.entity.Review;
import at.technikum.taiyaki.backend.entity.User;
import at.technikum.taiyaki.backend.mappers.FlavourMapper;
import at.technikum.taiyaki.backend.mappers.ProductMapper;
import at.technikum.taiyaki.backend.mappers.ReviewMapper;
import at.technikum.taiyaki.backend.repository.FlavourRepository;
import at.technikum.taiyaki.backend.repository.ImageRepository;
import at.technikum.taiyaki.backend.repository.ProductRepository;
import at.technikum.taiyaki.backend.repository.ReviewRepository;
import at.technikum.taiyaki.backend.storage.FileStorage;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final ReviewRepository reviewRepository;
    private final FlavourRepository flavourRepository;
    private final ImageRepository imageRepository;

    private final ProductMapper productMapper;
    private final ReviewMapper reviewMapper;
    private final FlavourMapper flavourMapper;

    private final FileStorage fileStorage;

    public List<ProductDto> getAll() {
        return productMapper.toDto(productRepository.findAll());
    }

    public ProductDto createProduct(@Valid ProductDto productDto) {

        Flavour flavour = flavourRepository.findFlavourByName(productDto.getFlavour());
        Product product = new Product(productDto.getName(), productDto.getDescription(), productDto.getPrice(), flavour);
        return productMapper.toDto(productRepository.save(product));
    }

    public void deleteProduct(UUID productId) {
        Product product = productRepository.findById(productId).orElseThrow(EntityNotFoundException::new);
        productRepository.delete(product);
    }

    public ProductDto updateProduct(UUID productId, @Valid ProductDto productDto) {

        Product product = productRepository.findById(productId).orElseThrow(EntityNotFoundException::new);
        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setPrice(productDto.getPrice());

        Flavour flavour = flavourRepository.findFlavourByName(productDto.getFlavour());
        product.setFlavour(flavour);

        return productMapper.toDto(productRepository.save(product));
    }

    public ReviewDto addReview(UUID productId, @Valid ReviewDto reviewDto, User user) {

        Product product = productRepository.findById(productId).orElseThrow(EntityNotFoundException::new);

        Review review = new Review(product, reviewDto);
        review.setUser(user);

        return reviewMapper.toDto(reviewRepository.save(review));
    }

    public List<ReviewDto> findReviewByProduct(UUID productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found with id: " + productId));

        return reviewMapper.toDto(reviewRepository.findReviewByProduct(product));
    }

    public List<FlavourDto> getAllFlavours() {
        return flavourMapper.toDto(flavourRepository.findAll());
    }

    public FlavourDto addFlavour(@Valid FlavourDto flavourDto) {
        Flavour flavour = flavourMapper.toEntity(flavourDto);
        flavourRepository.save(flavour);
        return flavourMapper.toDto(flavour);
    }

    public FlavourDto getFlavour(UUID flavourId) {
        Flavour flavour = flavourRepository.findById(flavourId)
                .orElseThrow(() -> new EntityNotFoundException("Flavour not found with id: " + flavourId));
        return flavourMapper.toDto(flavour);
    }

    public FlavourDto updateFlavour(UUID flavourId, @Valid FlavourDto flavourDto) {
        Flavour flavour = flavourRepository.findById(flavourId)
                .orElseThrow(() -> new EntityNotFoundException("Flavour not found with id: " + flavourId));
        flavour.setName(flavourDto.getName());
        return flavourMapper.toDto(flavourRepository.save(flavour));
    }

    public void deleteFlavour(UUID flavourId) {
        Flavour flavour = flavourRepository.findById(flavourId)
                .orElseThrow(() -> new EntityNotFoundException("Flavour not found with id: " + flavourId));
        flavourRepository.delete(flavour);
    }

    public void deleteProductReview(UUID reviewId, UUID userId, boolean isAdmin) {
        Review review = reviewRepository.findById(reviewId).orElseThrow(EntityNotFoundException::new);

        if (!isAdmin && (review.getUser() == null || !review.getUser().getId().equals(userId))) {
            throw new SecurityException("You are not authorized to delete this review");
        }

        reviewRepository.delete(review);
    }

    public ReviewDto updateProductReview(UUID reviewId, ReviewDto reviewDto, UUID userId, boolean isAdmin) {
        Review review = reviewRepository.findById(reviewId).orElseThrow(EntityNotFoundException::new);

        if (!isAdmin && (review.getUser() == null || !review.getUser().getId().equals(userId))) {
            throw new SecurityException("You are not authorized to update this review");
        }

        review.setReviewTitle(reviewDto.getReviewTitle());
        review.setReviewText(reviewDto.getReviewText());
        review.setRating(reviewDto.getRating());
        return this.reviewMapper.toDto(this.reviewRepository.save(review));
    }

    public ProductDto getProduct(UUID productId) {
        return this.productMapper.toDto(productRepository.findById(productId).orElse(null));
    }

    public ProductDto upload(MultipartFile toUpload, UUID productId) {
        // Upload file to MinIO and get the object ID
        String minioObjectId = fileStorage.upload(toUpload);

        // Get the product
        Product product = productRepository.findById(productId).orElseThrow(EntityNotFoundException::new);

        // Create and save the Image entity
        Image image = new Image(
            minioObjectId,
            toUpload.getOriginalFilename(),
            toUpload.getContentType(),
            toUpload.getSize(),
            "products" // or get from MinioProperties if needed
        );

        // If product already has an image, delete the old one
        if (product.getImage() != null) {
            imageRepository.delete(product.getImage());
        }

        // Set the new image and save
        product.setImage(image);
        return productMapper.toDto(productRepository.save(product));
    }

    public InputStream getProductImage(UUID productId) {
        Product product = productRepository.findById(productId).orElseThrow(EntityNotFoundException::new);
        Image image = product.getImage();
        if (image == null) {
            throw new EntityNotFoundException("Product has no image");
        }
        return fileStorage.load(image.getMinioObjectId());
    }

    public Product findById(UUID id) {
        return productRepository.findById(id).orElseThrow(EntityNotFoundException::new);
    }

    public ReviewDto uploadReviewImage(UUID reviewId, MultipartFile file, UUID userId, boolean isAdmin) {
        // Get the review
        Review review = reviewRepository.findById(reviewId).orElseThrow(EntityNotFoundException::new);

        // Check if user is authorized to upload image to this review
        if (!isAdmin && (review.getUser() == null || !review.getUser().getId().equals(userId))) {
            throw new SecurityException("You are not authorized to upload an image to this review");
        }

        // Upload file to MinIO and get the object ID
        String minioObjectId = fileStorage.upload(file);

        // Create and save the Image entity
        Image image = new Image(
            minioObjectId,
            file.getOriginalFilename(),
            file.getContentType(),
            file.getSize(),
            "reviews"
        );

        // If review already has an image, delete the old one
        if (review.getImage() != null) {
            imageRepository.delete(review.getImage());
        }

        // Set the new image and save
        review.setImage(image);
        return reviewMapper.toDto(reviewRepository.save(review));
    }

    public InputStream getReviewImage(UUID reviewId) {
        Review review = reviewRepository.findById(reviewId).orElseThrow(EntityNotFoundException::new);
        Image image = review.getImage();
        if (image == null) {
            throw new EntityNotFoundException("Review has no image");
        }
        return fileStorage.load(image.getMinioObjectId());
    }
}
