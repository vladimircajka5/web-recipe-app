package com.cajkaisinovi.recipes.service.media;

import com.cajkaisinovi.recipes.domain.media.MediaFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

// Handles storage and retrieval of uploaded media files
public interface IMediaService {

    String storeImage(MultipartFile file);

    String storeVideo(MultipartFile file);

    Optional<MediaFile> findById(String id);
}
