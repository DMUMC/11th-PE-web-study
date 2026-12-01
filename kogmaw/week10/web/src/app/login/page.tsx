import { Suspense } from "react";
import { LoginPage } from "../../views/auth/login-page";
import { GuestOnly } from "../guest-only";
export default function Page() { return <GuestOnly><Suspense fallback={<p>불러오는 중...</p>}><LoginPage /></Suspense></GuestOnly>; }
