package com.stepincollege.cms;

import com.stepincollege.auth.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

@RestController
@Profile("local")
@RequestMapping("/api/v1/admin/media")
public class CmsMediaAdminController {
    private static final long MAX_IMAGE_BYTES = 5 * 1024 * 1024;
    private static final long MAX_IMAGE_PIXELS = 30_000_000;
    private static final Map<String, String> FORMAT_BY_CONTENT_TYPE = Map.of(
            "image/jpeg", "jpeg",
            "image/png", "png",
            "image/gif", "gif"
    );

    private final CmsMediaRepository media;
    private final AuthService auth;

    public CmsMediaAdminController(CmsMediaRepository media,AuthService auth) {
        this.media = media;
        this.auth=auth;
    }

    @PostMapping
    public Map<String, String> upload(@RequestPart("file") MultipartFile file,HttpServletRequest request) throws IOException {
        auth.requireRole(request,"ADMIN");
        if (file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose an image to upload");
        if (file.getSize() > MAX_IMAGE_BYTES) throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Images must be 5 MB or smaller");
        String contentType = file.getContentType();
        if (contentType == null || !FORMAT_BY_CONTENT_TYPE.containsKey(contentType)) {
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Upload a JPG, PNG, or GIF image");
        }

        byte[] bytes = file.getBytes();
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            if (input == null) throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "The uploaded file is not a supported image");
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "The uploaded file is not a supported image");
            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                String actualFormat = reader.getFormatName().toLowerCase(Locale.ROOT);
                if (!FORMAT_BY_CONTENT_TYPE.get(contentType).equals(actualFormat)
                        || (long) reader.getWidth(0) * reader.getHeight(0) > MAX_IMAGE_PIXELS) {
                    throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "The uploaded image is invalid or too large");
                }
            } finally {
                reader.dispose();
            }
        }

        String filename = file.getOriginalFilename() == null ? "image" : file.getOriginalFilename();
        filename = filename.replaceAll("[\\r\\n\\\\/]", "_");
        if (filename.length() > 255) filename = filename.substring(filename.length() - 255);
        CmsMediaAsset saved = media.save(new CmsMediaAsset(filename, contentType, bytes));
        return Map.of("id", saved.getId(), "path", "/api/v1/media/" + saved.getId());
    }
}
