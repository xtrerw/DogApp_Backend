package com.tunkbook.dogapp.service.Impl;

import cn.hutool.core.lang.UUID;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.tunkbook.dogapp.exception.BusinessException;
import com.tunkbook.dogapp.service.CloudinaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;


@Service
public class CloudinaryServiceImpl implements CloudinaryService {
    private static final int AVATAR_WIDTH = 512;
    private static final int WEBP_QUALITY = 80;

    @Autowired
    private Cloudinary cloudinary;
    public String uploadDogAvatar(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new BusinessException("IMAGEN DEMASIADO GRANDE");
        }

        String contentType = file.getContentType();
        if (!List.of("image/jpeg", "image/jpg", "image/png", "image/webp").contains(contentType)) {
            throw new BusinessException("FORMATO DE IMAGEN NO SOPORTADO");
        }

        String id = UUID.randomUUID().toString(true);
        Path tempInput = null;
        Path outputWebp = null;

        try {
            tempInput = Files.createTempFile("dog-avatar-" + id, ".upload");
            outputWebp = Files.createTempFile("dog-avatar-" + id, ".webp");

            file.transferTo(tempInput.toFile());

            ProcessBuilder pb = new ProcessBuilder(
                    "cwebp",
                    "-quiet",
                    "-q", String.valueOf(WEBP_QUALITY),
                    "-resize", String.valueOf(AVATAR_WIDTH), "0",
                    "-metadata", "none",
                    tempInput.toString(),
                    "-o",
                    outputWebp.toString()
            );

            Process process = pb.start();
            int exitCode = process.waitFor();

            if (exitCode != 0 || !Files.exists(outputWebp)) {
                throw new BusinessException("ERROR AL CONVERTIR AVATAR A WEBP");
            }

            Map uploadResult = cloudinary.uploader().upload(
                    Files.readAllBytes(outputWebp),
                    ObjectUtils.asMap(
                            "folder", "dogapp/dogs",
                            "public_id", "dog-" + id,
                            "resource_type", "image",
                            "format", "webp",
                            "overwrite", false
                    )
            );

            return (String) uploadResult.get("secure_url");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException("CONVERSION DE AVATAR INTERRUMPIDA");
        } catch (IOException e) {
            throw new BusinessException("ERROR AL SUBIR AVATAR");
        } finally {
            try {
                if (tempInput != null) {
                    Files.deleteIfExists(tempInput);
                }
                if (outputWebp != null) {
                    Files.deleteIfExists(outputWebp);
                }
            } catch (IOException ignored) {
            }
        }
    }
}
