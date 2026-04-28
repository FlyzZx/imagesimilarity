CREATE EXTENSION IF NOT EXISTS vector;

CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_image_embedding_hnsw
    ON images
    USING hnsw (embedding vector_cosine_ops);