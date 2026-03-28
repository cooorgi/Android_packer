# Scaffold 说明

## 工程骨架创建时间

本文档记录了工程骨架的创建过程和模块成熟度说明。

## 模块成熟度

| 模块 | 成熟度 | 说明 |
|---|---|---|
| `protection-common` | MVP 必需 | 共享模型与接口，已实现。可直接用于后续开发。|
| `protection-build` | MVP 必需 | Gradle 插件 + 任务链骨架。ExtractDex/SplitDex/Encrypt/Embed 功能可用（PoC 级别）。|
| `protection-runtime` | MVP 必需 | ProtectionSdk 入口、风险检测、完整性校验、DexEmbedManager 骨架可用。|
| `protection-loader` | MVP 必需 | ShellApplication + ShellLoaderCoordinator + LoaderStateMachine 骨架可用。|
| `protection-policy` | MVP 必需 | PolicyEngine、RiskScorer、SecurityLogger、PolicyDistributionManager 骨架可用。|
| `protection-native` | PoC 占位 | JNI 声明存在，无真实 NDK 编译产物。需要 CMake + NDK 环境。|
| `protection-backend` | 后续增强 | HTTP 路由 stub，PolicyService 逻辑可测试。需要接入 Ktor/Spring。|
| `sample-app` | MVP 必需 | Android Application 接入示例，需要 Android SDK 才能编译。|
| `qa-lab` | MVP 必需 | 全链路 smoke test（纯 JVM，无 Android 依赖）。|

## 接口与占位实现说明

### 纯接口（无实现）
- `IntegrityChecker` — 由 `LocalIntegrityChecker` 在运行时实现，需要 Android Context
- `RiskDetector` — 由各 Detector 实现，部分信号需要 Android API
- `PolicyEvaluator` — 由 `PolicyEngine` 实现

### PoC 占位（有骨架，无完整逻辑）
- `ExtractDexTask` — 复制第一个 dex，非类级别提取（T19 完成后升级）
- `HardenAndSignPackageTask` — apksigner 调用路径已写，未端到端测试
- `NativeBridge` — JNI 声明存在，native 函数未实现
- `ShellLoaderCoordinator` — 生命周期挂钩已写，ClassLoader 注入为 stub
- `DexEmbedManager` — 资产读取框架存在，解密与加载为 stub

### 后续增强项
- `AndroidVariantBridge` — AGP Variant API 已桥接，variant dex 目录解析需要真实 Android 项目验证
- `PolicyDistributionManager` — 远程拉取流程骨架存在，需要真实后端 URL
- `SecurityLogger` — 日志框架存在，离线缓存与上报需要补全
- `protection-backend` — 整个后端需要接入 Ktor + 数据库

## 后续增强建议（优先级顺序）

1. **T19 DexExtractionEngine** — 实现真正的类级别 DEX 剥离（需引入 dexlib2 或 smali 库）
2. **T22 NativeCarrierAssemblerTask** — 构建真实 .so 载体（NDK + JNI 闭环）
3. **T25 内存直加载** — 去掉 DexEmbedManager 的临时文件落盘，改为 InMemoryDexClassLoader
4. **T26 完整状态机** — ShellLoaderCoordinator 接入完整 LoaderStateMachine 状态流转
5. **T27 完整性链增强** — 三阶段校验（启动前/加载中/加载后）
6. **T28 风险-策略联动** — 运行时风险评分直接驱动 ClassLoader 加载策略
7. **T29 APK 回注闭环** — DexCarrierInjector 将产物 ZIP 注回 APK，完成真实打包链路
8. **T16 后端服务** — 接入 Ktor，添加 `/policy`、`/integrity`、`/risk` 路由与 PostgreSQL

## 最小 Smoke Test 清单

当前阶段应至少通过以下测试：

| 测试 | 模块 | 类型 |
|---|---|---|
| `ModelSmokeTest` | `protection-common` | 单元 |
| `ProtectionBuildPluginTest` | `protection-build` | 单元 |
| `SplitDexSegmentsTaskTest` | `protection-build` | 单元 |
| `EncryptDexPayloadTaskTest` | `protection-build` | 单元 |
| `PolicyEngineTest` | `protection-policy` | 单元 |
| `RiskScorerTest` | `protection-policy` | 单元 |
| `LoaderStateMachineTest` | `protection-loader` | 单元 |
| `ProtectionSdkSmokeTest` | `protection-runtime` | 单元 |
| `FullChainSmokeTest` | `qa-lab` | 集成 smoke |
| `BackendSmokeTest` | `protection-backend` | 单元 |
| `NativeBridgeSmokeTest` | `protection-native` | 单元 |
