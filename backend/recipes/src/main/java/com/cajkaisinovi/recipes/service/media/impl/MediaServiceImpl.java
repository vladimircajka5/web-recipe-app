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
import java.util.Optional;

@Service
public class MediaServiceImpl implements IMediaService {

    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024L;
    private static final long MAX_VIDEO_SIZE = 25 * 1024 * 1024L;
    private static final long MAX_IMAGE_PIXELS = 16_000_000L;

    @Autowired
    private MediaFileRepository mediaFileRepository;

    @Override
    @Transactional
    public String storeImage(MultipartFile file) {
        byte[] content = readFile(file, MAX_IMAGE_SIZE);
        String type = validateImage(content);

        if (!type.equalsIgnoreCase(file.getContentType())) {
            throw new IllegalArgumentException("Invalid image content type.");
        }

        return mediaFileRepository.save(new MediaFile(type, content)).getId();
    }

    @Override
    @Transactional
    public String storeVideo(MultipartFile file) {
        byte[] content = readFile(file, MAX_VIDEO_SIZE);

        if (!"video/mp4".equalsIgnoreCase(file.getContentType())
                || content.length < 12
                || content[4] != 'f' || content[5] != 't'
                || content[6] != 'y' || content[7] != 'p') {
            throw new IllegalArgumentException("Only valid MP4 videos are supported.");
        }

        return mediaFileRepository.save(new MediaFile("video/mp4", content)).getId();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MediaFile> findById(String id) {
        return mediaFileRepository.findById(id);
    }

    @Override
    @Transactional
    public void delete(String id) {
        mediaFileRepository.deleteById(id);
    }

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

    private String validateImage(byte[] content) {
        try (MemoryCacheImageInputStream input = new MemoryCacheImageInputStream(
                new ByteArrayInputStream(content))) {

            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);

            if (!readers.hasNext()) {
                throw new IllegalArgumentException("Invalid image file.");
            }

            ImageReader reader = readers.next();

            try {
                String format = reader.getFormatName();
                String type;

                if (format.equalsIgnoreCase("JPEG") || format.equalsIgnoreCase("JPG")) {
                    type = "image/jpeg";
                } else if (format.equalsIgnoreCase("PNG")) {
                    type = "image/png";
                } else {
                    throw new IllegalArgumentException("Only JPEG and PNG images are supported.");
                }

                reader.setInput(input);
                long pixels = (long) reader.getWidth(0) * reader.getHeight(0);

                if (pixels <= 0 || pixels > MAX_IMAGE_PIXELS) {
                    throw new IllegalArgumentException("Invalid image resolution.");
                }

                reader.read(0);
                return type;

            } finally {
                reader.dispose();
            }

        } catch (IOException exception) {
            throw new IllegalArgumentException("Invalid image file.", exception);
        }
    }
}
