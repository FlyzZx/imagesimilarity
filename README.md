# 📸 POC : Moteur de Recherche par Similarité d'Images

Ce projet est une preuve de concept (POC) d'un moteur de recherche visuelle. Il permet d'uploader une image "requête", d'en extraire les caractéristiques vectorielles (embeddings) et de retrouver les images les plus similaires au sein d'un dataset stocké localement sur disque.

## 🏗️ Architecture du Système

L'application utilise une architecture découplée en trois couches pour maximiser la sécurité et la performance :

1.  **Frontend (Next.js 16)** : Une interface réactive construite avec **Shadcn UI**. Elle gère l'upload, les paramètres de recherche (slider, toggle) et l'affichage dynamique des résultats.
2.  **Proxy API (Route Handlers)** : Situé dans Next.js, ce tunnel sécurise les échanges. Il évite l'exposition directe du backend Java et gère le transfert des flux binaires (images) tout en préservant les directives de mise en cache.
3.  **Backend (Spring Boot 4)** : Le cœur du moteur. Il interroge une base **PostgreSQL + pgvector** pour effectuer des recherches de voisinage (KNN) et sert les fichiers physiques depuis un stockage disque local.

## 🛠️ Stack Technique

### Frontend
- **Framework** : Next.js 16 (App Router)
- **UI & Components** : Shadcn UI (Radix UI), Tailwind CSS
- **Gestion de formulaires** : React Hook Form + Zod
- **Data Fetching** : TanStack React Query v5
- **Animations** : Framer Motion & CSS Transitions

### Backend
- **Framework** : Spring Boot 4
- **Persistance** : Spring Data JPA / Hibernate
- **Base de données** : PostgreSQL avec extension `pgvector`
- **Stockage** : Disque local (Chemins absolus indexés en base)

## ⚙️ Fonctionnement Global

Le pipeline de recherche par similarité s'articule autour d'un flux de données bidirectionnel optimisé et sécurisé, fonctionnant en deux passes (Retrieval & Reranking) :

1. **Upload & Paramétrage (Frontend)** : L'utilisateur sélectionne une image source depuis l'interface Next.js et configure ses filtres (taille de l'échantillon candidat, limite de résultats finale, et activation du re-ranking).
2. **Transfert Sécurisé (Proxy API)** : Le fichier est capturé, reconditionné dans un objet `FormData` natif par une route Next.js, puis expédié au serveur Java.
3. **Extraction & Vectorisation (Backend)** : Spring Boot réceptionne l'image et la convertit en vecteur mathématique (embedding) représentant ses caractéristiques visuelles.
4. **Recherche Vectorielle Rapide (PostgreSQL)** : Ce vecteur est comparé à l'ensemble du dataset indexé. Grâce à l'extension `pgvector`, le système effectue une recherche approximative (KNN/ANN) pour extraire un premier échantillon de candidats (défini par le `candidateSize`).
5. **Re-ranking / Ré-ordonnancement (Backend)** : Si l'option est activée, le backend applique un algorithme de précision (souvent plus coûteux en ressources) uniquement sur cet échantillon de candidats. Cela permet d'affiner les scores de similarité et de réorganiser la liste pour garantir les résultats les plus pertinents en tête, avant de tronquer la liste selon la `limit`.
6. **Résolution des UUIDs** : Le backend retourne au frontend la liste finale contenant les scores de pertinence affinés et les identifiants uniques (UUID) des images, masquant ainsi l'arborescence du serveur.
7. **Streaming des Fichiers** : Pour chaque résultat, le navigateur interroge le proxy Next.js (`/api/images/[uuid]`). Le backend Java lit le chemin physique absolu associé à cet UUID en base de données et streame le flux binaire de l'image.
8. **Affichage Dynamique** : Les images sont révélées sur l'interface Shadcn UI sous forme de grille, accompagnées d'une jauge de progression animée illustrant le score de similarité.

## 🧠 Modèles d'Intelligence Artificielle (CLIP)

Le backend requiert un modèle d'IA pré-entraîné pour extraire les caractéristiques visuelles des images et générer les vecteurs (embeddings). L'application est configurée pour utiliser le modèle **CLIP** (Contrastive Language-Image Pretraining).

En raison de leur taille (souvent plusieurs centaines de mégaoctets), ces modèles ne sont pas versionnés sur le dépôt Git.

### Instructions d'installation :

1. Rendez-vous sur la plateforme [Hugging Face](https://huggingface.co/).
2. Recherchez et téléchargez le modèle CLIP compatible avec l'implémentation Java (par exemple un modèle exporté au format `.onnx` ou `.pt`).
3. Placez les fichiers du modèle téléchargé directement dans le dossier `models/` situé à la racine du projet backend.

> **Note :** Le dossier `models/` est ignoré par Git (à l'exception de son fichier `.gitkeep` qui préserve la structure du dossier) pour éviter de saturer l'historique du dépôt avec des fichiers binaires lourds.