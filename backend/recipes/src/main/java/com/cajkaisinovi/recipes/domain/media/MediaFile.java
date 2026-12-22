package com.cajkaisinovi.recipes.domain.media;

import jakarta.persistence.*;

import java.util.UUID;

// Stores uploaded media files and their content types in the database
@Entity
@Table(name = "media_files")
public class MediaFile {

    // ===== Attributes =====

    @Id
    @Column(length = 36)
    private String id;

    @Column(nullable = false)
    private String contentType;

    @Column(nullable = false, columnDefinition = "bytea")
    private byte[] content;


    // ===== Constructors =====

    public MediaFile() {
    }

    public MediaFile(String contentType, byte[] content) {
        this.id = UUID.randomUUID().toString();
        this.contentType = contentType;
        this.content = content;
    }


    // ===== Getters =====

    public String getId() {
        return id;
    }

    public String getContentType() {
        return contentType;
    }

    public byte[] getContent() {
        return content;
    }
}