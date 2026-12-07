import type { Metadata } from "next";
import { cacheLife } from "next/cache";
import { notFound } from "next/navigation";
import { Suspense } from "react";
import { movieApi } from "../../../api";
import { MovieDetailPage } from "../../../views/movies/movie-detail-page";

// routes/movies.$movieId.tsx → app/movies/[movieId]/page.tsx
// useParams 대신 Server Component가 params(Promise)를 await해서 읽어요.
interface MovieDetailRouteProps {
  params: Promise<{ movieId: string }>;
}

// 서버에서 TMDB 상세를 읽어요. 같은 영화는 캐시해서 generateMetadata와 페이지가 한 번만 요청해요.
async function getMovie(movieId: number) {
  "use cache";
  cacheLife("hours");
  return movieApi.getMovieDetail(movieId);
}

function parseMovieId(value: string) {
  const movieId = Number(value);
  return Number.isInteger(movieId) && movieId > 0 ? movieId : null;
}

// 탭 제목/설명을 영화 정보로 채워요. (예: "파이트 클럽 | UMCine")
export async function generateMetadata({ params }: MovieDetailRouteProps): Promise<Metadata> {
  const movieId = parseMovieId((await params).movieId);
  const movie = movieId ? await getMovie(movieId) : null;
  if (!movie) return { title: "영화를 찾을 수 없어요" };
  return { title: movie.title, description: movie.overview || movie.tagline };
}

export default function Page({ params }: MovieDetailRouteProps) {
  return (
    <Suspense fallback={<main>영화를 불러오는 중이에요.</main>}>
      <MovieDetailScreen params={params} />
    </Suspense>
  );
}

async function MovieDetailScreen({ params }: MovieDetailRouteProps) {
  const movieId = parseMovieId((await params).movieId);
  if (!movieId) notFound();

  const movie = await getMovie(movieId);
  if (!movie) notFound();

  return <MovieDetailPage movie={movie} />;
}
