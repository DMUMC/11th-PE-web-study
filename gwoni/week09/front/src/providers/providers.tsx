"use client";

import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { useEffect, useState, type ReactNode } from "react";
import { useAuthStore } from "../stores/auth-store";
import { useBookmarkStore } from "../stores/bookmark-store";

// 기존 main.tsx에서 RouterProvider를 감싸던 QueryClientProvider를 Client Component로 옮겨요.
// (Context Provider는 Server Component인 layout.tsx에서 바로 쓸 수 없어요.)
export default function Providers({ children }: { children: ReactNode }) {
  // 모듈 최상단에서 new QueryClient()를 하면 서버에서 요청끼리 캐시를 공유하게 돼요.
  // useState로 컴포넌트(브라우저 탭/요청)마다 하나씩 만들어요.
  const [queryClient] = useState(() => new QueryClient());

  return (
    <QueryClientProvider client={queryClient}>
      <StoreHydrator />
      {children}
    </QueryClientProvider>
  );
}

// useEffect는 브라우저에서만 실행돼요 → 여기서 localStorage를 읽어 store를 채워요.
function StoreHydrator() {
  useEffect(() => {
    useAuthStore.persist.rehydrate();
    useBookmarkStore.persist.rehydrate();
  }, []);
  return null;
}
