import Image from "next/image";
import Link from "next/link";
import type { MovieDetail } from "../../types/movie";
import { FavoriteButton, MyRatingSection } from "./movie-detail-actions";

// Server Component: 영화 정보는 서버에서 TMDB로 읽어 HTML로 만들어 보내요.
// 클릭/로그인 상태가 필요한 즐겨찾기 버튼과 내 평점만 Client Component로 분리했어요.
export function MovieDetailPage({ movie }: { movie: MovieDetail }) {
  return (
    <main>
      {movie.backdropPath && (
        <Image src={movie.backdropPath} alt="" aria-hidden="true" width={1280} height={720} priority />
      )}
      <Link href="/">영화 목록</Link>
      {movie.posterPath && (
        <Image src={movie.posterPath} alt={`${movie.title} 포스터`} width={300} height={450} />
      )}
      <h1>{movie.title}</h1>
      <FavoriteButton movieId={movie.id} />
      <p>{movie.originalTitle}</p>
      <p>{movie.releaseDate}</p>
      <p>{movie.genres.join(" · ")}</p>
      <p>{movie.runtime ?? "상영 시간 정보가 없어요."}</p>
      <h2>{movie.tagline}</h2>
      <p>{movie.overview}</p>
      <MyRatingSection movieId={movie.id} />
    </main>
  );
}
