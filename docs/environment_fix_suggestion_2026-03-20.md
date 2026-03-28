# 环境修复建议（2026-03-20）

## 1. 结论
- 当前环境 **未完全就绪**，暂不进入任务开发阶段。
- 主要阻塞：
  - `gradle -v` 默认执行失败（native library 初始化失败）。
  - `adb version` 执行失败（无法写入 `C:\Users\CodexSandboxOffline\.android`）。

## 2. 已安装且版本可用
- Git：`2.44.0.windows.1`
- JDK：`17.0.18`（`java`/`javac` 可用）
- Android SDK：
  - `cmdline-tools;latest`（20.0）
  - `platform-tools`（37.0.0）
  - `build-tools;34.0.0`、`build-tools;36.1.0`
  - `platforms;android-34`、`platforms;android-36.1`
- Python：`3.12.7`，pip：`24.2`
- Node.js：`v20.17.0`，npm：`10.8.2`

## 3. 待修复项

### 3.1 Gradle 默认不可用
- 现象：`gradle -v` 报错 `Failed to load native library 'native-platform.dll'`。
- 诊断：设置本地 `GRADLE_USER_HOME` 后可正常执行 `gradle -v`。
- 处理结论：属于环境变量与用户目录权限问题，可修复。

### 3.2 adb 不可用
- 现象：`adb version` 报错 `Cannot mkdir 'C:\\Users\\CodexSandboxOffline\\.android': Permission denied`。
- 诊断：设置 `ANDROID_USER_HOME`、`ANDROID_SDK_HOME`、`HOME` 后仍失败。
- 处理结论：属于当前执行账户目录权限问题，需在真实用户会话中修复或调整权限。

## 4. 修复命令（Windows PowerShell）

### 4.1 修复 Gradle 运行目录
```powershell
setx GRADLE_USER_HOME "D:\tools\gradle-user-home"
```

可选（当前会话立即生效）：
```powershell
$env:GRADLE_USER_HOME="D:\tools\gradle-user-home"
New-Item -ItemType Directory -Force $env:GRADLE_USER_HOME | Out-Null
```

### 4.2 配置 Android 与 Java 环境变量
```powershell
setx JAVA_HOME "C:\Program Files\Java\jdk-17.0.18"
setx ANDROID_HOME "D:\tools\Android-sdk"
setx ANDROID_SDK_ROOT "D:\tools\Android-sdk"
```

确保 PATH 包含：
```text
%JAVA_HOME%\bin
%ANDROID_SDK_ROOT%\platform-tools
%ANDROID_SDK_ROOT%\cmdline-tools\latest\bin
%GRADLE_HOME%\bin
```

### 4.3 adb 权限修复建议
1. 在真实用户环境（非受限沙箱账户）执行：
```powershell
mkdir "$env:USERPROFILE\.android" -Force
```
2. 校验当前用户对该目录具备读写权限。
3. 如企业策略限制，申请放开该目录写权限或改为可写用户目录执行开发会话。

## 5. 验证命令
```powershell
git --version
java -version
javac -version
gradle -v
sdkmanager --version
adb version
python --version
node --version
npm --version
```

## 6. 通过标准
- `gradle -v` 正常返回版本信息且无 native library 错误。
- `adb version` 正常返回版本信息。
- Java / Android SDK / Python / Node / Git 命令均可执行。

## 7. 执行策略
- 修复完成前：仅进行环境文档维护，不进入 Task-01 开发。
- 修复完成后：从 `docs/tasks/task_01_project_scaffold.md` 按顺序执行单任务开发。
