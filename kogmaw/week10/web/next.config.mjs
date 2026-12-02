const backend = process.env.BACKEND_API_URL || "http://localhost:8080";
const url = new URL(backend);
if (!["http:", "https:"].includes(url.protocol) || url.username || url.password || url.search || url.hash || url.pathname !== "/") {
  throw new Error("BACKEND_API_URL must be an HTTP(S) origin, such as http://EC2_IP:8080");
}
if (process.env.VERCEL && !process.env.BACKEND_API_URL) {
  throw new Error("Set BACKEND_API_URL in Vercel before deploying.");
}
export default {
  async rewrites() {
    return [{ source: "/api/:path*", destination: `${url.origin}/:path*` }];
  },
};
