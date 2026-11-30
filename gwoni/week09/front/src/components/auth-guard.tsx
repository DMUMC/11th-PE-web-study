"use client";

import { useRouter } from "next/navigation";
import { useEffect, type ReactNode } from "react";
import { useAuthStore } from "../stores/auth-store";
import { useAuthHydrated } from "../stores/use-auth-hydrated";

// TanStack Router의 (protected)/route.tsx beforeLoad 대체
// 토큰이 localStorage에 있어서 서버에서는 판단할 수 없어요 → 브라우저에서 읽은 뒤 판단해요.
export function AuthGuard({ children }: { children: ReactNode }) {
  const router = useRouter();
  const hydrated = useAuthHydrated();
  const accessToken = useAuthStore((state) => state.accessToken);

  useEffect(() => {
    if (hydrated && !accessToken) {
      router.replace("/login");
    }
  }, [hydrated, accessToken, router]);

  if (!hydrated || !accessToken) {
    return <main className="mx-auto mt-10 max-w-sm p-4">로그인 정보를 확인하는 중이에요.</main>;
  }
  return children;
}

// login.tsx beforeLoad 대체: 이미 토큰이 있으면 홈으로 보내요. (토큰 유효성은 /members/me가 확인)
export function GuestOnly({ children }: { children: ReactNode }) {
  const router = useRouter();
  const hydrated = useAuthHydrated();
  const accessToken = useAuthStore((state) => state.accessToken);

  useEffect(() => {
    if (hydrated && accessToken) {
      router.replace("/");
    }
  }, [hydrated, accessToken, router]);

  return children;
}
