import { create } from "zustand";
import { createJSONStorage, persist } from "zustand/middleware";

interface AuthState {
  accessToken: string | null;
  nickname: string | null;
  setAuth: (accessToken: string, nickname: string) => void;
  setNickname: (nickname: string) => void;
  clearAuth: () => void;
}

// 로그인 응답의 accessToken을 저장해 두고, 회원 서버 요청마다 꺼내 써요.
export const useAuthStore = create<AuthState>()(
  persist(
    (set) => ({
      accessToken: null,
      nickname: null,
      setAuth: (accessToken, nickname) => set({ accessToken, nickname }),
      setNickname: (nickname) => set({ nickname }),
      clearAuth: () => set({ accessToken: null, nickname: null }),
    }),
    {
      name: "umcine-auth-store",
      storage: createJSONStorage(() => localStorage),
      // 서버에는 localStorage가 없어요. 서버 렌더와 브라우저 첫 렌더를 똑같이(로그아웃 상태) 맞추고,
      // 브라우저에서 hydration이 끝난 뒤 StoreHydrator가 rehydrate()로 저장된 값을 읽어요.
      skipHydration: true,
    },
  ),
);
