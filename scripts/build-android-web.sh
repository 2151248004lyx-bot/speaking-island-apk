#!/usr/bin/env bash
# 把 Next.js 前端导出成静态站点，放进 Android 工程的 assets/www。
# 用法：scripts/build-android-web.sh
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

TARGET="android/app/src/main/assets/www"

echo "==> 安装依赖"
npm ci --no-audit --no-fund

echo "==> 静态导出（临时移出 app/api，服务端路由无法导出）"
if [ -d app/api ]; then
  mv app/api _api_hold
  trap 'mv _api_hold app/api 2>/dev/null || true' EXIT
fi
STATIC_EXPORT=1 NEXT_TELEMETRY_DISABLED=1 npx next build

echo "==> 拷贝静态文件到 $TARGET"
rm -rf "$TARGET"
mkdir -p "$TARGET"
cp -a out/. "$TARGET"/

echo "==> 完成，共 $(find "$TARGET" -type f | wc -l) 个文件，$(du -sh "$TARGET" | cut -f1)"