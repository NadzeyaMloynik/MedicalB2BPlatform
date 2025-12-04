package com.uni.product_service.services;

import com.uni.product_service.dtos.out.ImageDto;
import com.uni.product_service.models.Image;
import com.uni.product_service.models.Product;
import com.uni.product_service.repositories.ImageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ImageService {

    private final ImageRepository imageRepository;

    @Transactional
    public List<Image> createImages(List<String> urls) {
        final List<Image> images = new ArrayList<>();
        for (String url : urls) {
            Image image = Image.builder().url(url).build();
            images.add(imageRepository.save(image));
        }
        return images;
    }

    @Transactional
    public void syncProductImages(Product product, List<ImageDto> imagesDto) {
        if (imagesDto == null) {
            return;
        }

        final var keepIds = new java.util.HashSet<Long>();
        for (ImageDto dto : imagesDto) {
            if (dto.id() != null) keepIds.add(dto.id());
        }

        product.getImages().removeIf(img -> img.getId() != null && !keepIds.contains(img.getId()));

        final var existingUrls = new java.util.HashSet<String>();
        for (Image img : product.getImages()) {
            if (img.getUrl() != null) existingUrls.add(img.getUrl());
        }

        for (ImageDto dto : imagesDto) {
            if (dto.id() == null && dto.url() != null && !dto.url().isBlank() && !existingUrls.contains(dto.url())) {
                Image image = Image.builder()
                        .url(dto.url())
                        .product(product)
                        .build();
                product.getImages().add(image);
            }
        }

    }

}
