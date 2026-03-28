# Android 加固能力分类与技术分析（基于当前代码实现）

> 后续增强设计请参见：`docs/architecture/dex_embed_hardening_optimization_plan.md`

> 分析范围：`protection-build`、`protection-runtime`、`protection-backend`、`protection-common`、`config/protection/*`、实验接入工程。  
> 分析原则：仅基于当前仓库可见代码，不做脱离实现的推断；仅讨论合法应用保护场景。

## 1. 项目概览

根据当前代码判断，项目定位是一个**分层式 Android 应用保护框架骨架**，包含：

- 构建侧：Gradle 插件与任务编排（规则校验、字符串处理、资源处理、产物硬化、CI 门禁、Dex 嵌入骨架）
- 运行时：本地完整性评分、运行时风险评分、策略决策、策略分发签名校验、日志采样与脱敏、Dex 动态加载骨架
- 后端侧：策略发布/回滚/拉取、完整性结果接收、风险统计、管理接口签名鉴权

当前整体成熟度：**部分具备加固能力（工程可运行 + 若干真实处理）**，但距离生产级 Android 加固仍有明显差距（AGP 变体深度接入、真实设备侧信号采集、正式签名与密钥治理闭环、运行时落地执行链）。

## 2. 加固能力分类总览

| 分类 | 当前状态 | 关键实现模块 | 主要技术 | 说明 |
|---|---|---|---|---|
| 代码层加固 | 部分实现 | `protection-build` 规则校验与字符串生成 | ProGuard 规则治理、字符串“变换+运行时还原” | 有规则治理和字符串保护骨架，但未深度接入 Android 编译产物变换 |
| 编译时/构建时加固 | 已实现（工程链路） | `ProtectionBuildPlugin` + 多任务流水线 | Gradle Plugin、Task 编排、报告输出、CI gate | 构建任务链完整，强依赖配置；与 AGP Variant API 未深度耦合 |
| 打包/产物层加固 | 部分实现 | `HardenAndSignPackageTask` | ZIP 产物附加标记、重命名、多签名模式（含真实签名路径） | 可处理 APK/AAB 文件并签名校验，但硬化内容仍偏轻量 |
| 运行时加固 | 部分实现 | `ProtectionSdk` + runtime 子模块 | 完整性评分、风险评分、策略决策、Dex 加载骨架 | 运行时“决策能力”较完整，设备侧真实采集与强约束执行不足 |
| 完整性校验 | 部分实现 | `LocalIntegrityChecker`、`PlayIntegrityClient`、backend 验证服务 | 签名指纹/资源哈希评分、nonce 防重放、结果归一化 | 本地校验和抽象层存在；真实 Play Integrity 联网校验为抽象接口 |
| 环境风险检测 | 部分实现 | `RuntimeRiskDetector` | Root/Debugger/Hook/Emulator 四类信号评分 | 检测模型存在，但信号由输入提供，非设备侧主动检测 |
| 策略与日志联动 | 部分实现 | `PolicyEngine`、`PolicyDistributionManager`、`SecurityLogger`、backend API | 策略动作（ALLOW/DEGRADE/BLOCK）、HMAC 签名、日志脱敏/采样/告警 | 联动链路可跑通，生产化（持久化、传输安全、审计治理）不足 |
| 配置与治理层 | 部分实现 | `ProtectionExtension` + `config/protection/*` | DSL 开关、profile 化、基线配置文件 | 配置面完整，但存在“配置文件与执行链未完全自动绑定”问题 |
| Dex 嵌入（扩展分类） | 部分实现（骨架） | `ExtractDexTask`、`EmbedDexToSoTask`、`EmbedDexToResTask`、`DexEmbedManager` | payload 封装、hash 校验、`DexClassLoader` 动态加载 | 当前明确为合法防护骨架/占位实现，未做高强度对抗细节 |

## 3. 代码层加固分析

### 3.1 当前是否具备

**部分实现**。

### 3.2 具体实现位置

- 构建模块：
  - `protection-build/.../ValidateObfuscationRulesTask.java`
  - `protection-build/.../GenerateProtectedStringsTask.java`
- 运行时解密：
  - `protection-runtime/.../StringDecryptor.java`
- 规则文件：
  - `config/protection/rules/baseline-rules.pro`
  - `config/protection/rules/whitelist-rules.pro`
  - `config/protection/rules/thirdparty-rules.pro`
  - `config/protection/profiles/debug/proguard-rules.pro`

### 3.3 使用的具体技术

