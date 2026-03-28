# Android Dex 嵌入与代码保护增强方案（工程级）

> 适用范围：合法应用保护、完整性保护、风险控制与工程评审。  
> 约束：仅提供工程设计与合规高层方案，不提供规避审计或恶意对抗细节。  
> 基线：基于当前仓库《Android 加固能力分类与技术分析》与现有实现（`protection-build/runtime/backend/native`）。

---

## 1. 基于现有实现的差距分析

### 1.1 当前 Dex 相关能力现状（代码基线）

根据当前代码判断：

1. 已实现能力（部分为骨架）  
- Dex 嵌入：已具备 `.so` 与资源载体嵌入任务骨架  
  - `ExtractDexTask` / `EmbedDexToSoTask` / `EmbedDexToResTask`  
- 动态加载：已具备 `SecureClassLoader` + `DexEmbedManager`  
  - 反射调用 `DexClassLoader`，JVM 场景 fallback 到 `URLClassLoader`  
- 壳层/加载器：已有 runtime 入口与加载管理类，但未形成 Android `Application` 级壳层替换闭环  
- 载体校验：已有 payload hash 校验（`DexEmbedManager.verifyPayloadHash`）

2. 当前不足  
- 现有嵌入 envelope 仍以可解析文本包装为主，强度偏工程骨架  
- 核心 Dex 拆分未形成“真实类迁移 + 原 Dex 剥离”闭环（当前以逻辑提取骨架为主）  
- 加载保护不足：缺少“启动前/加载中/加载后”多阶段一致性检查与联动阻断  
- 运行时联动不足：与风险评分、策略动作的加载控制还不够紧密  
- 生命周期控制不足：未形成 `attachBaseContext` 启动链强约束

3. 与成熟方案差距  
- 分层保护不足：缺少“拆分 + 分段 + 加密 + 多载体 + 动态策略”完整分层  
- 运行时联动不足：缺少策略驱动的加载路径切换与降级矩阵  
- 生命周期控制不足：壳层、主业务、策略、完整性之间未形成统一状态机

---

## 2. Dex 嵌入增强设计（核心）

## 2.1 嵌入策略设计

### A. 嵌入到 `.so`（Native 载体）
- 作用：抬高静态提取成本，弱化“直接从 APK 解包拿到可读 dex”路径。  
- 工程形态：`libprotection_payload.so` 仅保存分段密文块与索引，不直接暴露完整明文 payload。  
- 适用：核心高价值逻辑段（认证桥接、策略执行关键路径）。

### B. 嵌入到 `assets/res`
- 作用：作为冗余载体与回退路径，支持分渠道差异化打包。  
- 工程形态：`assets/protection/payload/<segment>.bin` + index manifest。  
- 适用：中低敏感片段与多段容灾。

### C. 内存加载（不落盘优先）
- 作用：降低明文落盘暴露窗口。  
- 工程形态：优先 `InMemoryDexClassLoader`（API 能力允许时），失败后受控降级到文件加载。  
- 适用：高敏感片段首选路径。

### D. 多段拆分（分片 Dex）
- 作用：避免“单一 payload 拿到即复原核心逻辑”。  
- 工程形态：`segment-0..n`，按依赖顺序恢复，支持按策略部分加载。  
- 适用：核心业务模块化片段。

### 推荐组合

`主 Dex（壳与最小业务） + 核心 Dex 分段（so 主载体 + assets 备载体） + 内存优先加载`

高层风险降低逻辑：
- 不同载体与分段让单点提取价值下降；
- 加载时受策略与完整性门控，异常环境不恢复完整代码；
- 即使提取部分段，也缺少完整恢复链与时序条件。

---

## 2.2 Dex 处理策略

### 1) Dex 拆分（核心代码分离）
- 机制：基于 class-list / 注解标签 / package 规则识别核心类；构建期分离核心 Dex。  
- 目标：将高价值逻辑从默认 classes.dex 剥离，缩小主包暴露面。

