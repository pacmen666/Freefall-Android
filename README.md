# FreeFall

**手机上的 AI 智能体：看懂屏幕、替你点击和输入，喊一声“高级搜索魔法”就能用语音使唤。**
**An AI agent for your Android phone: it reads the screen, taps and types for you, and wakes up when you say “高级搜索魔法”.**

[中文](#中文) · [English](#english) · [⬇️ Download APK](https://github.com/pacmen666/Freefall-Android/releases/latest)

---

## 中文

### 这是什么

FreeFall 是一个安卓应用，思路类似 OpenAI 的 Skydive（ChatGPT 桌面端的“电脑操作”功能），但跑在手机上。你说出或输入要做的事，例如“打开淘宝搜索耐克男鞋，挑一双 160 元左右的加入购物车”，它会反复“看屏幕 → 问 AI 下一步 → 点击 / 滑动 / 输入”，直到完成，再用文字和语音告诉你结果。

做它的初衷，是让**不识字的老人**也能靠说话使用智能手机。

### 主要功能

- **操作任意应用**：通过系统无障碍服务截图、读取界面元素、点击、滑动、输入文字、打开应用。微信、QQ 这类定制输入框也能输入。
- **AI 可自选**：支持任何 OpenAI 兼容接口（预置 DeepSeek、通义千问、豆包、智谱、Kimi、OpenAI、Claude、Gemini、OpenRouter、本地模型）。
- **更快、更省钱**：AI 能一次规划多步；屏幕稳定就继续，不死等；成功过的任务会记住路线，再做时几乎不调用 AI。
- **离线语音**：喊“高级搜索魔法”唤醒，支持普通话和英语，全部在手机本地处理（sherpa-onnx）。也可以用控制中心开关或桌面快捷方式。
- **安全设计**：付款、转账、删除前一定先问你；验证码交给你亲自完成；“加入购物车”“发送”等不会重复做；密码和验证码由你自己输入；顶部悬浮条随时可以“停止”。
- **透明**：显示 API 余额和用量；“复制运行记录”可以看到 AI 每一步的想法和结果。

### 当前状态

- 版本 **0.3.0**，在 Redmi K70 Ultra（Android 14 / HyperOS）上测试，主力模型 DeepSeek `deepseek-flash`。
- 微信、QQ 发消息，淘宝搜索加购，验证码交接：已在真机验证。
- 离线语音：已在电脑上用同一份代码验证；**真机上的麦克风、常驻通知、快捷开关尚待测试**。
- 完整的开发过程、技术细节和计划见 [`docs/Freefall-开发日志.docx`](docs/Freefall-开发日志.docx)。

### 安装与设置（手机）

1. 安装 APK（安卓 11 及以上，arm64 手机）。
2. 首页点“去开启”，在无障碍设置里打开“Freefall 手机智能体”。小米/红米若提示“受限设置”：应用信息 → 右上角 ⋮ → 允许受限设置。
3. 点“设置”，选择 AI 平台，填 API Key 和模型名，点“测试连接”。
4. 点首页下方“防止被关闭”，按步骤设置一次，避免系统把服务关掉。
5. 想用语音：点“语音唤醒”，允许麦克风；第一次需要约 10 秒准备语音模型。

### 自己编译

不需要 Android Studio / Gradle，用 Debian/Ubuntu 软件源里的工具即可：

```bash
sudo apt-get install aapt android-framework-res android-sdk-platform-23 dalvik-exchange apksigner zipalign default-jdk
./scripts/fetch_speech_assets.sh                     # 首次：下载约 260MB 语音模型和原生库（不放进 git）
KEYSTORE=~/keys/release.jks KS_PASS=你的口令 VER=0.3.1 VC=13 ./build.sh
# 输出 build/Freefall.apk
```

- 代码用 Java 8 语法编写，以 API 23 的 `android.jar` 编译，**不能用 lambda**（dx 不支持）；API 24 以上的功能用反射调用。
- **签名密钥不在仓库里。** 想覆盖安装已有的 FreeFall，必须用原来的密钥；没有提供密钥时，脚本会生成新密钥，这时需要先卸载旧版本。

### 目录结构

```
src/com/freefall/agent/   应用代码（Agent 循环、无障碍服务、语音、界面）
src/com/k2fsa/sherpa/onnx/ sherpa-onnx 官方 Java 接口（Apache-2.0，见 THIRD_PARTY_NOTICES.md）
stubs/                     只用于编译的占位类，不打包
res/                       资源与无障碍、快捷方式配置
scripts/                   语音模型和原生库下载脚本
tools/icon.py              生成应用图标
docs/                      开发日志
```

---

## English

### What it is

FreeFall is an Android app in the spirit of OpenAI’s Skydive (computer use in the ChatGPT desktop app), but for your phone. Say or type a task, e.g. *“open Taobao, search for Nike men’s shoes, pick a pair around ¥160 and add it to the cart”*, and it loops **look at the screen → ask the AI for the next step → tap / swipe / type** until the task is done, then reports back in text and speech.

The goal behind it: let **elderly people who cannot read** use a smartphone just by talking.

### Features

- **Operates any app** through an Android accessibility service: screenshots, UI element tree, gestures, text input (including custom chat boxes such as WeChat and QQ), launching apps.
- **Bring your own AI**: any OpenAI-compatible endpoint (presets for DeepSeek, Qwen, Doubao, GLM, Kimi, OpenAI, Claude, Gemini, OpenRouter, local models).
- **Fast and cheap**: multi-step plans per AI call, event-driven waits instead of fixed delays, and remembered routes that replay successful tasks almost without the AI.
- **Offline voice**: wake word “高级搜索魔法”, Mandarin and English recognition, all on-device (sherpa-onnx). Also a quick-settings tile and a home-screen shortcut.
- **Safety by design**: asks before paying, transferring or deleting; hands CAPTCHAs to you; never repeats one-shot actions like “add to cart” or “send” silently; you type passwords and codes yourself; a status-bar pill can stop it at any time.
- **Transparent**: API balance and token usage, plus a copyable run log of every step’s reasoning and result.

### Status

- Version **0.3.0**, tested on a Redmi K70 Ultra (Android 14 / HyperOS) with DeepSeek `deepseek-flash`.
- Verified on the phone: WeChat/QQ messaging, Taobao search + add to cart, CAPTCHA hand-off.
- Offline voice: verified on a desktop JVM with the same code and native library; **on-device microphone, notification and tile still need testing**.
- Full history, technical details and roadmap (Chinese): [`docs/Freefall-开发日志.docx`](docs/Freefall-开发日志.docx).

### Setup on the phone

1. Install the APK (Android 11+, arm64).
2. Tap “去开启” and enable “Freefall 手机智能体” in Accessibility. On Xiaomi/Redmi, if it says *restricted setting*: App info → ⋮ → Allow restricted settings.
3. Open Settings, pick a provider, enter API key and model, tap “测试连接” (test connection).
4. Follow “防止被关闭” (keep-alive) once so the system doesn’t kill the service.
5. For voice, tap “语音唤醒” and allow the microphone; the first start prepares the models (~10 s).

### Build it yourself

No Android Studio or Gradle; Debian/Ubuntu packages are enough:

```bash
sudo apt-get install aapt android-framework-res android-sdk-platform-23 dalvik-exchange apksigner zipalign default-jdk
./scripts/fetch_speech_assets.sh                     # first time: ~260 MB of speech models + native libs (not in git)
KEYSTORE=~/keys/release.jks KS_PASS=your-password VER=0.3.1 VC=13 ./build.sh
# output: build/Freefall.apk
```

- Java 8 source compiled against the API 23 `android.jar`; **no lambdas** (dx can’t handle them); newer APIs are called via reflection.
- **The signing key is not in the repo.** To update an installed FreeFall you must sign with the original key; without one the script generates a new key and the old app must be uninstalled first.

### Layout

```
src/com/freefall/agent/    app code (agent loop, accessibility service, voice, UI)
src/com/k2fsa/sherpa/onnx/ official sherpa-onnx Java API (Apache-2.0, see THIRD_PARTY_NOTICES.md)
stubs/                     compile-only stubs, not packaged
res/                       resources, accessibility and shortcut config
scripts/                   speech model / native library download
tools/icon.py              app icon generator
docs/                      development log
```

---

## License

FreeFall is released under the [Apache License 2.0](LICENSE). Third-party components and speech models keep their own licenses; see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

FreeFall 以 [Apache 2.0](LICENSE) 协议开源。第三方组件和语音模型遵循各自的许可证，见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。

If FreeFall helps you or someone in your family, a ⭐ star means a lot.