1. **混淆规则治理（非直接混淆执行）**
- 通过 `ValidateObfuscationRulesTask` 聚合 baseline/thirdparty/whitelist/profile 规则，检测 `-keep` 与 `-keep,allowobfuscation` 冲突。
- 目的：降低规则冲突导致的构建不确定性，形成可审计合并规则文件与报告。

2. **字符串保护（构建期生成 + 运行时还原）**
- `GenerateProtectedStringsTask` 将 `strings.properties` 中非白名单值做“基于 seed 的异或 + Base64”编码，生成 `ProtectedStrings<Profile>.java`。
- 运行时通过 `StringDecryptor.decrypt` 还原。
- 目的：降低直接明文检索敏感字符串的成本。

### 3.4 代码实现方式（执行链）

- 输入：`strings.properties` + `whitelist.txt`
- 构建期：生成受保护字符串类 + 报告
- 运行时：按 key 返回解密字符串

### 3.5 技术目的与达到效果

- 已达到：规则治理、基础字符串明文隐藏。
- 未达到：高强度代码混淆/控制流复杂化/native 化（dex2c/vmp）等生产级能力。

### 3.6 当前不足

- 规则文件治理与 Android R8 执行链未完全闭环（当前更偏“规则管理”而非“规则实际生效验证”）。
- `baseline-rules.pro` 里含 `-dontoptimize`、`-dontpreverify`，对“代码层加固强度”帮助有限。
- 当前仓库示例 Android 工程中 `release` 仍 `minifyEnabled false`，无法体现真实代码混淆收益。

## 4. 编译时/构建时加固分析

### 4.1 当前是否具备

**已实现（工程流水线层面）**。

### 4.2 具体实现位置

- `protection-build/.../ProtectionBuildPlugin.java`
- `ProtectionExtension`、`ProtectionProfileConfig`
- 关键任务：
  - `ValidateObfuscationRulesTask`
  - `GenerateProtectedStringsTask`
  - `ProtectResourcesTask`
  - `ExtractDexTask`
  - `EmbedDexToSoTask`
  - `EmbedDexToResTask`
  - `HardenAndSignPackageTask`
  - `ProtectionCiGateTask`

### 4.3 使用的具体技术

- **Gradle Plugin + Task 编排**：按 profile 形成流水线任务图，输出文本与 JSON 报告。
- **CI Gate**：按 stage 状态映射严重度（P0/P1/P2），并按配置阻断。
- **UNKNOWN 阻断**：`UNKNOWN/FAILED/ERROR` 映射 P0，且无阶段报告会阻断。

### 4.4 代码实现方式

- `protectionPipeline` 聚合所有 profile；
- 每个 profile pipeline：prepare -> obfuscation -> string -> resource -> dex extract/embed -> package harden/sign -> ci gate；
- 每阶段产出报告并由 `ProtectionCiGateTask` 聚合判定。

### 4.5 技术目的与达到效果

- 已达到：构建期“可编排、可审计、可门禁”的工程基础。
- 未达到：与 Android AGP Variant API 的深度绑定（当前主要是通用 Gradle 任务编排）。

### 4.6 当前不足

- 根据当前代码判断，未看到 `androidComponents`/Variant API 接入；
- 未直接对 Android 编译产物中的 class/dex 做字节码级变换；
- 多数任务以文件级处理与报告为主。

## 5. 打包/产物层加固分析

### 5.1 当前是否具备

**部分实现**。

### 5.2 具体实现位置

- `protection-build/.../HardenAndSignPackageTask.java`
- 配置：
  - `config/protection/package-hardening/signing-baseline.properties`

### 5.3 使用的具体技术

1. **产物硬化（当前为轻量改造）**
- 对 ZIP 类产物（APK/AAB）复制条目后新增 `META-INF/protection-hardened.txt` 标记；
- 非 ZIP 产物追加文本标记。

2. **签名模式**
- `AUTO / APKSIGNER / JARSIGNER / SIMULATION`；
- `AUTO` 可在条件不足时 fallback 到 simulation（可配置禁止）；
- 对真实签名模式执行签名 + verify。

3. **产物命名治理**
- 产物名携带 `releaseVersion/channel/buildNumber/protectionMode` 便于追踪。

### 5.4 代码实现方式

- 输入目录读取 `.apk/.aab`；
- 逐文件硬化并签名；
- 输出硬化包、签名报告、状态码（含 fallback 告警）。

### 5.5 技术目的与达到效果

- 已达到：基础产物处理链、签名接入骨架、CI 可验证输出。
- 未达到：深度 APK 结构防护（如 dex 重排/资源加密/壳加载闭环）和发布平台级密钥治理闭环。

