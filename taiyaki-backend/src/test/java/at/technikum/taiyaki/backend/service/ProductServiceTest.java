package at.technikum.taiyaki.backend.service;

import at.technikum.taiyaki.backend.dto.FlavourDto;
import at.technikum.taiyaki.backend.dto.ProductDto;
import at.technikum.taiyaki.backend.dto.ReviewDto;
import at.technikum.taiyaki.backend.entity.Flavour;
import at.technikum.taiyaki.backend.entity.Image;
import at.technikum.taiyaki.backend.entity.Product;
import at.technikum.taiyaki.backend.entity.Review;
import at.technikum.taiyaki.backend.entity.User;
import at.technikum.taiyaki.backend.repository.ImageRepository;
import at.technikum.taiyaki.backend.mappers.FlavourMapper;
import at.technikum.taiyaki.backend.mappers.ProductMapper;
import at.technikum.taiyaki.backend.mappers.ReviewMapper;
import at.technikum.taiyaki.backend.repository.FlavourRepository;
import at.technikum.taiyaki.backend.repository.ProductRepository;
import at.technikum.taiyaki.backend.repository.ReviewRepository;
import at.technikum.taiyaki.backend.storage.FileStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock private ProductRepository productRepository;
    @Mock private ProductMapper productMapper;
    @Mock private ReviewRepository reviewRepository;
    @Mock private FlavourRepository flavourRepository;
    @Mock private ReviewMapper reviewMapper;
    @Mock private FlavourMapper flavourMapper;
    @Mock private FileStorage fileStorage;
    @Mock private ImageRepository imageRepository;

    @InjectMocks
    private ProductService productService;

    private List<Product> products;
    private List<ProductDto> productDtos;
    private List<Flavour> flavours;
    private List<FlavourDto> flavourDto;

    @BeforeEach
    void setup() {
        products = new ArrayList<>();
        productDtos = new ArrayList<>();
        flavours = new ArrayList<>();
        flavourDto = new ArrayList<>();

        Product p1 = new Product();
        p1.setName("Product 1");
        p1.setPrice(new BigDecimal("10.00"));
        products.add(p1);

        Product p2 = new Product();
        p2.setName("Product 2");
        p2.setPrice(new BigDecimal("15.00"));
        products.add(p2);

        ProductDto d1 = new ProductDto();
        d1.setName("Product 1");
        d1.setPrice(new BigDecimal("10.00"));
        productDtos.add(d1);

        ProductDto d2 = new ProductDto();
        d2.setName("Product 2");
        d2.setPrice(new BigDecimal("15.00"));
        productDtos.add(d2);

        Flavour f1 = new Flavour();
        f1.setName("Vanilla");
        flavours.add(f1);

        FlavourDto fd1 = new FlavourDto();
        fd1.setName("Vanilla");
        flavourDto.add(fd1);
    }

    @Test
    void getAll_ShouldReturnListOfProducts() {
        // Given / Arrange
        when(productRepository.findAll()).thenReturn(products);
        when(productMapper.toDto(products)).thenReturn(productDtos);

        // When / Act
        List<ProductDto> result = productService.getAll();

        // Then / Assert
        assertThat(result).hasSize(2);
    }

    @Test
    void createProduct_ShouldReturnCreatedProduct_WhenDataIsValid() {
        // Given / Arrange
        Product newProduct = new Product();
        newProduct.setName("New Product");
        newProduct.setFlavour(flavours.get(0));

        ProductDto expectedDto = new ProductDto();
        expectedDto.setName("New Product");
        expectedDto.setFlavour("Vanilla");

        // When / Act
        when(flavourRepository.findFlavourByName("Vanilla")).thenReturn(flavours.get(0));
        when(productRepository.save(any(Product.class))).thenReturn(newProduct);
        when(productMapper.toDto(newProduct)).thenReturn(expectedDto);

        ProductDto result = productService.createProduct(expectedDto);

        // Then / Assert
        assertThat(result).isEqualTo(expectedDto);
    }

    @Test
    void deleteProduct_ShouldDeleteProduct_WhenProductExists() {
        // Given / Arrange
        Product product = products.get(0);
        when(productRepository.findById(product.getId())).thenReturn(Optional.of(product));

        // When / Act
        productService.deleteProduct(product.getId());

        // Then / Assert
        verify(productRepository).delete(product);
    }

    @Test
    void updateProduct_ShouldReturnUpdatedProduct_WhenProductExists() {
        // Given / Arrange
        ProductDto updateProductDto = productDtos.get(0);
        Product existingProduct = products.get(0);

        updateProductDto.setName("Updated");
        updateProductDto.setFlavour("Chocolate");

        Flavour flavour = new Flavour();

        // When / Act
        when(productRepository.findById(updateProductDto.getId())).thenReturn(Optional.of(existingProduct));
        when(flavourRepository.findFlavourByName("Chocolate")).thenReturn(flavour);
        when(productRepository.save(existingProduct)).thenReturn(existingProduct);
        when(productMapper.toDto(existingProduct)).thenReturn(updateProductDto);

        ProductDto result = productService.updateProduct(updateProductDto.getId(), updateProductDto);

        // Then / Assert
        assertThat(result).isEqualTo(updateProductDto);
    }

    @Test
    void addReview_ShouldReturnCreatedReview_WhenProductExists() {
        // Given / Arrange
        UUID productId = UUID.randomUUID();
        ReviewDto inputDto = new ReviewDto();
        inputDto.setReviewTitle("Great product");
        inputDto.setReviewText("Really enjoyed it");
        inputDto.setRating(5);
        Product product = new Product();
        User user = new User();
        user.setId(UUID.randomUUID());
        Review savedReview = new Review();
        ReviewDto expectedDto = new ReviewDto();

        // When / Act
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(reviewRepository.save(any(Review.class))).thenReturn(savedReview);
        when(reviewMapper.toDto(savedReview)).thenReturn(expectedDto);

        ReviewDto result = productService.addReview(productId, inputDto, user);

        // Then / Assert
        assertThat(result).isEqualTo(expectedDto);
    }

    @Test
    void findReviewByProduct_ShouldReturnListOfReviews_WhenProductExists() {
        // Given / Arrange
        UUID productId = UUID.randomUUID();
        Product product = new Product();
        List<Review> reviews = new ArrayList<>();
        List<ReviewDto> reviewDtos = new ArrayList<>();

        // When / Act
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(reviewRepository.findReviewByProduct(product)).thenReturn(reviews);
        when(reviewMapper.toDto(reviews)).thenReturn(reviewDtos);

        List<ReviewDto> result = productService.findReviewByProduct(productId);

        // Then / Assert
        assertThat(result).isSameAs(reviewDtos);
    }

    @Test
    void getAllFlavours_ShouldReturnListOfFlavours() {
        // Given / Arrange
        List<Flavour> flavours = new ArrayList<>();
        List<FlavourDto> flavourDtos = new ArrayList<>();

        // When / Act
        when(flavourRepository.findAll()).thenReturn(flavours);
        when(flavourMapper.toDto(flavours)).thenReturn(flavourDtos);

        List<FlavourDto> result = productService.getAllFlavours();

        // Then / Assert
        assertThat(result).isSameAs(flavourDtos);
    }

    @Test
    void addFlavour_ShouldReturnCreatedFlavour() {
        // Given / Arrange
        FlavourDto inputDto = new FlavourDto();
        Flavour flavour = new Flavour();

        // When / Act
        when(flavourMapper.toEntity(inputDto)).thenReturn(flavour);
        when(flavourMapper.toDto(flavour)).thenReturn(inputDto);

        FlavourDto result = productService.addFlavour(inputDto);

        // Then / Assert
        verify(flavourRepository).save(flavour);
        assertThat(result).isEqualTo(inputDto);
    }

    @Test
    void getFlavour_ShouldReturnFlavour_WhenFlavourExists() {
        // Given / Arrange
        UUID flavourId = UUID.randomUUID();
        Flavour flavour = new Flavour();
        FlavourDto flavourDto = new FlavourDto();

        // When / Act
        when(flavourRepository.findById(flavourId)).thenReturn(Optional.of(flavour));
        when(flavourMapper.toDto(flavour)).thenReturn(flavourDto);

        FlavourDto result = productService.getFlavour(flavourId);

        // Then / Assert
        assertThat(result).isEqualTo(flavourDto);
    }

    @Test
    void updateFlavour_ShouldReturnUpdatedFlavour_WhenFlavourExists() {
        // Given / Arrange
        UUID flavourId = UUID.randomUUID();
        FlavourDto updateDto = new FlavourDto();
        updateDto.setName("Matcha");
        Flavour flavour = new Flavour();

        // When / Act
        when(flavourRepository.findById(flavourId)).thenReturn(Optional.of(flavour));
        when(flavourRepository.save(flavour)).thenReturn(flavour);
        when(flavourMapper.toDto(flavour)).thenReturn(updateDto);

        FlavourDto result = productService.updateFlavour(flavourId, updateDto);

        // Then / Assert
        assertThat(result).isEqualTo(updateDto);
    }

    @Test
    void deleteFlavour_ShouldDeleteFlavour_WhenFlavourExists() {
        // Given / Arrange
        UUID flavourId = UUID.randomUUID();
        Flavour flavour = new Flavour();

        // When / Act
        when(flavourRepository.findById(flavourId)).thenReturn(Optional.of(flavour));
        productService.deleteFlavour(flavourId);

        // Then / Assert
        verify(flavourRepository).delete(flavour);
    }

    @Test
    void deleteProductReview_ShouldDeleteReview_WhenUserIsAdmin() {
        // Given / Arrange
        UUID reviewId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Review review = new Review();

        // When / Act
        when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(review));
        productService.deleteProductReview(reviewId, userId, true);

        // Then / Assert
        verify(reviewRepository).delete(review);
    }

    @Test
    void deleteProductReview_ShouldDeleteReview_WhenUserIsOwner() {
        // Given / Arrange
        UUID reviewId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        Review review = new Review();
        review.setUser(user);

        // When / Act
        when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(review));
        productService.deleteProductReview(reviewId, userId, false);

        // Then / Assert
        verify(reviewRepository).delete(review);
    }

    @Test
    void updateProductReview_ShouldReturnUpdatedReview_WhenUserIsAdmin() {
        // Given / Arrange
        UUID reviewId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        ReviewDto updateDto = new ReviewDto();
        updateDto.setReviewTitle("Updated title");
        updateDto.setReviewText("Updated text");
        updateDto.setRating(4);
        Review review = new Review();

        // When / Act
        when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(review));
        when(reviewRepository.save(review)).thenReturn(review);
        when(reviewMapper.toDto(review)).thenReturn(updateDto);

        ReviewDto result = productService.updateProductReview(reviewId, updateDto, userId, true);

        // Then / Assert
        assertThat(result).isEqualTo(updateDto);
    }

    @Test
    void updateProductReview_ShouldReturnUpdatedReview_WhenUserIsOwner() {
        // Given / Arrange
        UUID reviewId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        ReviewDto updateDto = new ReviewDto();
        updateDto.setReviewTitle("Updated title");
        updateDto.setReviewText("Updated text");
        updateDto.setRating(4);
        Review review = new Review();
        review.setUser(user);

        // When / Act
        when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(review));
        when(reviewRepository.save(review)).thenReturn(review);
        when(reviewMapper.toDto(review)).thenReturn(updateDto);

        ReviewDto result = productService.updateProductReview(reviewId, updateDto, userId, false);

        // Then / Assert
        assertThat(result).isEqualTo(updateDto);
    }

    @Test
    void getProduct_ShouldReturnProduct_WhenProductExists() {
        // Given / Arrange
        UUID id = UUID.randomUUID();
        Product product = products.get(0);
        ProductDto productDto = productDtos.get(0);

        // When / Act
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(productMapper.toDto(product)).thenReturn(productDto);

        ProductDto result = productService.getProduct(id);

        // Then / Assert
        assertThat(result).isEqualTo(productDto);
    }

    @Test
    void upload_ShouldReturnUpdatedProductWithImage_WhenUploadIsSuccessful() {
        // Given / Arrange
        UUID productId = UUID.randomUUID();
        Product product = new Product();
        MultipartFile multipartFile = mock(MultipartFile.class);
        String minioObjectId = "minio-id";
        ProductDto productDto = new ProductDto();

        // When / Act
        when(fileStorage.upload(multipartFile)).thenReturn(minioObjectId);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(productMapper.toDto(product)).thenReturn(productDto);

        ProductDto result = productService.upload(multipartFile, productId);

        // Then / Assert
        assertThat(result).isEqualTo(productDto);
        verify(fileStorage).upload(multipartFile);
        verify(productRepository).save(product);
    }

    @Test
    void getProductImage_ShouldReturnInputStream_WhenImageExists() {
        // Given / Arrange
        UUID productId = UUID.randomUUID();
        Product product = new Product();
        Image image = new Image();
        image.setMinioObjectId("minio-obj-id");
        product.setImage(image);

        InputStream inputStream = new ByteArrayInputStream("test data".getBytes());

        // When / Act
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(fileStorage.load("minio-obj-id")).thenReturn(inputStream);

        InputStream result = productService.getProductImage(productId);

        // Then / Assert
        assertThat(result).isNotNull();
        verify(fileStorage).load("minio-obj-id");
    }

    @Test
    void findById_ShouldReturnProduct_WhenProductExists() {
        // Given / Arrange
        UUID id = UUID.randomUUID();
        Product product = new Product();

        // When / Act
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        Product result = productService.findById(id);

        // Then / Assert
        assertThat(result).isEqualTo(product);
    }
}
