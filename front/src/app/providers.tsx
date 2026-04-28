"use client";

import { useState } from "react";
import {QueryClient, QueryClientProvider} from "react-query";

export default function Providers({ children }: { children: React.ReactNode }) {
  // On utilise useState pour s'assurer que le QueryClient est un singleton
  // pour la session de l'utilisateur courant
  const [queryClient] = useState(
    () =>
      new QueryClient({
        defaultOptions: {
          queries: {
            // Évite que React Query refetch la donnée à chaque fois
            // que l'utilisateur clique sur une autre fenêtre puis revient.
            refetchOnWindowFocus: false,
            staleTime: 60 * 1000, // 1 minute
          },
        },
      })
  );

  return (
    <QueryClientProvider client={queryClient}>
      {children}
    </QueryClientProvider>
  );
}