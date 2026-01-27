package at.technikum.taiyaki.backend.mappers;

import at.technikum.taiyaki.backend.dto.FlavourDto;
import at.technikum.taiyaki.backend.dto.ProductDto;
import at.technikum.taiyaki.backend.dto.ReviewDto;
import at.technikum.taiyaki.backend.entity.Flavour;
import at.technikum.taiyaki.backend.entity.Image;
import at.technikum.taiyaki.backend.entity.Product;
import at.technikum.taiyaki.backend.entity.Review;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring", uses = {ProductMapper.class})
public interface ReviewMapper {
    @Mapping(source = "image.id", target = "imageId")
    @Mapping(source = "createdAt", target = "createdDate")
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.username", target = "username")
    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "product.name", target = "productName")
    ReviewDto toDto(Review review);
    Review toEntity(ReviewDto dto);
    List<ReviewDto> toDto(List<Review> entity);
    List<Review> toEntity(List <ReviewDto> dto);

    default UUID mapImageToId(Image image) {
        return image == null ? null : image.getId();
    }
}
