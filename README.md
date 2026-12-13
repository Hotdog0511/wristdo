# 腕办 WristDo 
在安卓手表上运行的独立待办应用。
- 包名：`com.Hottdog.wristdo`
- 目标：Android 8.1 (API 27)，无 GMS，屏幕 368x448。

## 构建
`./gradlew assembleDebug`
APK 位于 `app/build/outputs/apk/debug/app-debug.apk`。

## 侧载安装
`adb install -r app-debug.apk`
无 adb 时：传输 APK 到手表，在文件管理器中点击安装。

## 已知
- 本应用基于标准触摸屏开发，不依赖旋转表冠和语音服务。
- 原生通知渠道（API 26+），如果系统拦截后台，提醒可能会延迟。
- Version:1.2
