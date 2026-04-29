from io import BytesIO
from typing import List

from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from sentence_transformers import SentenceTransformer
from PIL import Image
import base64
import io
import os
os.environ['CURL_CA_BUNDLE'] = ''
os.environ['PYTHONHTTPSVERIFY'] = '0'

from sentence_transformers.util import cos_sim

app = FastAPI(title="Image Embedding API")

print("Initialisation des modèles...")
model_fast = SentenceTransformer('/app/models/fast')
model_heavy = SentenceTransformer('/app/models/heavy')
print("Modèles prêts !")

class ImageRequest(BaseModel):
    image_base64: str

class BatchImageRequest(BaseModel):
    images_base64: List[str]
    batchSize: int = 32

class RerankRequest(BaseModel):
    input_image: str
    candidate_images: List[str]
    limit: int = 6

@app.get("/health")
def health():
    return {"status": "ok"}

@app.post("/embed")
def get_embedding(request: ImageRequest):
    try:
        image_data = base64.b64decode(request.image_base64)
        image = Image.open(BytesIO(image_data)).convert("RGB")
        embedding = model_fast.encode(image)
        return {"embedding": embedding.tolist()}
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))

@app.post("/embed-batch")
def get_embeddings_batch(request: BatchImageRequest):
    try:
        images = []
        for b64_str in request.images_base64:
            img_data = base64.b64decode(b64_str)
            img = Image.open(io.BytesIO(img_data)).convert("RGB")
            images.append(img)

        embeddings = model_fast.encode(images, batch_size=request.batchSize)

        return {"embeddings": embeddings.tolist()}

    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))

@app.post("/rerank")
def post_rerank(request: RerankRequest):
    try:
        # Compute input image embedding
        input_image_data = base64.b64decode(request.input_image)
        input_image = Image.open(BytesIO(input_image_data)).convert("RGB")
        input_embedding = model_heavy.encode(input_image)

        # Compute image list embedding
        images = []
        for b64_str in request.candidate_images:
            img_data = base64.b64decode(b64_str)
            img = Image.open(BytesIO(img_data)).convert("RGB")
            images.append(img)

        candidate_embeddings = model_heavy.encode(images, batch_size=50)

        # Compute cosinus similarity and return only the n best
        scores = cos_sim(input_embedding, candidate_embeddings).tolist() # type: ignore
        flat_scores = scores[0]
        indexed_scores = list(enumerate(flat_scores))
        sorted_scores = sorted(indexed_scores, key=lambda x: x[1], reverse=True)
        top = []
        for idx, score in sorted_scores[:request.limit]:
            top.append({
                "index": idx,
                "score": round(score, 4)
            })

        return top
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))