### 2) Dex 分段（多段加载）
- 机制：核心 Dex 再按模块边界切分为 segment；每段独立索引与摘要。  
- 目标：提高静态整包还原难度，支持策略化分步恢复。

### 3) Dex 混淆/结构扰动（高层）
- 机制：结合 R8 规则、类名空间收敛、字符串与常量保护、调用路径重构。  
- 目标：降低语义可读性，增加自动反编译后理解成本。

### 4) Dex 加密（机制类型）
- 机制：对称加密（如 AES-GCM）+ 分段随机 IV + 版本化索引；密钥来源采用环境注入或安全服务派发。  
- 目标：使载体中的 payload 在离线场景下不可直接执行，增加提取后利用成本。

---

## 2.3 加载机制设计

### 加载时机
- Android：`Application.attachBaseContext` 进行首轮预检与最小恢复。  
- `Application.onCreate` 完成策略拉取后做增量加载。

### 加载顺序（建议）
1. 启动前校验（签名、环境、策略快照）  
2. 选择载体与分段计划  
3. 加载/解密/摘要校验  
4. ClassLoader 绑定与类可达性检查  
5. 加载后审计上报与状态落盘

### ClassLoader 选择
- 首选：`InMemoryDexClassLoader`（减小落盘窗口）  
- 次选：`DexClassLoader`（受控临时目录 + 生命周期清理）  
- 回退：保底策略（仅基础功能，核心能力不启用）

### 异常处理原则
- 强校验模式：任一核心段失败 => 阻断核心路径并上报。  
- 容错模式：允许部分降级，但禁止进入高风险业务操作。

---

## 3. 对抗性增强设计（合规高层）

### 3.1 加载过程保护
- 启动前：校验壳层关键组件签名与版本一致性。  
- 加载中：每段解密后立即摘要校验与来源校验。  
- 加载后：关键类探针检查与策略动作一致性校验。

### 3.2 关键数据保护（高层）
- 内存中最小驻留：按需解密、按段释放、避免长时间明文驻留。  
- 关键索引分离：索引与 payload 不同源/不同时机恢复。  
- 提升 dump 成本：分段、延迟加载、策略门控叠加。

### 3.3 结构复杂化
- 多层加载链：`loader -> runtime guard -> segment loader -> target dex`  
- 分段恢复：按功能路径动态加载，不一次性恢复全部核心段。  
- 延迟加载：仅在关键功能入口触发对应段恢复。

### 3.4 动态策略联动
- 与风险检测联动：高风险环境仅允许非核心段。  
- 与策略动作联动：`ALLOW/DEGRADE/BLOCK` 决定加载深度。  
- 异常环境：进入受限模式并触发审计事件。

---

## 4. 模块级改造方案

## 4.1 构建期模块（`protection-build`）

新增/改造任务：
- `ExtractDexTask`：增强真实拆分输入与产出 manifest。  
- `SplitDexSegmentsTask`（新增）：将核心 Dex 分段并生成 segment index。  
- `EncryptDexPayloadTask`（新增）：对段进行加密与摘要记录。  
- `EmbedDexToSoTask` / `EmbedDexToResTask`：支持多段嵌入与索引对齐。

输入输出：
- 输入：classes.dex / core-class-list / 构建 profile 配置  
- 输出：segment 密文、载体索引、构建报告、门禁信息

## 4.2 Native 模块（`protection-native`）

建议新增独立模块目录（可沿用 `native/protection-dex-loader`）：
- `DexPayloadContainer`：分段密文块存储结构。  
- `PayloadAccessJNI`：按 segmentId 提供数据读取接口。  
- `PayloadIndexVerifier`：native 侧索引摘要验证。

## 4.3 运行时模块（`protection-runtime`）

新增/改造能力：
- `DexLoadOrchestrator`：统一驱动加载状态机。  
- `DexSegmentResolver`：按策略解析待加载段。  
- `SecureClassLoader`：增加内存加载优先与回退策略。  
- `DexLoadVerifier`：加载前/中/后校验聚合。

## 4.4 壳层模块（`loader`）

