"use client";

import Image from "next/image";
import Link from "next/link";
import { useBookmarkStore } from "../stores/bookmark-store";
import type { Movie } from "../types/movie";

export default function MovieCard({ movie }: { movie: Movie }) {
  const isBookmarked = useBookmarkStore((state) =>
    state.bookmarkedIds.includes(movie.id),
  );
  const toggleBookmark = useBookmarkStore((state) => state.toggleBookmark);

  return (
    <div className="movie-card">
      <Link href={`/movies/${movie.id}`}>
        {movie.posterPath ? (
          <Image src={movie.posterPath} alt={movie.title} width={200} height={300} />
        ) : (
          <div style={{ width: 200, height: 300 }} className="bg-gray-200" />
        )}
      </Link>

      <button type="button" onClick={() => toggleBookmark(movie.id)}>
        <Image
          src={isBookmarked ? "/icons/bookmark.svg" : "/icons/bookmark-outline.svg"}
          alt={isBookmarked ? "찜 해제" : "찜하기"}
          width={24}
          height={24}
        />
      </button>

      <h3>
        <Link href={`/movies/${movie.id}`}>{movie.title}</Link>
      </h3>
      <p>{movie.releaseDate}</p>
    </div>
  );
}
