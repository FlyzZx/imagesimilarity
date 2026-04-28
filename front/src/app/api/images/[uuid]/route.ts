import {NextResponse} from "next/server";

export const GET = async (
  _request: Request,
  {params}: { params: Promise<{ uuid: string }> }
) => {
  try {
    const {uuid} = await params;

    const res = await fetch(`http://localhost:8080/images/${uuid}`);
    if (!res.ok) {
      return new NextResponse("Image introuvable", {status: res.status});
    }

    const blob = await res.blob();
    const contentType = res.headers.get("content-type") || "application/octet-stream";
    const cacheControl = res.headers.get("cache-control");
    const headers = new Headers();
    headers.set("Content-Type", contentType);

    if (cacheControl) {
      headers.set("Cache-Control", cacheControl);
    }

    return new NextResponse(blob, {
      status: 200,
      headers: headers,
    });
  } catch (error) {
    console.error("Erreur proxy image :", error);
    return new NextResponse("Erreur serveur", {status: 500});
  }
}