建议新增轻量壳层模块：
- `ShellApplication`：替代入口，控制 attachBaseContext 首轮加载。  
- `StartupGuard`：启动前校验与环境门控。  
- `LoaderBridge`：壳层与 runtime 模块通信桥接。

---

## 5. 流程设计（Mermaid）

## 5.1 构建期流程

```mermaid
flowchart TD
    A[原始 classes.dex] --> B[核心类识别<br/>class-list/注解/规则]
    B --> C[核心 Dex 拆分]
    C --> D[按模块分段 segment-0..n]
    D --> E[分段加密与摘要生成]
    E --> F1[嵌入 Native .so 载体]
    E --> F2[嵌入 assets/res 载体]
    F1 --> G[生成 segment index + metadata]
    F2 --> G
    G --> H[打包与签名]
    H --> I[CI Gate 验证与报告]
```

## 5.2 运行时流程

```mermaid
flowchart TD
    A[App 启动 attachBaseContext] --> B[启动前校验<br/>签名/策略/环境]
    B --> C{策略动作}
    C -->|ALLOW| D[解析完整 segment 计划]
    C -->|DEGRADE| E[仅解析必要 segment]
    C -->|BLOCK| Z[阻断核心执行]
    D --> F[按段读取载体数据]
    E --> F
    F --> G[解密 + 摘要校验]
    G --> H{加载方式}
    H -->|优先| I[InMemoryDexClassLoader]
    H -->|回退| J[DexClassLoader 临时目录]
    I --> K[类可达性与后置校验]
    J --> K
    K --> L[进入业务执行]
```

---

## 6. 关键技术说明（问题-技术映射）

| 技术 | 解决问题 | 选择原因 |
|---|---|---|
| Dex 拆分/分段 | 单包明文暴露过大 | 将核心逻辑拆散，降低一次性提取价值 |
| 多载体嵌入（so + assets） | 单载体被直接定位提取 | 增加提取与复原复杂度，支持容灾 |
| InMemoryDexClassLoader | 落盘明文窗口 | 减少文件级暴露时间 |
| JNI 访问层 | Java 层直接暴露载荷 | 抬高静态分析门槛，便于做访问控制 |
| 对称加密（分段） | 载体可读 | 使离线提取难直接执行 |
| 完整性校验（摘要/签名） | 加载链被篡改 | 在加载关键节点验证一致性 |
| 动态策略联动 | 固定策略易绕过 | 按风险环境动态调整加载深度 |

---

## 7. 示例代码骨架（结构示例）

> 以下仅为工程结构示例，不包含敏感实现细节。

### 7.1 构建期：分段加密任务骨架

```java
public abstract class SplitAndEncryptDexTask extends DefaultTask {
    @TaskAction
    public void run() {
        // 1) 读取核心 dex
        // 2) 按 segment 规则拆分
        // 3) 对每段执行加密并写出 metadata
        // 4) 产出 index 文件给 embed 任务消费
    }
}
```

### 7.2 运行时：加载编排器骨架

```java
public final class DexLoadOrchestrator {
    public LoadResult load(LoadContext context) {
        // precheck
        // resolve segments by policy
        // load + decrypt + verify per segment
        // attach classloader
        // postcheck
        return LoadResult.success();
    }
}
```

### 7.3 壳层：Application 入口骨架

```java
public final class ShellApplication extends Application {
    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        // 启动前校验 + 最小加载
    }

    @Override
    public void onCreate() {
        super.onCreate();
        // 策略拉取后增量加载
    }
}
```

### 7.4 Native 访问接口骨架

```c
const unsigned char* protection_get_segment_payload(int segment_id, size_t* len);
int protection_verify_segment_index(const unsigned char* index, size_t len);
```

---

## 8. 性能与工程影响评估

### 8.1 启动时间影响
- 首次冷启动会增加预检、解密、加载耗时。  
- 通过“分段 + 延迟加载 + 内存优先”可把影响控制在核心路径。

### 8.2 内存占用
- 内存加载会提升短时峰值。  
- 通过分段按需加载与段级释放可降低常驻占用。

