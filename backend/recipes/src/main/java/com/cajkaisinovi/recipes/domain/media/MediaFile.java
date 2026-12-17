package com.cajkaisinovi.recipes.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "media_files")
public class MediaFile {

    @Id
    @Column(length = 36)
    private String id;

    @Column(nullable = false)
    private String contentType;

    @Column(nullable = false, columnDefinition = "bytea")
    private byte[] content;

    public MediaFile() {
    }

    public MediaFile(String contentType, byte[] content) {
        this.id = UUID.randomUUID().toString();
        this.contentType = contentType;
        this.content = content;
    }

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
