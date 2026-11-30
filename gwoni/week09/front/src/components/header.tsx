"use client";

import Image from "next/image";
import Link from "next/link";
import { useMyInfoQuery } from "../hooks/use-my-info-query";
import { useAuthStore } from "../stores/auth-store";

// 로그인 상태(zustand)와 내 정보(TanStack Query)를 읽으므로 Client Component
export default function Header() {
  const accessToken = useAuthStore((state) => state.accessToken);
  const meQuery = useMyInfoQuery();

  return (
    <header className="header" style={{ display: "flex" }}>
      <Link href="/">
        <Image src="/icons/movie.svg" alt="" width={24} height={24} />
        <span>UMCine</span>
      </Link>

      <nav>
        <Link href="/">영화</Link>
        <Link href="/search">검색</Link>
        <Link href="/my">내 정보</Link>
      </nav>

      <div>
        <button type="button">
          <Image src="/icons/search.svg" alt="검색" width={20} height={20} />
        </button>
        {/* 로그인 전 → 로그인 링크 / 첫 조회 중 → 로딩 / 그 외 → 마이페이지 */}
        {!accessToken ? (
          <Link href="/login">로그인</Link>
        ) : meQuery.isLoading ? (
          <span className="inline-block h-10 w-24 animate-pulse rounded-lg bg-gray-200" />
        ) : (
          <Link href="/my">마이페이지</Link>
        )}
      </div>
    </header>
  );
}
