import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  // 예제 프로젝트(create-next-app 16.4 기본값)와 같은 설정
  cacheComponents: true,
  partialPrefetching: true,
  turbopack: {
    rules: {
      // Vite의 @tailwindcss/vite 플러그인 대신 Turbopack 로더로 Tailwind를 처리해요.
      "*.css": {
        loaders: ["@tailwindcss/turbopack"],
        as: "*.css",
      },
    },
  },
  images: {
    // next/image로 TMDB 포스터/배경 이미지를 최적화하려면 외부 도메인을 허용해야 해요.
    remotePatterns: [
      {
        protocol: "https",
        hostname: "image.tmdb.org",
        pathname: "/t/p/**",
      },
    ],
  },
};

export default nextConfig;
