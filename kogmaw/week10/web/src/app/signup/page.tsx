import { Suspense } from "react";
import { SignupPage } from "../../views/auth/signup-page";
import { GuestOnly } from "../guest-only";
export default function Page() { return <GuestOnly><Suspense fallback={<p>불러오는 중...</p>}><SignupPage /></Suspense></GuestOnly>; }
