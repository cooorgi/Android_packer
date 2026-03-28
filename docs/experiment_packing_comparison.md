# 安卓应用保护实验报告（普通构建 vs 当前项目封装链）

## 1. 实验背景
当前仓库已具备“合法应用保护”相关构建能力（规则治理、资源处理、包封装、签名链骨架、CI Gate）。  
为验证该能力在实际工程中的效果，本次选取一个最小 Android 示例工程，进行 A/B 两组构建并对比产物与可观测指标。

## 2. 实验目标
1. 验证普通 Android 构建产物可正常生成。
2. 验证在同一输入 APK 上，当前项目封装链可稳定产出“封装后工件”。
3. 对比包体、构建时长、包结构变化、可安装性前置条件（签名与 APK 完整性检查）。
4. 在受限环境下，给出启动表现相关的替代观察结果与边界说明。

## 3. 实验对象说明
### 3.1 示例工程（新增）
路径：`experiments/simple-android-app`

特征：
- 单 Activity（`MainActivity`）
- 一个按钮 + 两个文本
- 少量资源（`layout/strings`）
- 可生成 release APK

关键文件：
- `experiments/simple-android-app/app/src/main/java/com/cooorgi/experiment/simpleapp/MainActivity.java`
- `experiments/simple-android-app/app/src/main/res/layout/activity_main.xml`
- `experiments/simple-android-app/app/src/main/res/values/strings.xml`

### 3.2 封装执行工程（新增）
路径：`experiments/protection-runner`

用途：
- 复用当前仓库 `com.cooorgi.protection.build` 插件
- 对 A 组产物执行封装流水线（prepare/rules/string/resource/extract/embed/package/gate）

## 4. 实验环境
- OS：Windows（当前 sandbox 会话）
- JDK：17（`C:\\Program Files\\Java\\jdk-17.0.18`）
- Android SDK：`D:\\tools\\Android-sdk`
  - build-tools：`36.1.0`
  - platform：`android-34`
- Gradle Wrapper：`8.10.2`
- 保护插件：当前仓库 `protection-build`（本地 includeBuild 方式）

注意：
- AGP 可以构建 APK，但会警告 `C:\\Users\\CodexSandboxOffline\\.android` 不可写。
- `adb` 在该受限环境下无法初始化 `.android` 目录，因此无法执行真实设备安装/冷启动计时。

## 5. A 组（普通构建）流程
### 5.1 执行步骤
1. 使用标准 AGP release 构建：
   - `./gradlew.bat -p experiments/simple-android-app clean assembleRelease`
2. 产物签名（便于后续可安装性前置检查）：
   - `apksigner sign ... --out experiments/results/app-release-signed.apk`
3. APK 基础校验：
   - `apksigner verify --verbose`
   - `apkanalyzer manifest application-id/min-sdk`

### 5.2 A 组产物
- 未签名：`experiments/simple-android-app/app/build/outputs/apk/release/app-release-unsigned.apk`
- 已签名：`experiments/results/app-release-signed.apk`

## 6. B 组（封装/加壳组）
### 6.1 执行步骤
1. 在 `experiments/protection-runner` 应用当前保护插件并配置：
   - 输入目录指向 A 组 release APK
   - `signingMode = SIMULATION`
   - `requireAab = false`
2. 执行封装流水线：
   - `./gradlew.bat -p experiments/protection-runner protectionReleasePipeline`
3. 产物签名与校验：
   - `apksigner sign ... --out experiments/results/app-release-protected-signed.apk`
   - `apksigner verify --verbose`
   - `apkanalyzer manifest application-id/min-sdk`

### 6.2 B 组产物
- 封装 APK：  
  `experiments/protection-runner/build/outputs/protection/release/hardened-packages/app-release-unsigned-1.0.0-exp-experiment-b1-balanced.apk`
- 封装签名文件（外置）：  
  `.../app-release-unsigned-1.0.0-exp-experiment-b1-balanced.apk.sig`
- 已签名可分发验证包：  
  `experiments/results/app-release-protected-signed.apk`

## 7. 对比指标与结果
### 7.1 包体积
- A（signed）：`12935` bytes
- B（signed）：`13013` bytes
- 增量：`+78` bytes
- 增幅：`+0.60%`
- B 额外外置 `.sig`：`64` bytes（不计入 APK 本体时仍可单独交付）

### 7.2 启动加载时间 / 首次启动
受限说明：
- 当前环境无法使用 `adb`（系统目录权限限制），因此无法执行设备真实冷启动计时（`am start -W`）。

替代观察（静态代理）：
- `classes.dex` 压缩/未压缩大小 A/B 一致：
  - `dex_uncompressed=2776`
  - `dex_compressed=1387`
- `apkanalyzer dex references`：
  - A：`classes.dex 16`
  - B：`classes.dex 16`

结论（仅限静态代理）：
- 本次封装链未引入额外 dex 方法引用，理论上对首启 CPU class load 压力影响接近 0。
- 该结论不能替代真实设备冷启动耗时结果。

### 7.3 构建产物差异
- A signed 包 entry 数：`9`
- B signed 包 entry 数：`10`
- B 相比 A 新增：
  - `META-INF/protection-hardened.txt`
