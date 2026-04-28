import { NextResponse } from "next/server";

export const POST = async (request: Request) => {
  try {
    const incomingData = await request.formData();
    const file = incomingData.get("file");
    const reranking = incomingData.get("reranking");
    const candidateSize = incomingData.get("candidateSize");
    const limit = incomingData.get("limit");

    if (!file || typeof file === "string") {
      return NextResponse.json({ error: "Aucun fichier valide fourni" }, { status: 400 });
    }

    const bytes = await file.arrayBuffer();
    const safeBlob = new Blob([bytes], { type: file.type });

    const outgoingData = new FormData();
    outgoingData.append("file", safeBlob, file.name || "upload.jpg");

    if (reranking) outgoingData.append("reranking", reranking as string);
    if (candidateSize) outgoingData.append("candidateSize", candidateSize as string);
    if (limit) outgoingData.append("limit", limit as string);

    const searchResponse = await fetch("http://localhost:8080/images/search", {
      method: "POST",
      body: outgoingData,
    });

    if (!searchResponse.ok) {
      throw new Error(`Erreur Java: ${searchResponse.status}`);
    }

    const data = await searchResponse.json();
    return NextResponse.json(data, { status: 200 });

  } catch (error: unknown) {
    console.error("Erreur API :", error);
    return NextResponse.json({ error: "Erreur serveur" }, { status: 500 });
  }
}