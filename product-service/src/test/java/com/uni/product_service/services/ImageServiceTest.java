package com.uni.product_service.services;

import com.uni.product_service.dtos.out.ImageDto;
import com.uni.product_service.models.Image;
import com.uni.product_service.models.Product;
import com.uni.product_service.repositories.ImageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ImageService Unit Tests")
class ImageServiceTest {

    @Mock
    private ImageRepository imageRepository;

    @InjectMocks
    private ImageService imageService;

    private Product product;
    private Image image1;
    private Image image2;

    @BeforeEach
    void setUp() {
        product = Product.builder()
                .id(1L)
                .name("Test Product")
                .images(new ArrayList<>())
                .build();

        image1 = Image.builder()
                .id(1L)
                .url("http://example.com/image1.jpg")
                .product(product)
                .build();

        image2 = Image.builder()
                .id(2L)
                .url("http://example.com/image2.jpg")
                .product(product)
                .build();

        product.getImages().add(image1);
        product.getImages().add(image2);
    }

    @Test
    @DisplayName("Should create images successfully")
    void testCreateImages_Success() {
        // Given
        List<String> urls = List.of("http://example.com/image1.jpg", "http://example.com/image2.jpg");
        when(imageRepository.save(any(Image.class))).thenAnswer(invocation -> {
            Image image = invocation.getArgument(0);
            image.setId(1L);
            return image;
        });

        // When
        List<Image> result = imageService.createImages(urls);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(imageRepository, times(2)).save(any(Image.class));
    }

    @Test
    @DisplayName("Should create empty list when urls is empty")
    void testCreateImages_EmptyUrls() {
        // Given
        List<String> urls = new ArrayList<>();

        // When
        List<Image> result = imageService.createImages(urls);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(imageRepository, never()).save(any(Image.class));
    }

    @Test
    @DisplayName("Should sync product images - remove images not in DTO")
    void testSyncProductImages_Remove() {
        // Given
        List<ImageDto> imagesDto = List.of(
                new ImageDto(1L, "http://example.com/image1.jpg") // Keep only image1
        );

        // When
        imageService.syncProductImages(product, imagesDto);

        // Then
        assertEquals(1, product.getImages().size());
        assertEquals(1L, product.getImages().get(0).getId());
    }

    @Test
    @DisplayName("Should sync product images - do nothing when DTO is null")
    void testSyncProductImages_NullDto() {
        // Given
        int initialSize = product.getImages().size();

        // When
        imageService.syncProductImages(product, null);

        // Then
        assertEquals(initialSize, product.getImages().size());
    }

    @Test
    @DisplayName("Should sync product images - add only new unique URLs")
    void testSyncProductImages_AddUniqueUrls() {
        // Given
        List<ImageDto> imagesDto = List.of(
                new ImageDto(null, "http://example.com/image4.jpg"), // New unique
                new ImageDto(null, "http://example.com/image1.jpg") // Duplicate URL, should not add
        );

        // When
        imageService.syncProductImages(product, imagesDto);

        // Then
        assertTrue(product.getImages().stream().anyMatch(img -> "http://example.com/image4.jpg".equals(img.getUrl())));
        // Should not add duplicate URL
        long count = product.getImages().stream()
                .filter(img -> "http://example.com/image1.jpg".equals(img.getUrl()))
                .count();
        assertEquals(1, count); // Only the existing one
    }


    @Test
    @DisplayName("Should sync product images - handle images without IDs")
    void testSyncProductImages_ImagesWithoutIds() {
        // Given
        Image imageWithoutId = Image.builder()
                .id(null)
                .url("http://example.com/temp.jpg")
                .product(product)
                .build();
        product.getImages().add(imageWithoutId);

        List<ImageDto> imagesDto = List.of(
                new ImageDto(1L, "http://example.com/image1.jpg")
        );

        // When
        imageService.syncProductImages(product, imagesDto);

        // Then
        // Image without ID should be kept (not removed)
        assertTrue(product.getImages().stream().anyMatch(img -> img.getId() == null));
    }
}