- dex/so/resources 主体计数：
  - dex：A=1，B=1
  - so：A=0，B=0
  - res：A=1，B=1

### 7.4 运行稳定性 / 安装可行性
- `apksigner verify`：A/B 均通过 v2/v3 签名校验。
- `apkanalyzer manifest`：A/B `applicationId` 和 `minSdk` 一致。
- 真实安装与运行：**本环境无法完成**（`adb` 初始化目录权限受限）。

### 7.5 工程影响
- A 组构建时间：`32.84s`
- B 组封装时间（仅保护流水线）：`25.251s`
- B 总流程时间（从源码构建 + 封装）：`58.091s`
- 相对 A 的额外耗时：约 `+76.89%`（当前实验规模下）

## 8. 数据对比表
| 指标 | A 组（普通构建） | B 组（封装链） | 说明 |
|---|---:|---:|---|
| 构建时长（s） | 32.84 | 58.091（含封装） | B = A + 封装阶段 |
| 封装附加时长（s） | 0 | 25.251 | 仅保护流水线 |
| APK 大小（signed, bytes） | 12935 | 13013 | +78 bytes |
| 大小增幅 | - | +0.60% | 非对抗级开销 |
| APK entry 数 | 9 | 10 | 新增 `META-INF/protection-hardened.txt` |
| dex 数量 | 1 | 1 | 未增加 dex 分片 |
| so 数量 | 0 | 0 | 本次未注入真实 native 载体 |
| 签名校验 | 通过 | 通过 | v2/v3 通过 |
| 设备冷启动实测 | 未测 | 未测 | `adb` 受限 |

## 9. 技术实现说明
### 9.1 本次实验实际使用的技术
1. AGP 标准构建（A 组）
2. 当前项目 `protection-build` 插件流水线（B 组）
   - `ProtectionStageTask`
   - `ValidateObfuscationRulesTask`
   - `GenerateProtectedStringsTask`（本次 profile 关闭）
   - `ProtectResourcesTask`（本次 profile 关闭）
   - `ExtractDexTask` / `EmbedDexToSoTask` / `EmbedDexToResTask`（已接入但本次总开关关闭）
   - `HardenAndSignPackageTask`（本次核心封装动作）
   - `ProtectionCiGateTask`

### 9.2 真实实现 vs 原型能力
真实可执行：
- 标准 APK 构建与签名
- 保护流水线编排、产物命名、报告、门禁
- 包封装工件产出（新增 marker）

原型/占位：
- 本次 B 组签名为 `SIMULATION` 模式（非真实 release keystore 链）
- Dex 嵌入任务当前是工程骨架，未执行“真实类级剥离 + Android 运行时回填”

## 10. 结论
1. 当前项目已可对真实 APK 执行“实验级封装流水线”，并稳定产出可验证工件。
2. 在本次最小样本中，封装带来的 APK 大小增幅很小（0.60%）。
3. 构建链复杂度与时长明显上升（附加约 25s），这是当前保护流水线成本。
4. 由于设备受限，启动性能结论只能基于静态代理，不能替代真实端到端冷启动数据。

## 11. 当前局限
1. 无法在本环境完成 `adb install` 与 `am start -W` 真机计时。
2. B 组未使用真实生产签名链（keystore/apksigner 实签模式）。
3. Dex 嵌入/加载仍处于工程骨架阶段，尚未形成完整“壳层 + loader + 动态恢复”闭环。

## 12. 后续改进建议
1. 在可访问设备的 CI Runner 上补充真实冷启动基准：
   - `adb install`
   - `adb shell am start -W`
   - 多轮统计 P50/P90
2. 将 B 组改为真实签名链（APKSIGNER/JARSIGNER），并纳入密钥治理。
3. 将 Task-17 Dex 嵌入链路接入真实 Android variant 构建（AGP Artifact API）。
4. 增加运行稳定性压测（10 次冷启动、崩溃率、ANR、日志异常率）。

## 13. 关键命令（复现实验）
```powershell
# A 组：普通构建
.\gradlew.bat -p experiments/simple-android-app clean assembleRelease

# B 组：封装流水线
.\gradlew.bat -p experiments/protection-runner protectionReleasePipeline

# 签名与校验
D:\tools\Android-sdk\build-tools\36.1.0\apksigner.bat sign --ks experiments/experiment.keystore --ks-key-alias experiment --ks-pass pass:android --key-pass pass:android --out experiments/results/app-release-signed.apk experiments/simple-android-app/app/build/outputs/apk/release/app-release-unsigned.apk
D:\tools\Android-sdk\build-tools\36.1.0\apksigner.bat sign --ks experiments/experiment.keystore --ks-key-alias experiment --ks-pass pass:android --key-pass pass:android --out experiments/results/app-release-protected-signed.apk experiments/protection-runner/build/outputs/protection/release/hardened-packages/app-release-unsigned-1.0.0-exp-experiment-b1-balanced.apk
D:\tools\Android-sdk\build-tools\36.1.0\apksigner.bat verify --verbose experiments/results/app-release-signed.apk
D:\tools\Android-sdk\build-tools\36.1.0\apksigner.bat verify --verbose experiments/results/app-release-protected-signed.apk
```
