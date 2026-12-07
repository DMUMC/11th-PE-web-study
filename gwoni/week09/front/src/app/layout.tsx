import type { Metadata } from "next";
import type { ReactNode } from "react";
import Header from "../components/header";
import Providers from "../providers/providers";
import "../index.css";

// index.html의 <title>, <link rel="icon"> → metadata
export const metadata: Metadata = {
  title: {
    default: "UMCine",
    template: "%s | UMCine",
  },
  description: "TMDB 영화 정보를 보고 평점과 즐겨찾기를 남기는 UMC 영화 서비스",
  icons: { icon: "/favicon.svg" },
};

// __root.tsx (Header + Outlet) → 모든 페이지가 공유하는 Root Layout
export default function RootLayout({ children }: { children: ReactNode }) {
  return (
    <html lang="ko">
      <body>
        <Providers>
          <Header />
          {children}
        </Providers>
      </body>
    </html>
  );
}