### 8.3 包体积变化
- 增加载体索引、分段密文、壳层代码，包体会增长。  
- 可按 channel/protectionMode 调整段数与冗余策略。

### 8.4 调试复杂度
- 壳层与动态加载会提高本地调试门槛。  
- 需提供 debug profile：禁用高强度路径或保留可观测日志。

### 8.5 CI/CD 影响
- 构建任务链变长，需新增 artifact 校验与加载冒烟测试。  
- 建议增加 gate 指标：加载成功率、签名一致性、启动回归阈值。

---

## 9. 分阶段落地计划（建议）

### 阶段 A（短期，可快速落地）
- 完善 `Extract -> Split -> Encrypt -> Embed` 任务链与报告。  
- runtime 增加内存优先加载 + 失败回退策略。  
- 增加最小壳层模块与启动时机控制。

### 阶段 B（中期，增强对抗）
- 多段索引签名与加载阶段多点校验。  
- 风险策略联动加载深度（ALLOW/DEGRADE/BLOCK）。  
- Native 载体与资源载体双路容灾。

### 阶段 C（中长期，评审级）
- 配置闭环（build/runtime/backend 同源配置装配）。  
- 性能基线与稳定性压测纳入 CI gate。  
- 审计、告警、回滚形成运营闭环。

---

## 10. 本轮已落地实现（Phase A）

本轮已在代码层完成以下落地（基于当前仓库）：

1. 构建期新增任务并接入流水线  
- 新增：`SplitDexSegmentsTask`（分段容器生成）  
- 新增：`EncryptDexPayloadTask`（`NONE/AES_GCM` 模式）  
- 流水线已扩展为：`extract -> split -> encrypt -> embedSo -> embedRes`
- 位置：`protection-build/src/main/java/com/cooorgi/protection/build/*`

2. 扩展构建配置  
- `ProtectionExtension` 新增参数：  
  - `dexSegmentationEnabled` / `dexSegmentationMode` / `dexSegmentCount`  
  - `dexEncryptionEnabled` / `dexEncryptionMode` / `dexEncryptionKeyEnv`

3. 运行时加载能力增强  
- `DefaultDexPayloadDecryptor` 支持：  
  - `PDEX-SEG-V1` 分段容器恢复  
  - `PDEX-ENC-V1`（AES-GCM）解密恢复  
- `SecureClassLoader` 增加 `InMemoryDexClassLoader` 优先路径（失败回退 `DexClassLoader`）
- 新增 `DexLoadOrchestrator`，提供策略/风险门控加载入口

4. SDK 入口增强  
- `ProtectionSdk` 新增 `loadEmbeddedDexWithPolicy(...)` 以支持策略联动加载

5. 测试补齐  
- `ProtectionBuildPluginFunctionalTest` 增加 split/encrypt 任务链断言  
- 新增 `DefaultDexPayloadDecryptorTest` 覆盖 legacy base64 与分段容器解码

6. 配置基线补齐  
- `config/protection/dex-embedding/baseline.properties` 增加分段与加密相关键位

本轮验证结果：
- `./gradlew.bat :protection-build:test :protection-runtime:test` 通过（使用仓库本地 `GRADLE_USER_HOME`）。

### 10.1 本轮继续落地实现（Phase B）

在 Phase A 基础上，已继续落地以下增强：

1. 加载链完整性校验器接入  
- 新增：`DexPayloadIntegrityVerifier`  
- 在 `DexEmbedManager` 中接入 `integrityVerifier.verify(...)`，覆盖：
  - `PDEX-ENC-V1` 明文摘要一致性校验
  - `PDEX-SEG-V1` 分段摘要一致性校验
  - `PDEX-STUB-V1`（若带摘要）一致性校验

2. 策略分级加载增强  
- `DexLoadOrchestrator` 增加 source 选择逻辑：
  - `BLOCK`：直接失败
  - `DEGRADE` 或高风险：优先 native/so 载体
  - 其他场景：保留原有 source 序列

3. 测试补齐  
- 新增：`DexPayloadIntegrityVerifierTest`
- 新增：`DexLoadOrchestratorTest`
- 全量验证：`protection-runtime:test` 通过

