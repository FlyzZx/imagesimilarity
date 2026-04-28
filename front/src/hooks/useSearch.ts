import {SearchPayload, SearchResult} from "@/types/search";
import {useQuery} from "react-query";

export const useSearch = (payload: SearchPayload | null) =>
  useQuery<SearchResult[]>({
    queryKey: [
      "search",
      payload?.file?.name,
      payload?.file?.size,
      payload?.reranking,
      payload?.candidateSize,
      payload?.limit,
    ],

    queryFn: async () => {
      if (!payload || !payload.file) return null;

      const formData = new FormData();
      formData.append("file", payload.file);
      formData.append("reranking", String(payload.reranking));
      formData.append("candidateSize", String(payload.candidateSize));
      formData.append("limit", String(payload.limit));

      const response = await fetch('/api/search', {
        method: 'POST',
        body: formData,
      });

      if (!response.ok) throw new Error("Erreur réseau");
      return response.json();
    },

    enabled: !!payload && !!payload.file,
    refetchOnWindowFocus: false,
  });