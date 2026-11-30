import { useSyncExternalStore } from "react";
import { useAuthStore } from "./auth-store";

const subscribe = (onChange: () => void) => useAuthStore.persist.onFinishHydration(onChange);
const getSnapshot = () => useAuthStore.persist.hasHydrated();
// 서버에서는 localStorage를 읽을 수 없으니 항상 "아직 안 읽음"
const getServerSnapshot = () => false;

// localStorage의 토큰을 다 읽었는지. 읽기 전에는 토큰이 없어도 로그아웃으로 판단하면 안 돼요.
export function useAuthHydrated() {
  return useSyncExternalStore(subscribe, getSnapshot, getServerSnapshot);
}
