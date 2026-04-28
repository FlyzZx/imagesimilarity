package com.decathlon.poc.imagesimilatiry.service;

import com.decathlon.poc.imagesimilatiry.repository.ImageRepository;
import lombok.RequiredArgsConstructor;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

import static com.decathlon.poc.imagesimilatiry.utils.ImageResizingUtils.resizeImageWithThumbnailator;

@Service
@RequiredArgsConstructor
public class ImageSearchService {

    private final ImageRepository imageRepository;
    private final LocalEmbeddingService localEmbeddingService;

    public List<ImageRepository.ImageProjection> searchSimilarImages(MultipartFile uploadedFile, int maxResults, boolean useReranking, int candidateSize) throws Exception {
        // Compute light embedding for input image
        byte[] resizedBytes = resizeImageWithThumbnailator(uploadedFile, 512);
        String base64Image = Base64.getEncoder().encodeToString(resizedBytes);
        float[] queryEmbedding = localEmbeddingService.getEmbedding(base64Image);

        int limit = useReranking ? candidateSize : maxResults;
        List<ImageRepository.ImageProjection> similarImages = imageRepository.findSimilarImages(queryEmbedding, limit);

        if (!useReranking) {
            return similarImages.stream()
                    .map(proj -> {
                        double rawDistance = proj.score();
                        double similarityPercentage = Math.max(0.0, (1.0 - rawDistance) * 100.0);
                        double roundedScore = Math.round(similarityPercentage * 100.0) / 100.0;
                        return new ImageRepository.ImageProjection(proj.uuid(), proj.filePath(), roundedScore);
                    })
                    .collect(Collectors.toList());
        }

        List<String> candidatesB64 = new ArrayList<>();
        for (ImageRepository.ImageProjection proj : similarImages) {
            Path path = Paths.get(proj.filePath());
            byte[] fileBytes = resizeImageWithThumbnailator(path, 512);
            candidatesB64.add(Base64.getEncoder().encodeToString(fileBytes));
        }

        LocalEmbeddingService.RerankRequest request =
                new LocalEmbeddingService.RerankRequest(base64Image, candidatesB64, maxResults);

        List<LocalEmbeddingService.RerankScore> rerankScores = localEmbeddingService.rerank(request);

        return rerankScores.stream()
                .map(rs -> {
                    ImageRepository.ImageProjection originalProj = similarImages.get(rs.index());
                    double similarityPercentage = Math.max(0.0, rs.score() * 100.0);
                    double roundedScore = Math.round(similarityPercentage * 100.0) / 100.0;
                    return new ImageRepository.ImageProjection(originalProj.uuid(), originalProj.filePath(), roundedScore);
                })
                .collect(Collectors.toList());
    }
}