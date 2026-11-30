import type { ReactNode } from "react";
import { AuthGuard } from "../../components/auth-guard";

// (protected) 폴더는 URL에 들어가지 않는 Route Group (TanStack Router와 같은 문법)
// 이 Layout 아래 페이지(/my, /my/edit)는 로그인해야 볼 수 있어요.
export default function ProtectedLayout({ children }: { children: ReactNode }) {
  return <AuthGuard>{children}</AuthGuard>;
}
