// Vite의 import.meta.env.VITE_* → Next.js의 process.env.NEXT_PUBLIC_*
// NEXT_PUBLIC_ 값은 빌드할 때 코드에 그대로 박혀서 서버/브라우저 양쪽에서 읽을 수 있어요.
// (process.env[name]처럼 동적으로 읽으면 브라우저 번들에 들어가지 않으니 꼭 그대로 적어요.)
const tmdbApiBaseUrl = process.env.NEXT_PUBLIC_TMDB_API_BASE_URL;
const tmdbAccessToken = process.env.NEXT_PUBLIC_TMDB_ACCESS_TOKEN;

if (!tmdbApiBaseUrl || !tmdbAccessToken) {
  throw new Error("TMDB 환경 변수가 필요해요.");
}

export const env = {
  tmdbApiBaseUrl,
  tmdbAccessToken,
  apiBaseUrl: process.env.NEXT_PUBLIC_API_BASE_URL || "",
};
