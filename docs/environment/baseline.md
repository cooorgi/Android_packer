# Task-02 开发环境与构建基线

## 1. 目标
- 固化本地与 CI 一致的构建环境，避免“本地可编译、流水线失败”。
- 提供明确的必装依赖、环境变量、验证命令与阻断策略。

## 2. 版本矩阵（基线）

| 类别 | 基线版本 | 用途 | 阻断级别 |
|---|---|---|---|
| JDK | 17 LTS | Java/Gradle 运行时 | P0（缺失阻断） |
| Gradle | 8.10.2（优先 wrapper） | 构建系统 | P0（缺失阻断） |
| Android SDK Platform | android-34 | Android 编译目标平台 | P0（缺失阻断） |
| Android Build-Tools | 34.0.0 | Android 构建工具 | P0（缺失阻断） |
| Android Platform-Tools | 37.0.0+ | `adb` / 调试工具链 | P1（本仓库当前阶段告警） |
| cmdline-tools | latest (20.0+) | SDK 管理与自动化安装 | P0（缺失阻断） |
| Git | 2.40+ | 版本管理 | P0（缺失阻断） |
| Python | 3.10+ | 脚本工具链 | P1（告警） |
| Node.js | 20+ | 可选工具链 | P2（告警） |

## 3. 必装组件与可选组件

### 3.1 必装组件
- JDK 17
- Gradle Wrapper（`gradlew` / `gradlew.bat`）
- Android SDK：
  - `platforms;android-34`
  - `build-tools;34.0.0`
  - `platform-tools`
  - `cmdline-tools;latest`
- Git

### 3.2 可选组件
- Kotlin CLI（通常由 Gradle/AGP 间接提供）
- Python（脚本自动化）
- Node.js（前端或工具链扩展）

## 4. 环境变量规范

必须：
- `JAVA_HOME`
- `ANDROID_SDK_ROOT`
- `PATH` 中包含：
  - `%JAVA_HOME%\bin`
  - `%ANDROID_SDK_ROOT%\platform-tools`
  - `%ANDROID_SDK_ROOT%\cmdline-tools\latest\bin`

建议：
- `GRADLE_USER_HOME` 指向可写目录（避免权限导致 native library 初始化失败）

## 5. Windows 安装命令（参考）

```powershell
winget install --id EclipseAdoptium.Temurin.17.JDK -e
winget install --id Google.AndroidStudio -e
```

Android SDK 组件安装：

```powershell
sdkmanager "platform-tools" "platforms;android-34" "build-tools;34.0.0" "cmdline-tools;latest"
```

## 6. 校验命令与预期

```powershell
git --version
java -version
javac -version
.\gradlew.bat -v
sdkmanager --version
adb version
python --version
node --version
```

预期：
- P0 依赖命令全部可执行。
- 如 `adb` 在受限账户中报权限错误，需在真实开发用户会话修复后再进行联调类任务。

## 7. CI 与本地一致性要求
- CI 使用同一主版本：JDK 17 + Gradle Wrapper 8.10.2 + Android SDK 34。
- CI 通过 `./gradlew clean build` 作为基础门禁。
- 本地执行同命令必须可复现通过。

## 8. 缺失项处理策略
- P0 缺失：直接阻断任务开发与提交。
- P1 缺失：允许继续文档与非联调开发，但需要登记风险并给出修复计划。
- P2 缺失：仅告警，不阻断。
