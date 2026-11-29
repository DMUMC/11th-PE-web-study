import type { Metadata } from "next";
import type { ReactNode } from "react";
import Header from "../components/layout/header";
import { Providers } from "./providers";
import "../index.css";
import "../views/auth/mission-auth.css";
export const metadata: Metadata = { title: "UMCine", description: "영화를 둘러보고 평점과 즐겨찾기를 관리하세요." };
export default function RootLayout({ children }: { children: ReactNode }) {
  return <html lang="ko"><body><Providers><Header />{children}</Providers></body></html>;
}
