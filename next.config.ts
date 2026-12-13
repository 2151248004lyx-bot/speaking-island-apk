import type { NextConfig } from "next";

// STATIC_EXPORT=1 时输出纯静态站点，供 Android WebView 从本地 assets 加载。
// 该模式下 app/api 路由需临时移出（服务端接口无法静态导出）。
const staticExport = process.env.STATIC_EXPORT === "1";

const nextConfig: NextConfig = {
  poweredByHeader: false,
  ...(staticExport
    ? {
        output: "export" as const,
        trailingSlash: true,
        images: { unoptimized: true },
      }
    : {}),
};

export default nextConfig;