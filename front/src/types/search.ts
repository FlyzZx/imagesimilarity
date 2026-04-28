export interface SearchPayload {
  file?: File;
  limit: number;
  reranking: boolean;
  candidateSize: number;
}

export interface SearchResult {
  uuid: string;
  filePath: string;
  score: number;
}