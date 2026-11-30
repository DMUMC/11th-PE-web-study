import type { Metadata } from "next";
import { MyInfoPage } from "../../../views/my/my-info-page";

export const metadata: Metadata = { title: "내 정보" };

export default function Page() {
  return <MyInfoPage />;
}