### 5.6 当前不足

- 硬化动作主要是 marker 注入，防护强度有限；
- 输入依赖外部目录，不是 AGP 打包任务直接产物接管；
- simulation 模式仍用于部分链路验证，不应等同真实生产签名。

## 6. 运行时加固分析

### 6.1 当前是否具备

**部分实现**。

### 6.2 具体实现位置

- 入口：`protection-runtime/.../ProtectionSdk.java`
- 子模块：
  - `integrity/*`
  - `playintegrity/*`
  - `risk/*`
  - `policy/*`
  - `policydist/*`
  - `logging/*`
  - `dexembed/*`

### 6.3 使用的具体技术

- **统一 SDK 门面**：统一暴露完整性、风险、策略、Dex 加载能力。
- **策略动作**：`ALLOW/DEGRADE/BLOCK` 三态。
- **Dex 动态加载骨架**：支持从 source 读取 payload，解密/验 hash 后通过 `DexClassLoader`（或 URLClassLoader fallback）加载。

### 6.4 代码实现方式

- 应用侧调用 `ProtectionSdk` 触发子能力评估；
- `PolicyEngine` 汇总完整性/运行时风险/PlayIntegrity 结果形成动作；
- `DexEmbedManager` 在 strictMode 下可失败阻断，非 strict 走 fallback。

### 6.5 技术目的与达到效果

- 已达到：运行时决策与执行骨架可用。
- 未达到：与真实 Android 生命周期（Application/Activity 启动链）的强制执行集成仍较薄。

### 6.6 当前不足

- 运行时“采集 -> 决策 -> 强制处置”闭环更多依赖业务方自行接入；
- 缺少持续监测与设备端高可信采集组件。

## 7. 环境风险检测分析

### 7.1 反模拟器检测

- 状态：**部分实现（模型有，采集弱）**
- 实现位置：`RuntimeRiskDetector` + `RuntimeRiskInput.emulatorDetected`
- 技术：基于布尔信号 + 权重评分
- 目的：将模拟器信号纳入风险分并驱动策略降级/阻断
- 不足：当前代码未见设备侧特征采集逻辑（如系统属性/硬件指纹/传感器一致性检查）

### 7.2 反调试检测

- 状态：**部分实现（模型有，采集弱）**
- 实现位置：`RuntimeRiskInput.debuggerAttached` + `RuntimeRiskDetector`
- 技术：布尔输入 + 权重评分
- 目的：调试态提高风险分
- 不足：根据当前代码判断，未实现启动时或持续性的 `Debug.isDebuggerConnected()` 等设备侧采集

### 7.3 Root / Hook / 注入检测

- Root：部分实现（`rooted` 输入 + 权重）
- Hook：部分实现（`hookFrameworkDetected` 输入 + 权重）
- 注入检测：**未实现**
- 组织方式：统一在 `RuntimeRiskDetector` 汇总输出 `RiskSignal` 列表
- 不足：缺少实际探针与证据链采集；注入类风险（进程注入/so 注入）暂无实现

## 8. 完整性校验分析

### 8.1 本地完整性

- 状态：**部分实现**
- 实现位置：`LocalIntegrityChecker`
- 技术：
  - 签名指纹白名单匹配
  - 关键资源 hash 对比
  - penalty + threshold 评分模型
- 目的：发现签名异常、资源篡改
- 不足：输入值由上层提供，尚未直接绑定 Android 包签名读取与真实文件 hash 采集

### 8.2 Play Integrity（抽象层）

- 状态：**部分实现**
- 实现位置：`PlayIntegrityClient`、`PlayIntegrityProvider`、`NonceRegistry`
- 技术：
  - provider 抽象
  - nonce 防重放
  - verdict 归一化（PASS/WARN/FAIL/ERROR）
- 不足：默认实现为 mock provider；真实 Google Play Integrity SDK 对接需业务侧实现 provider

### 8.3 后端完整性验证

- 状态：**部分实现（服务端占位验证）**
- 实现位置：`IntegrityVerificationService`
- 技术：`requestId` 防重放 + token 前缀规则（`ok:`/`warn:`）
- 不足：非真实 token 验签/解码链路，属于演进中的服务占位实现

## 9. 策略与日志联动分析

### 9.1 策略引擎

- 状态：**已实现（规则决策层）**
- 实现位置：`PolicyEngine`、`PolicyConfig`
- 技术：多信号汇总规则，输出 ALLOW/DEGRADE/BLOCK 与审计字段
- 不足：策略规则仍是阈值型，策略表达能力较有限

### 9.2 策略分发与签名

