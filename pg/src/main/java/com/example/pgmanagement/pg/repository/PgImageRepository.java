package com.example.pgmanagement.pg.repository;

import com.example.pgmanagement.pg.entity.PgImage;
import com.example.pgmanagement.pg.enums.ImageType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PgImageRepository extends JpaRepository<PgImage, Long> {
    List<PgImage> findAllByOrderByDisplayOrderAsc();
    List<PgImage> findByImageType(ImageType imageType);
}
