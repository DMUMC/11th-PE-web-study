import type { Metadata } from "next";
import { Suspense } from "react";
import { SearchPage } from "../../views/movies/search-page";

export const metadata: Metadata = { title: "영화 검색" };

// routes/search.tsx → app/search/page.tsx ( /search?query= )
// SearchPage가 useSearchParams로 요청마다 다른 값을 읽으므로 Suspense 경계 안에 둬요.
export default function Page() {
  return (
    <Suspense fallback={<main>검색 화면을 준비하는 중이에요.</main>}>
      <SearchPage />
    </Suspense>
  );
}
