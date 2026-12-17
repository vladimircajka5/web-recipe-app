package com.cajkaisinovi.recipes.repository;

import com.cajkaisinovi.recipes.domain.MediaFile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MediaFileRepository extends JpaRepository<MediaFile, String> {
}
