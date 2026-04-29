package com.decathlon.poc.imagesimilatiry.service;

import com.decathlon.poc.imagesimilatiry.entity.ImageEntity;
import com.decathlon.poc.imagesimilatiry.repository.ImageRepository;
import lombok.RequiredArgsConstructor;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.stream.Stream;

import static com.decathlon.poc.imagesimilatiry.utils.ImageResizingUtils.resizeImageWithThumbnailator;

@Service
@RequiredArgsConstructor
public class ImageIngestionService {

    @Value("${app.images.path}")
    private String imagesLocation;

    @Value("${app.ingestion.batch-size}")
    private int batchSize;

    private final ImageRepository imageRepository;
    private final LocalEmbeddingService localEmbeddingService;
    private final Semaphore aiSemaphore = new Semaphore(8);

    public void processAllImages() {
        Path startPath = Paths.get(imagesLocation);

        if (!Files.exists(startPath) || !Files.isDirectory(startPath)) {
            System.err.println("Le dossier spécifié n'existe pas ou n'est pas un dossier : " + startPath);
            return;
        }

        System.out.println("Début du scan récursif depuis : " + startPath);
        List<Path> allImagePaths;

        try (Stream<Path> paths = Files.walk(startPath)) {
            allImagePaths = paths
                    .filter(Files::isRegularFile)
                    .filter(this::isImageFile)
                    .toList();
        } catch (IOException e) {
            System.err.println("Erreur lors du parcours des dossiers : " + e.getMessage());
            e.printStackTrace();
            return;
        }

        System.out.println(allImagePaths.size() + " images trouvées. Lancement du traitement par lots...");

        try (ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < allImagePaths.size(); i += batchSize) {
                int end = Math.min(i + batchSize, allImagePaths.size());
                List<Path> batch = allImagePaths.subList(i, end);
                executorService.submit(() -> processBatchWithThrottling(batch));
            }
        }

        System.out.println("Scan et ingestion terminés !");
    }

    private boolean isImageFile(Path path) {
        String fileName = path.getFileName().toString().toLowerCase();
        return fileName.endsWith(".jpg") ||
                fileName.endsWith(".jpeg") ||
                fileName.endsWith(".png");
    }

    private void processBatchWithThrottling(List<Path> batchOfPaths) {
        try {
            aiSemaphore.acquire();
            try {
                processBatch(batchOfPaths);
            } finally {
                aiSemaphore.release();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void processBatch(List<Path> batchOfPaths) {
        System.out.println("Traitement d'un lot de " + batchOfPaths.size() + " images...");

        try {
            List<String> base64Images = new ArrayList<>();

            for (Path imagePath : batchOfPaths) {
                byte[] rawData = resizeImageWithThumbnailator(imagePath, 512);
                base64Images.add(Base64.getEncoder().encodeToString(rawData));
            }

            List<float[]> embeddings = localEmbeddingService.getBatchEmbeddings(base64Images);

            if (embeddings.size() != batchOfPaths.size()) {
                System.err.println("L'IA n'a pas renvoyé le bon nombre de vecteurs !");
                return;
            }

            List<ImageEntity> entitiesToSave = new ArrayList<>();
            for (int i = 0; i < batchOfPaths.size(); i++) {
                Path path = batchOfPaths.get(i);

                ImageEntity imageEntity = new ImageEntity();
                imageEntity.setFilePath(path.toAbsolutePath().toString());
                imageEntity.setFileName(path.getFileName().toString());
                imageEntity.setEmbedding(embeddings.get(i)); // Zip (Index Java = Index Python)

                entitiesToSave.add(imageEntity);
            }

            imageRepository.saveAll(entitiesToSave);
            System.out.println("Lot de " + batchOfPaths.size() + " images sauvegardé avec succès.");

        } catch (Exception ex) {
            System.err.println("Erreur lors du traitement d'un lot : " + ex.getMessage());
        }
    }


}