### 10.2 本轮继续落地实现（Phase C）

在 Phase B 基础上，已继续落地以下增强：

1. 分段索引签名（构建期）  
- `SplitDexSegmentsTask` 新增签名控制：
  - `requireIndexSignature`
  - `indexSignatureKeyEnv`
- 当提供签名密钥时，构建期会对 canonical segment index 生成 `HMAC-SHA256`，并写入：
  - `index_signature_alg`
  - `index_signature_key_env`
  - `index_signature_hmac_sha256`
- 当开启强制签名且环境变量缺失时，构建直接失败。

2. 运行时签名验证  
- `DexPayloadIntegrityVerifier` 已接入 segment index 签名校验。  
- `DexEmbedConfig` 新增门控参数：
  - `requireSignedSegmentIndex`
  - `segmentIndexSignatureKeyEnv`
- 当要求签名索引但 envelope 未携带签名时，运行时直接失败。
 - 新增 `DexEmbedConfigLoader`，支持从 `dex-embedding` properties 装配上述门控参数。

3. 加密包裹场景联动验证  
- 对 `PDEX-ENC-V1`，运行时会先做明文摘要校验，再解密内层并继续执行 segment 签名校验（若内层为分段容器）。

4. 测试补齐  
- `DexPayloadIntegrityVerifierTest` 增加“要求签名但缺失签名”失败用例。  
- 全量验证：`:protection-runtime:test :protection-build:test` 通过。

### 10.3 本轮继续落地实现（Phase D）

在 Phase C 基础上，已补齐 loader 壳层模块骨架：

1. 新增模块 `protection-loader`  
- 已加入 `settings.gradle` 与独立 `build.gradle`（依赖 `protection-runtime` / `protection-common`）。

2. 启动阶段协调器  
- 新增 `ShellLoaderCoordinator`：提供 `onAttachBaseContext(...)` 与 `onCreate(...)` 两阶段入口。  
- 新增 `ShellLoaderConfig`：支持阶段开关、fail-fast 策略、Dex 配置文件路径。  
- 新增 `LoaderBootstrapContext`：抽象壳层上下文（ClassLoader + payload source）。

3. 启动阶段结果模型  
- 新增 `LoaderStage` / `LoaderStageResult`，统一表达阶段结果与加载状态。

4. 单元测试  
- 新增 `ShellLoaderCoordinatorTest` 覆盖：
  - attach 阶段禁用 -> SKIP
  - policy BLOCK -> FAIL
  - policy ALLOW -> ON_CREATE 可加载

5. 验证结果  
- `./gradlew.bat :protection-loader:test :protection-runtime:test :protection-build:test` 通过。

## 11. 优化总结

### 11.1 能力提升
- 从“Dex 嵌入骨架”升级为“可分层演进的 Dex 保护体系设计”。  
- 加入分段、加密、内存加载、策略联动和壳层时序控制。  
- 构建期、运行时、后端策略链路的协同关系更清晰。

### 11.2 相比原方案改进点
- 单段嵌入 -> 多段策略化嵌入  
- 静态加载 -> 生命周期分阶段加载  
- 单点校验 -> 多阶段一致性校验  
- 固定执行 -> 风险策略驱动执行

### 11.3 仍存在不足
- 真实 Android 生产链路（AGP 变体深接入、设备侧高可信采集）仍需实现。  
- 对抗强度与性能开销需通过真机矩阵验证。  
- 后端密钥治理、审计与发布管控仍需持续完善。

### 11.4 后续增强方向
- 真实类迁移与主 Dex 剥离闭环。  
- InMemory 与 DexClassLoader 的分层 fallback 策略自动化。  
- 多渠道策略模板与分级防护配置中心。  
- 端到端可观测性（加载耗时、失败原因、风险关联）可视化。

---

**结论**：该方案在现有工程基础上具备可落地路径，能在合法应用保护前提下显著提升 Dex 保护深度与逆向分析成本，同时保留可维护性与可演进性。
