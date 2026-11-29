import { Suspense } from "react";
import { ProfilePage } from "../../views/profile/profile-page";
export default function Page() { return <Suspense fallback={<p>불러오는 중...</p>}><ProfilePage /></Suspense>; }