- 状态：**部分实现**
- 实现位置：`PolicyDistributionManager`、`PolicySignatureVerifier`
- 技术：HMAC 签名校验、上下文匹配（channel/deviceTag）、版本更新/回滚
- 不足：
  - `parseVersion` 仅处理简单 `v数字`，语义版本支持弱；
  - 签名载荷构造使用 `Set.toString()`，跨实现一致性与 canonical 化强度有限。

### 9.3 日志与告警

- 状态：**已实现（runtime 侧能力）**
- 实现位置：`SecurityLogger`、`SensitiveDataRedactor`、`SamplingPolicy`、`OfflineEventQueue`、`AlertEngine`
- 技术：
  - 分级采样
  - 敏感字段 hash 脱敏
  - 离线队列与重试
  - 高频高危事件窗口告警
- 不足：未见默认网络 sink 与后端上报 SDK，联动需业务自行接入。

### 9.4 后端管理接口安全

- 状态：**部分实现（基础安全控制）**
- 实现位置：`BackendHttpServer`、`ManagementRequestAuthenticator`、`BackendConfigLoader`
- 技术：
  - AccessKey + HMAC-SHA256 签名
  - timestamp 时钟偏差窗口
  - nonce 防重放
  - 可限制仅 loopback 访问管理接口
  - 敏感配置支持环境变量注入（避免硬编码）
- 不足：缺少 TLS 终端、防暴力限流、RBAC、多租户隔离、审计存储等生产能力。

## 10. 配置与治理层分析

### 10.1 当前是否具备

**部分实现**。

### 10.2 实现位置

- DSL：`ProtectionExtension`
- 配置目录：`config/protection/*`
- CI：`.github/workflows/protection-ci.yml`

### 10.3 使用技术与目的

- profile 化开关（debug/release）；
- 统一输出报告与门禁状态；
- 将策略、风险、日志、签名、Dex 嵌入等基线参数文件化。

### 10.4 当前不足

- 多个 `.properties` 文件目前更多是“基线样例”，并未在所有运行链中自动解析装配；
- 存在配置漂移风险（文档配置与实际执行参数可能不一致）；
- 缺少集中配置校验器和环境分层（dev/staging/prod）强约束机制。

## 11. 当前加固能力总结

根据当前代码判断，项目已经形成了以下“可工作的工程能力”：

1. 可执行的构建期保护流水线（含 CI gate）。
2. 可运行的运行时风险/完整性/策略决策模型。
3. 基础可用的产物硬化与真实签名接入骨架。
4. 基础可用的策略后端与管理接口鉴权机制。
5. 可扩展的 Dex 嵌入与动态加载框架（当前明确为合法用途骨架）。

整体结论：**不是空壳，已超过纯文档 PoC；但仍属于“工程骨架 + 局部真实能力”的阶段。**

## 12. 与生产级 Android 加固方案的差距

1. **Android 深度接入不足**
- 尚未深度接入 AGP Variant API 与产物变换链。

2. **设备侧真实检测不足**
- Root/Debugger/Hook/Emulator 多依赖上层布尔输入，缺少探针采集实现。

3. **完整性链路仍有占位段**
- Play Integrity/后端 token 验证尚未形成完整可信闭环。

4. **产物防护强度有限**
- 当前硬化主要是文件级标记与流程化签名接入，缺少更深入产物保护机制。

5. **配置治理未完全闭环**
- 配置文件存在但并非全链路自动装配，易出现配置与执行偏差。

6. **后端生产能力不足**
- 无持久化、无 TLS 终止、无细粒度权限与审计持久化机制。

## 13. 改进建议（面向合法保护场景）

1. **优先补齐 Android 构建链真实接入**
- 将关键任务接入 AGP 变体与产物 API，减少“目录输入”模式。

2. **补齐运行时真实信号采集器**
- 将风险输入从“外部传入布尔值”升级为“设备侧可审计采集 + 证据归一化”。

3. **强化完整性与策略闭环**
- 真实 Play Integrity provider 接入；
- 统一策略签名 canonical 化与语义版本比较；
- 配置拉取、校验、回滚全链路自动化。

4. **加强配置治理**
- 建立统一配置装配器与启动校验；
- 增加环境分层（dev/staging/prod）与必填校验。

5. **提升后端生产可用性**
- 增加持久化存储、TLS、限流、审计日志、权限模型；
- 管理操作增加更细粒度授权与操作追踪。

---

**合规声明**：本文仅用于合法 Android 应用保护与工程评审，不涉及绕过平台安全机制或规避审计的实现指导。
