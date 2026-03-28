# 项目工程审查后改进：Dex 嵌入 .so / 资源保护方案（合法场景）

## 1. 项目概览
本文档定义“将 Dex 核心代码嵌入至 `.so` 与资源文件”的工程化方案，用于提升 Android 合法应用保护强度。  
定位为“可落地的工程骨架”，强调：

- 构建期可编排
- 运行时可恢复
- 出问题可降级
- 可观测、可审计、可与现有安全链路协同

不包含恶意隐藏、绕过审计、规避平台检测等实现。

## 2. 总体目标与边界
### 2.1 目标
1. 将核心类逻辑从主 dex 逻辑层面拆分为独立 payload。
2. 支持双载体封装：`.so` 与 `assets/res`。
3. 支持运行时按策略恢复与动态加载。
4. 提供严格模式与降级策略，避免“保护机制导致可用性事故”。

### 2.2 本轮边界
1. 提供工程级任务链和运行时骨架。
2. 提供可测试、可报告、可扩展的接口。
3. 不在本轮实现“真实字节码重写剥离器”与高对抗算法细节。

## 3. 构建期处理流程（protection-build）
### 3.1 处理思路
1. 通过核心类清单识别“需要保护的代码范围”。
2. 从输入 dex 中提取目标 payload（当前为骨架：可扩展为 ASM/R8 后处理/自研提取器）。
3. 将 payload 封装为统一 envelope，再写入两类载体：
   - native 载体（`.so` 容器文件）
   - 资源载体（`assets`/`res/raw` 容器文件）
4. 输出索引与阶段报告，接入 CI 门禁。

### 3.2 构建期流程图
```mermaid
flowchart TD
  A[原始输入: classes.dex + core-class-list] --> B[ExtractDexTask]
  B --> C1[EmbedDexToSoTask]
  B --> C2[EmbedDexToResTask]
  C1 --> D[生成 so 载体索引]
  C2 --> E[生成资源载体索引]
  D --> F[CI Gate 汇总报告]
  E --> F
  F --> G[后续打包/签名任务]
```

### 3.3 新增任务设计
1. `ExtractDexTask`
   - 输入：dex 输入目录、核心类清单
   - 输出：`core-extracted.dex`、元数据、阶段报告
   - 说明：本轮是可落地骨架，提供可替换接口，不宣称已完成真实剥离算法
2. `EmbedDexToSoTask`
   - 输入：提取后的 dex payload
   - 输出：native 载体容器（stub `.so` 文件）、索引、报告
3. `EmbedDexToResTask`
   - 输入：提取后的 dex payload
   - 输出：资源载体文件（`assets` 目标）、索引、报告

### 3.4 关键配置项
在 `protection {}` 扩展中新增：

- `dexEmbeddingEnabled`
- `dexEmbedInputDir`
- `dexCoreClassListFile`
- `dexExtractionMode`
- `dexEmbedMode`（`SO` / `RES` / `BOTH`）
- `dexPayloadKeyId`
- `dexResourcePayloadName`

## 4. 运行时加载流程（protection-runtime）
### 4.1 处理思路
1. 启动时根据策略决定是否启用嵌入 Dex 加载。
2. 按优先级尝试 payload source：
   - `NativeDexProvider`
   - `ResourceDexProvider`
3. 对载体数据进行解包/还原（机制描述，不给敏感算法细节）。
4. 进行 payload 完整性校验（hash 或签名校验接口）。
5. 通过 `SecureClassLoader` 加载：
   - Android 环境优先反射 `DexClassLoader`
   - 非 Android 环境回退 URLClassLoader（用于测试与骨架验证）
6. 失败时按 strict/fallback 决策：
   - strict：返回失败，交由上层策略阻断
   - fallback：降级到主代码路径并记录安全事件

### 4.2 运行时流程图
```mermaid
flowchart TD
  A[应用启动] --> B{DexEmbedConfig.enabled?}
  B -- 否 --> C[跳过加载, 主流程继续]
  B -- 是 --> D[按顺序遍历 PayloadSource]
  D --> E[读取加密/封装 payload]
  E --> F[解包与还原]
  F --> G{完整性校验通过?}
  G -- 否 --> D
  G -- 是 --> H[SecureClassLoader 动态加载]
  H --> I{加载成功?}
  I -- 是 --> J[返回 SUCCESS]
  I -- 否 --> D
  D --> K{strictMode?}
  K -- 是 --> L[FAILED, 交由策略引擎处理]
  K -- 否 --> M[FALLBACK, 记录日志后继续]
```

## 5. 模块级实现说明
### 5.1 protection-build
- 新增：
  - `ExtractDexTask`
  - `EmbedDexToSoTask`
  - `EmbedDexToResTask`
  - `DexEmbeddingSupport`（公共 IO/报告/封装工具）
- 插件编排调整：
  - `ProtectResources -> ExtractDex -> EmbedDexToSo -> EmbedDexToRes -> HardenAndSignPackage`
  - CI Gate 纳入三段任务报告

