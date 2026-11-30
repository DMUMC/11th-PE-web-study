"use client";

import { useQuery } from "@tanstack/react-query";
import Image from "next/image";
import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { useState, type SubmitEvent } from "react";
import { movieApi } from "../../api";
import { useBookmarkStore } from "../../stores/bookmark-store";

// TanStack Router의 validateSearch + useSearch → Next.js의 useSearchParams
// useSearchParams는 요청마다 달라지는 값이라 page.tsx에서 <Suspense>로 감싸요.
export function SearchPage() {
  const searchParams = useSearchParams();
  const query = searchParams.get("query") ?? undefined;
  const router = useRouter();
  const [searchText, setSearchText] = useState(query ?? "");
  const bookmarkedIds = useBookmarkStore((state) => state.bookmarkedIds);
  const toggleBookmark = useBookmarkStore((state) => state.toggleBookmark);

  // 뒤로 가기 등으로 주소의 query가 바뀌면 입력창도 맞춰요.
  // (eslint-config-next의 react-hooks 규칙: effect 안의 setState 대신 렌더 중에 이전 값과 비교)
  const [prevQuery, setPrevQuery] = useState(query);
  if (query !== prevQuery) {
    setPrevQuery(query);
    setSearchText(query ?? "");
  }

  const normalizedQuery = query?.trim() ?? "";

  const searchQuery = useQuery({
    queryKey: ["movies", "search", { query: normalizedQuery }],
    queryFn: () => movieApi.searchMovies(normalizedQuery),
    enabled: normalizedQuery.length > 0,
  });

  const moviePage = searchQuery.data;

  function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault();
    const nextQuery = searchText.trim();
    // navigate({ search: { query } }) → URLSearchParams로 주소를 직접 만들어 이동
    router.push(nextQuery ? `/search?${new URLSearchParams({ query: nextQuery })}` : "/search");
  }

  return (
    <main>
      <h1>영화 검색</h1>
      <form onSubmit={handleSubmit}>
        <input
          aria-label="검색어"
          value={searchText}
          onChange={(event) => setSearchText(event.target.value)}
        />
        <button type="submit">검색</button>
      </form>

      {!normalizedQuery ? (
        <p>검색어를 입력해 주세요.</p>
      ) : searchQuery.isLoading ? (
        <p>검색 결과를 불러오는 중이에요.</p>
      ) : searchQuery.isError ? (
        <p>{searchQuery.error.message}</p>
      ) : !moviePage ? null : (
        <>
          <h2>‘{query}’ 검색 결과</h2>
          <p>영화 {moviePage.totalResults}편</p>
          {moviePage.movies.length === 0 ? (
            <p>검색 결과가 없어요.</p>
          ) : (
            <ul>
              {moviePage.movies.map((movie) => (
                <li key={movie.id}>
                  {movie.posterPath && (
                    <Image
                      src={movie.posterPath}
                      alt={`${movie.title} 포스터`}
                      width={200}
                      height={300}
                    />
                  )}
                  <h3>{movie.title}</h3>
                  <p>{movie.originalTitle}</p>
                  <p>{movie.releaseDate}</p>
                  <p>{movie.overview}</p>
                  <button type="button" onClick={() => toggleBookmark(movie.id)}>
                    <Image
                      src={
                        bookmarkedIds.includes(movie.id)
                          ? "/icons/bookmark.svg"
                          : "/icons/bookmark-outline.svg"
                      }
                      alt={bookmarkedIds.includes(movie.id) ? "찜 해제" : "찜하기"}
                      width={24}
                      height={24}
                    />
                  </button>
                  <Link href={`/movies/${movie.id}`}>상세 보기</Link>
                </li>
              ))}
            </ul>
          )}
        </>
      )}
    </main>
  );
}
