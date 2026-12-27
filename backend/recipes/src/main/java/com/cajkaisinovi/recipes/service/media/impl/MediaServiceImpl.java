package com.cajkaisinovi.recipes.service.media.impl;

import com.cajkaisinovi.recipes.domain.media.MediaFile;
import com.cajkaisinovi.recipes.repository.media.MediaFileRepository;
import com.cajkaisinovi.recipes.service.media.IMediaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Optional;

// Validates uploaded images and videos and stores them in the database
@Service
public class MediaServiceImpl implements IMediaService {

    // ===== Constants =====

    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024L;
    private static final long MAX_VIDEO_SIZE = 25 * 1024 * 1024L;
    private static final long MAX_IMAGE_PIXELS = 16_000_000L;


    // ===== Dependencies =====

    @Autowired
    private MediaFileRepository mediaFileRepository;


    // ===== Media storage =====

    @Override
    @Transactional
    public String storeImage(MultipartFile file) {
        byte[] content = readFile(file, MAX_IMAGE_SIZE);
        String type = validateImage(content, file.getContentType());

        return saveMedia(type, content);
    }

    @Override
    @Transactional
    public String storeVideo(MultipartFile file) {
        byte[] content = readFile(file, MAX_VIDEO_SIZE);
        validateVideo(content, file.getContentType());

        return saveMedia("video/mp4", content);
    }

    @Override
    @Transactional
    public String copyMedia(String id) {
        MediaFile media = mediaFileRepository.findById(id).orElse(null);

        if (media == null) {
            throw new NoSuchElementException("Media not found.");
        }

        return saveMedia(media.getContentType(), media.getContent());
    }

    private String saveMedia(String contentType, byte[] content) {
        MediaFile media = new MediaFile(contentType, content);
        return mediaFileRepository.save(media).getId();
    }


    // ===== Media retrieval =====

    @Override
    @Transactional(readOnly = true)
    public Optional<MediaFile> findById(String id) {
        return mediaFileRepository.findById(id);
    }


    // ===== File validation =====

    // BAD_REQUEST if the file is empty or exceeds the allowed size
    private byte[] readFile(MultipartFile file, long maxSize) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("The uploaded file is empty.");
        }

        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("The uploaded file is too large.");
        }

        try {
            return file.getBytes();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read the uploaded file.", exception);
        }
    }

    // BAD_REQUEST if the image format, content type, dimensions or contents are invalid
    private String validateImage(byte[] content, String declaredType) {
        try (MemoryCacheImageInputStream input = new MemoryCacheImageInputStream(new ByteArrayInputStream(content))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);

            if (!readers.hasNext()) {
                throw new IllegalArgumentException("Invalid image file.");
            }

            ImageReader reader = readers.next();

            try {
                String type = getImageContentType(reader.getFormatName());

                reader.setInput(input);
                long pixels = (long) reader.getWidth(0) * reader.getHeight(0);

                if (pixels <= 0 || pixels > MAX_IMAGE_PIXELS) {
                    throw new IllegalArgumentException("Invalid image resolution.");
                }

                // Decodes the image only after checking its dimensions
                reader.read(0);

                if (!type.equalsIgnoreCase(declaredType)) {
                    throw new IllegalArgumentException("Invalid image content type.");
                }

                return type;
            } finally {
                reader.dispose();
            }
        } catch (IOException exception) {
            throw new IllegalArgumentException("Invalid image file.", exception);
        }
    }

    // BAD_REQUEST if the actual image format is not JPEG or PNG
    private String getImageContentType(String format) {
        if (format.equalsIgnoreCase("JPEG") || format.equalsIgnoreCase("JPG")) {
            return "image/jpeg";
        }

        if (format.equalsIgnoreCase("PNG")) {
            return "image/png";
        }

        throw new IllegalArgumentException("Only JPEG and PNG images are supported.");
    }

    // BAD_REQUEST if the declared type or MP4 file signature is invalid
    private void validateVideo(byte[] content, String declaredType) {
        boolean validType = "video/mp4".equalsIgnoreCase(declaredType);

        // Checks the ftyp marker at the expected position in the file header
        boolean validHeader = content.length >= 12
                && content[4] == 'f' && content[5] == 't'
                && content[6] == 'y' && content[7] == 'p';

        if (!validType || !validHeader) {
            throw new IllegalArgumentException("Only valid MP4 videos are supported.");
        }
    }
}