### 5.2 Native 层（.so）方案
- 新增 `native/protection-dex-loader/` 骨架：
  - `CMakeLists.txt`
  - `dex_payload_provider.c`
- 当前为 stub 接口，展示 JNI/NDK 可接入点。
- 生产化时建议：
  - 载体分片 + 索引
  - 完整性绑定（签名链、版本、渠道）
  - 与 Play Integrity / 设备完整性结果联动启用

### 5.3 资源文件方案
- 存储位置建议：
  - `assets_protected/*.dat` 或 `res/raw/*`
- 采用“索引 + payload”两段式组织，避免硬编码路径分散。
- 当前构建产物输出于 `build/intermediates/.../assets/`，便于后续并入 Android packaging 流程。

### 5.4 protection-runtime
- 新增核心类：
  - `DexEmbedManager`
  - `DexEmbedConfig`
  - `NativeDexProvider`
  - `ResourceDexProvider`
  - `SecureClassLoader`
  - `DefaultDexPayloadDecryptor`
  - `DexLoadResult / DexLoadStatus`
- `ProtectionSdk` 新增 `loadEmbeddedDex(...)` 统一入口。

## 6. 关键技术点与设计取舍
### 6.1 为什么嵌入 .so / 资源
1. 将核心逻辑从“主 dex 直接可见”转为“需额外恢复路径”，提升静态分析门槛。
2. 可结合 native 与资源两种载体，降低单点暴露风险。

### 6.2 与直接放在 APK 主 dex 的区别
1. 主 dex：反编译路径短、定位直接。
2. 嵌入载体：需要跨层恢复（容器解析 + 动态加载），分析链更长。

### 6.3 对逆向成本影响
1. 增加“定位 payload + 恢复链路 + 加载触发条件”三类工作量。
2. 结合策略引擎可形成“条件化加载”，进一步提升批量化分析成本。

### 6.4 性能/启动/包体影响
1. 启动时间：读取/解包/加载会引入额外开销，建议按策略延迟加载。
2. 包体积：双载体会增加体积，建议按 variant/channel 选择单载体或分层启用。
3. 内存：动态加载器与 payload 缓存会增加峰值内存，需压测。

### 6.5 与现有能力协同
1. 字符串保护：可保护载体索引键名与配置项。
2. 资源保护：可复用资源映射与兼容检查机制。
3. 策略引擎：可基于风险分级决定是否启用 strict 模式。
4. 完整性能力：加载前后校验签名/哈希，减少篡改风险。

## 7. 工程结构变化
```text
protection-build/
  .../ExtractDexTask.java
  .../EmbedDexToSoTask.java
  .../EmbedDexToResTask.java
  .../DexEmbeddingSupport.java

protection-runtime/
  .../dexembed/DexEmbedManager.java
  .../dexembed/NativeDexProvider.java
  .../dexembed/ResourceDexProvider.java
  .../dexembed/SecureClassLoader.java
  ...

native/
  protection-dex-loader/
    CMakeLists.txt
    dex_payload_provider.c

config/protection/dex-embedding/
  baseline.properties
  core-class-list.txt
  input/core-fragment.dex
```

## 8. 示例代码骨架（非敏感）
### 8.1 构建期配置
```groovy
protection {
    dexEmbeddingEnabled = true
    dexEmbedMode = 'BOTH'
    dexExtractionMode = 'CLASS_LIST'
    dexPayloadKeyId = 'kek-v1'
    dexEmbedInputDir = 'config/protection/dex-embedding/input'
    dexCoreClassListFile = 'config/protection/dex-embedding/core-class-list.txt'
}
```

### 8.2 运行时调用
```java
DexEmbedConfig config = new DexEmbedConfig(
        true,
        false,
        false,
        Paths.get(context.getCacheDir().getAbsolutePath(), "dex-embed"),
        "",
        "core-embedded.dex"
);
DexLoadResult result = ProtectionSdk.loadEmbeddedDex(
        config,
        List.of(nativeProvider, resourceProvider),
        context.getClassLoader()
);
```

## 9. 安全与合规说明
1. 本方案定位“合法应用保护”，不用于隐藏恶意行为。
2. 不绕过 Android 平台审核、安全扫描与完整性机制。
3. 建议与以下能力协同：
   - Play Integrity（设备/应用状态信任）
   - 应用签名与签名链治理
   - 安全审计日志与告警

## 10. 优缺点分析
### 优点
1. 模块化清晰，可渐进接入。
2. 构建与运行时链路可观测（报告、索引、状态）。
3. 可按 variant/channel 策略化启用。

### 限制
1. 当前 extraction/embedding 为工程骨架，非最终高强度实现。
2. 未与真实 AGP Transform/ASM 链路深度打通（后续演进）。
3. 需要专项性能与兼容性回归验证。

## 11. 后续演进方向
1. 接入 AGP Variant Artifact API，实现真实类级剥离与重组。
2. 将 payload 索引纳入签名链，形成构建到运行时的闭环校验。
3. 加入灰度策略（按用户群/设备风险动态启用）。
4. 在 CI 中加入“Dex 嵌入保护完整性”专项门禁指标。
