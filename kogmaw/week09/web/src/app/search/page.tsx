import { Suspense } from "react";
import { SearchPage } from "../../views/movies/search-page";
export default function Page() { return <Suspense fallback={<p>불러오는 중...</p>}><SearchPage /></Suspense>; }
