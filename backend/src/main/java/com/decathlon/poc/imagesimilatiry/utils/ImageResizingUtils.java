package com.decathlon.poc.imagesimilatiry.utils;

import net.coobird.thumbnailator.Thumbnails;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Path;

public class ImageResizingUtils {

    public static byte[] resizeImageWithThumbnailator(MultipartFile file, int targetSize) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        Thumbnails.of(file.getInputStream())
                .size(targetSize, targetSize)
                .outputFormat("jpg")
                .toOutputStream(baos);

        return baos.toByteArray();
    }

    public static byte[] resizeImageWithThumbnailator(Path imagePath, int targetSize) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        Thumbnails.of(imagePath.toFile())
                .size(targetSize, targetSize)
                .outputFormat("jpg")
                .toOutputStream(baos);

        return baos.toByteArray();
    }
}
