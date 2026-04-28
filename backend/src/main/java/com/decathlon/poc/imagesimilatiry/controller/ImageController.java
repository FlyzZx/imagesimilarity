package com.decathlon.poc.imagesimilatiry.controller;

import com.decathlon.poc.imagesimilatiry.entity.ImageEntity;
import com.decathlon.poc.imagesimilatiry.repository.ImageRepository;
import com.decathlon.poc.imagesimilatiry.service.ImageIngestionService;
import com.decathlon.poc.imagesimilatiry.service.ImageSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/images")
@RequiredArgsConstructor
public class ImageController {

    private final ImageIngestionService imageIngestionService;
    private final ImageSearchService imageSearchService;
    private final ImageRepository imageRepository;

    @GetMapping("/ingest")
    public void startIngestion() {
        imageIngestionService.processAllImages();
    }

    @PostMapping("/search")
    public ResponseEntity<List<ImageRepository.ImageProjection>> search(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "limit", required = false, defaultValue = "5") int limit,
            @RequestParam(value = "reranking", required = false) boolean reranking,
            @RequestParam(value = "candidateSize", required = false, defaultValue = "50") int candidateSize) {

        try {
            List<ImageRepository.ImageProjection> results = imageSearchService.searchSimilarImages(file, limit, reranking, candidateSize);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<Resource> getImage(@PathVariable UUID uuid) {
        try {
            String localPathString = imageRepository.findAbsolutePathById(uuid)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Image introuvable"));

            Path filePath = Paths.get(localPathString).normalize();

            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }

            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CACHE_CONTROL, "max-age=86400")
                    .body(resource);

        } catch (ResponseStatusException rse) {
            throw rse;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }
}
