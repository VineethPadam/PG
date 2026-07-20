package com.example.pgmanagement.pg.entity;

import com.example.pgmanagement.pg.enums.ImageType;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "pg_images")
public class PgImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "image_id")
    private Long imageId;

    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;

    @Column(name = "caption", length = 200)
    private String caption;

    @Enumerated(EnumType.STRING)
    @Column(name = "image_type", nullable = false, length = 30)
    private ImageType imageType;

    @Column(name = "display_order")
    private Integer displayOrder;

    @Column(name = "uploaded_at", nullable = false)
    private LocalDate uploadedAt;

    public PgImage() {
    }

    public PgImage(String imageUrl, String caption, ImageType imageType, Integer displayOrder, LocalDate uploadedAt) {
        this.imageUrl = imageUrl;
        this.caption = caption;
        this.imageType = imageType;
        this.displayOrder = displayOrder;
        this.uploadedAt = uploadedAt;
    }

    public Long getImageId() {
        return imageId;
    }

    public void setImageId(Long imageId) {
        this.imageId = imageId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getCaption() {
        return caption;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }

    public ImageType getImageType() {
        return imageType;
    }

    public void setImageType(ImageType imageType) {
        this.imageType = imageType;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public LocalDate getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDate uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
}
