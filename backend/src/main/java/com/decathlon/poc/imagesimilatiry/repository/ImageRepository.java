package com.decathlon.poc.imagesimilatiry.repository;

import com.decathlon.poc.imagesimilatiry.entity.ImageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ImageRepository extends JpaRepository<ImageEntity, UUID> {

    public record ImageProjection(String uuid, String filePath, double score) {}

    @Query(value = """
        SELECT cast(id as text) AS uuid,
                file_path AS filePath,
               (embedding <=> cast(:embedding as vector)) AS score 
        FROM images 
        ORDER BY score ASC 
        LIMIT :limit
        """, nativeQuery = true)
    List<ImageProjection> findSimilarImages(@Param("embedding") float[] embedding, @Param("limit") int limit);

    @Query("SELECT i.filePath FROM ImageEntity i WHERE i.id = :id")
    Optional<String> findAbsolutePathById(@Param("id") UUID id);
}
