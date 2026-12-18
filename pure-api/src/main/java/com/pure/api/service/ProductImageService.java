package com.pure.api.service;

import com.pure.api.dto.ImageUploadResponse;
import com.pure.api.exception.ApiException;
import com.pure.api.exception.BadRequestException;
import com.pure.api.util.SlugUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;

// Guarda las imagenes de producto en la carpeta publica del frontend
@Service
public class ProductImageService {

    private static final long MAX_BYTES = 2L * 1024 * 1024;
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp", "image/avif");

    // Carpeta fisica donde se escriben los archivos
    @Value("${pure.uploads.dir}")
    private String uploadsDir;

    // Ruta relativa que se guarda en productos.imagen_url
    @Value("${pure.uploads.public-path:assets/images/products}")
    private String publicPath;

    public ImageUploadResponse store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Selecciona una imagen.", "file");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new ApiException(HttpStatus.CONTENT_TOO_LARGE, "La imagen supera 2 MB.", "file");
        }
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!ALLOWED_TYPES.contains(contentType)) {
            throw new ApiException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Usa una imagen JPG, PNG, WEBP o AVIF.", "file");
        }

        try {
            byte[] bytes = file.getBytes();
            // Se revisa el contenido real del archivo, no solo su nombre
            String extension = detectExtension(bytes);
            if (extension == null) {
                throw new ApiException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                        "El archivo no es una imagen JPG, PNG, WEBP o AVIF válida.", "file");
            }

            Path folder = Paths.get(uploadsDir).toAbsolutePath().normalize();
            Files.createDirectories(folder);

            String base = SlugUtils.slug(stripExtension(file.getOriginalFilename()), 60);
            if (base.isEmpty()) {
                base = "producto";
            }
            String fileName = base + "." + extension;
            int suffix = 2;
            // Nunca sobrescribe una imagen existente
            while (Files.exists(folder.resolve(fileName))) {
                fileName = base + "-" + suffix++ + "." + extension;
            }
            Path target = folder.resolve(fileName).normalize();
            if (!target.startsWith(folder)) {
                throw new BadRequestException("Nombre de archivo no válido.", "file");
            }
            Files.write(target, bytes, StandardOpenOption.CREATE_NEW);
            return new ImageUploadResponse(publicPath + "/" + fileName);
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo guardar la imagen.", "file");
        }
    }

    private String stripExtension(String name) {
        if (name == null) {
            return "";
        }
        String clean = Paths.get(name.replace("\\", "/")).getFileName().toString();
        int dot = clean.lastIndexOf('.');
        return dot > 0 ? clean.substring(0, dot) : clean;
    }

    // Firma binaria de cada formato permitido
    private String detectExtension(byte[] bytes) {
        if (bytes.length < 12) {
            return null;
        }
        if ((bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xD8 && (bytes[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
        if (Arrays.equals(Arrays.copyOfRange(bytes, 0, 8), png)) {
            return "png";
        }
        String riff = new String(bytes, 0, 4, StandardCharsets.US_ASCII);
        String webp = new String(bytes, 8, 4, StandardCharsets.US_ASCII);
        if ("RIFF".equals(riff) && "WEBP".equals(webp)) {
            return "webp";
        }
        String box = new String(bytes, 4, 4, StandardCharsets.US_ASCII);
        String brand = new String(bytes, 8, 4, StandardCharsets.US_ASCII);
        if ("ftyp".equals(box) && ("avif".equals(brand) || "avis".equals(brand))) {
            return "avif";
        }
        return null;
    }
}
