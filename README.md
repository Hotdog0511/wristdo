# 腕办 Wristdo
## 独立的待办，专注的呈现。

### 专为手腕而生。
没有冗余的语音交互，不依赖旋转表冠。纯粹基于 368x448 的方寸屏幕，为你提供最标准的触控体验。

### 原生，且独立。
基于 Android 8.1 (API 27) 打造，无 GMS 依赖。拥抱原生通知渠道机制。

#### 构建与侧载
```bash
# 构建
./gradlew assembleDebug
# 产物位于 app/build/outputs/apk/debug/app-debug.apk

# 侧载安装
adb install -r app-debug.apk
#Version 1.2
