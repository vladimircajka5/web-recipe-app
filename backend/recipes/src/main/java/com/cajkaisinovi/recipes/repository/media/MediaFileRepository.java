package com.cajkaisinovi.recipes.repository.media;

import com.cajkaisinovi.recipes.domain.media.MediaFile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MediaFileRepository extends JpaRepository<MediaFile, String> {
}
