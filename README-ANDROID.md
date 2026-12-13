# 开口小岛 · Android 安装包

把 [speaking-island](https://github.com/modengsir/speaking-island) 这个 Next.js 网页应用打包成 Android APK。

## 怎么做的

```
Next.js 静态导出 (out/)  →  android/app/src/main/assets/www/
                         →  WebView 通过 https://appassets.androidhost/ 加载
```

壳工程是纯原生 Java（无第三方依赖），`android/app/src/main/java/com/speakingisland/app/MainActivity.java` 用 `shouldInterceptRequest` 把 `https://appassets.androidhost/**` 映射到 assets 目录，好处是保留了安全源语义，`localStorage`、`fetch`、`<audio>` 都能正常工作。

## 离线版能做什么

- ✅ 6 种水果 × 6 种颜色，绘本场景、小熊动效
- ✅ 图卡练习、进度保存、家长空间、导出记录
- ✅ 小熊的固定英文配音（仓库自带 `public/media/voice/v2/*.mp3`）
- ❌ 真实录音识别 / 在线 TTS：需要服务端代理蚂蚁百灵 Ming API，必须有 `MING_API_KEY` 和公网 HTTPS 服务

离线版里 `/api/voice/*` 不存在，应用会自动退回「图卡 + 固定配音」模式，并在页面提示语音连接检查失败——这是预期行为。

## 本地构建

```bash
bash scripts/build-android-web.sh          # 前端静态导出 + 拷进 assets
cd android && ./gradlew assembleRelease    # 需要 UTF-8 JDK17 + Android SDK 35
```

产物：`android/app/build/outputs/apk/release/app-release.apk`

## CI 构建

推送 tag 触发 `.github/workflows/android.yml`，自动签名并发布 Release：

```bash
git tag v0.1.0 && git push origin v0.1.0
```

需要的仓库 secrets：

| Secret | 说明 |
| --- | --- |
| `KEYSTORE_B64` | 签名库 base64（`base64 -w0 release.jks`） |
| `KEYSTORE_PASSWORD` | 签名库口令 |
| `KEY_ALIAS` | 密钥别名 |
| `KEY_PASSWORD` | 密钥口令 |

没有 secrets 时回退 debug 签名，仍可构建出可安装的 APK。

## 做成联网版

部署服务端（GKE / Cloud Run / 任意 Node 主机）后，把 `MainActivity.START_URL` 换成线上地址，并在 `onPermissionRequest` 里放行麦克风，就能用真实语音识别。当前壳里没申请 `RECORD_AUDIO` 权限，离线版不需要。