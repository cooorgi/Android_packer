# Dex 嵌入与加载技术分析（基于当前代码）

> 分析范围：`protection-build`、`protection-runtime`、`protection-loader`、`native/protection-dex-loader`、`config/protection/dex-embedding`  
> 分析方式：仅基于当前仓库代码与测试，不做脱离实现的推断。  
> 合规边界：仅用于合法 Android 应用保护工程分析。

## 1. 项目中 Dex 嵌入与加载总体概览

根据当前代码，项目**已具备 Dex 嵌入/加载的工程链路骨架，并实现了可运行的 Java 级处理与加载流程**，但整体仍偏向“可验证 PoC + 框架化实现”，尚未达到完整 Android 生产级壳化链路。

- 构建期有完整任务链：提取 -> 分段 -> 加密 -> 嵌入 `.so` -> 嵌入资源。
- 运行时有加载链：payload source -> 解封装/解密 -> 完整性校验 -> ClassLoader 加载。
- 有策略联动：可根据风险与策略决定阻断或偏好 native source。
- 关键不足：`.so` 载体当前是“文件后缀为 `.so` 的容器桩”；Dex 真正从编译产物剥离和回注 APK 的闭环尚未打通。

参考：
- [ProtectionBuildPlugin.java#L48](D:/program/github/Android/protection-build/src/main/java/com/cooorgi/protection/build/ProtectionBuildPlugin.java#L48)
- [DexEmbedManager.java#L11](D:/program/github/Android/protection-runtime/src/main/java/com/cooorgi/protection/runtime/dexembed/DexEmbedManager.java#L11)
- [ShellLoaderCoordinator.java#L14](D:/program/github/Android/protection-loader/src/main/java/com/cooorgi/protection/loader/ShellLoaderCoordinator.java#L14)

---

## 2. 构建期 Dex 处理逻辑

### 2.1 从哪里开始处理 Dex

入口是 Gradle 插件 `ProtectionBuildPlugin`，在 profile pipeline 中注册并串联 Dex 相关任务：

1. `ExtractDexTask`
2. `SplitDexSegmentsTask`
3. `EncryptDexPayloadTask`
4. `EmbedDexToSoTask`
5. `EmbedDexToResTask`

并通过 `dependsOn` 固定顺序执行。  
参考：[ProtectionBuildPlugin.java#L48](D:/program/github/Android/protection-build/src/main/java/com/cooorgi/protection/build/ProtectionBuildPlugin.java#L48)、[ProtectionBuildPlugin.java#L79](D:/program/github/Android/protection-build/src/main/java/com/cooorgi/protection/build/ProtectionBuildPlugin.java#L79)

### 2.2 输入与编译产物关系

根据当前实现，Dex 输入默认来自 `config/protection/dex-embedding/input`，不是直接从 AGP variant 的 `classes*.dex` 输出目录自动接入。

参考：
- [ProtectionExtension.java#L24](D:/program/github/Android/protection-build/src/main/java/com/cooorgi/protection/build/ProtectionExtension.java#L24)
- [config/protection/dex-embedding/baseline.properties](D:/program/github/Android/config/protection/dex-embedding/baseline.properties)

### 2.3 各步骤行为（按代码实际）

1. 提取（Extract）
- 通过 `findPrimaryDex` 递归找第一个 `.dex` 文件并直接复制。
- 读取 `core-class-list.txt`，但目前只是记录“选中类数量”，尚未做真实类迁移/剥离。

参考：
- [DexEmbeddingSupport.java#L20](D:/program/github/Android/protection-build/src/main/java/com/cooorgi/protection/build/DexEmbeddingSupport.java#L20)
- [ExtractDexTask.java#L77](D:/program/github/Android/protection-build/src/main/java/com/cooorgi/protection/build/ExtractDexTask.java#L77)
- [ExtractDexTask.java#L97](D:/program/github/Android/protection-build/src/main/java/com/cooorgi/protection/build/ExtractDexTask.java#L97)

2. 分段（Split）
- `segmentationMode=NONE` 或不满足条件时 passthrough。
- 否则按“平均字节切分”（`splitEvenly`）分段。
- 生成 `PDEX-SEG-V1` 文本 envelope，段内容以 Base64 写入；可选 HMAC-SHA256 索引签名。

参考：
- [SplitDexSegmentsTask.java#L115](D:/program/github/Android/protection-build/src/main/java/com/cooorgi/protection/build/SplitDexSegmentsTask.java#L115)
- [SplitDexSegmentsTask.java#L141](D:/program/github/Android/protection-build/src/main/java/com/cooorgi/protection/build/SplitDexSegmentsTask.java#L141)
- [SplitDexSegmentsTask.java#L159](D:/program/github/Android/protection-build/src/main/java/com/cooorgi/protection/build/SplitDexSegmentsTask.java#L159)

3. 加密（Encrypt）
- `mode=NONE` 时 passthrough。
- `mode=AES_GCM` 时，读取环境变量中的 Base64 key，使用 `AES/GCM/NoPadding`。
- 输出 `PDEX-ENC-V1` 文本 envelope（`iv_base64`、`cipher_base64`、`plain_sha256`）。

参考：
- [EncryptDexPayloadTask.java#L161](D:/program/github/Android/protection-build/src/main/java/com/cooorgi/protection/build/EncryptDexPayloadTask.java#L161)
- [EncryptDexPayloadTask.java#L172](D:/program/github/Android/protection-build/src/main/java/com/cooorgi/protection/build/EncryptDexPayloadTask.java#L172)

4. 嵌入（Embed）
- `.so` 与资源嵌入任务都调用 `buildProtectedEnvelope`，统一包装为 `PDEX-STUB-V1` + `payload_base64`。
- `.so` 输出路径为 `.../native/libcore_payload.so`；资源输出为 `.../assets/core_payload.dat`。

参考：
- [EmbedDexToSoTask.java#L96](D:/program/github/Android/protection-build/src/main/java/com/cooorgi/protection/build/EmbedDexToSoTask.java#L96)
- [EmbedDexToResTask.java#L99](D:/program/github/Android/protection-build/src/main/java/com/cooorgi/protection/build/EmbedDexToResTask.java#L99)
- [DexEmbeddingSupport.java#L47](D:/program/github/Android/protection-build/src/main/java/com/cooorgi/protection/build/DexEmbeddingSupport.java#L47)

---

## 3. Dex 嵌入到 `.so` 的逻辑

### 3.1 是否存在 `.so` 嵌入逻辑

存在。`EmbedDexToSoTask` 会将输入 payload 封装后写到 `libcore_payload.so` 文件。

### 3.2 实际写入方式

当前不是 ELF section 注入，也不是 NDK 二进制 patch；是**将文本 envelope 字节写入一个 `.so` 后缀文件**（容器桩）。

示例（简化）：
```java
byte[] envelope = DexEmbeddingSupport.buildProtectedEnvelope(payload, ... , "so");
Files.write(outputSo.toPath(), envelope);
```
位置：[EmbedDexToSoTask.java#L96](D:/program/github/Android/protection-build/src/main/java/com/cooorgi/protection/build/EmbedDexToSoTask.java#L96)

### 3.3 Native 层读取接口现状

`native/protection-dex-loader` 提供了 C 层接口 `protection_get_embedded_dex`，但返回的是固定 stub 字节，未与构建期产物自动联动。

参考：
- [dex_payload_provider.c#L12](D:/program/github/Android/native/protection-dex-loader/dex_payload_provider.c#L12)
- [README.md](D:/program/github/Android/native/protection-dex-loader/README.md)

结论：`.so` 侧目前是工程接入点和占位实现，尚非“真实 so 内嵌 payload + JNI 取回”闭环。

---

## 4. Dex 嵌入到资源文件的逻辑

存在。`EmbedDexToResTask` 将 payload 封装为 `PDEX-STUB-V1`，写入 `assets` 风格路径文件（默认 `core_payload.dat`）。

示例（简化）：
```java
byte[] envelope = DexEmbeddingSupport.buildProtectedEnvelope(payload, ... , "resource");
Files.write(resourceFile.toPath(), envelope);
```
位置：[EmbedDexToResTask.java#L99](D:/program/github/Android/protection-build/src/main/java/com/cooorgi/protection/build/EmbedDexToResTask.java#L99)

索引信息会写入 JSON（carrier/profile/channel/payloadSha256/payloadName）。

---

## 5. Dex 数据处理（压缩 / XOR / 分块）

### 5.1 是否压缩

根据当前代码判断：**未实现 Dex 压缩处理**（未见 gzip/deflate/LZ 等处理逻辑）。

### 5.2 是否 XOR

根据当前代码判断：**未实现 XOR**。

### 5.3 已实现的数据处理

- 分段：`splitEvenly` 按字节平均切分。
- 编码：segment 与 payload 通过 Base64 写入 envelope 文本。
- 加密：可选 AES-GCM（环境变量 key）。
- 哈希：SHA-256 用于 payload/segment 校验。
- 索引签名：可选 HMAC-SHA256（分段 canonical index）。

### 5.4 对“压缩+XOR+分块后分别嵌入 so/资源”的直接回答

不是这条链。  
当前实际链路是：**提取/可选分段/可选 AES-GCM -> 封装文本 envelope -> 写入 `.so` 文件或资源文件**。  
其中“压缩”和“XOR”未实现；“分块”已实现（分段 envelope）；“.so”嵌入为 stub 容器写文件。

---

## 6. Dex 重组逻辑

运行时 `DefaultDexPayloadDecryptor` 支持三种 envelope：

1. `PDEX-ENC-V1`：AES-GCM 解密后递归再解封装。  
2. `PDEX-SEG-V1`：按 `segment_0..n` 顺序拼接重组。  
3. `PDEX-STUB-V1`：读取 `payload_base64` 并直接返回解码结果。

参考：
- [DefaultDexPayloadDecryptor.java#L19](D:/program/github/Android/protection-runtime/src/main/java/com/cooorgi/protection/runtime/dexembed/DefaultDexPayloadDecryptor.java#L19)
- [DefaultDexPayloadDecryptor.java#L67](D:/program/github/Android/protection-runtime/src/main/java/com/cooorgi/protection/runtime/dexembed/DefaultDexPayloadDecryptor.java#L67)

重组时机：在加载前完成（`DexEmbedManager.load` 内先 decrypt，再交给 ClassLoader）。

---

## 7. 运行时加载逻辑

### 7.1 入口与时机

- SDK 层入口：`ProtectionSdk.loadEmbeddedDex` / `loadEmbeddedDexWithPolicy`。
- 壳层协调入口：`ShellLoaderCoordinator.onAttachBaseContext`、`onCreate`。

参考：
- [ProtectionSdk.java#L96](D:/program/github/Android/protection-runtime/src/main/java/com/cooorgi/protection/runtime/ProtectionSdk.java#L96)
- [ShellLoaderCoordinator.java#L15](D:/program/github/Android/protection-loader/src/main/java/com/cooorgi/protection/loader/ShellLoaderCoordinator.java#L15)

### 7.2 加载顺序（实际代码）

1. 读取 `DexEmbedConfig`（properties）。  
2. 根据 policy/risk 决定是否阻断以及 source 优先级。  
3. 遍历 source 读取 payload（native/resource）。  
4. decrypt + integrity verify + 可选 expected hash 校验。  
5. 写入工作目录 payload 文件。  
6. 用 `SecureClassLoader` 加载（优先 InMemoryDexClassLoader）。  
7. 根据配置删除临时 payload 文件。  

参考：
- [DexLoadOrchestrator.java#L32](D:/program/github/Android/protection-runtime/src/main/java/com/cooorgi/protection/runtime/dexembed/DexLoadOrchestrator.java#L32)
- [DexEmbedManager.java#L50](D:/program/github/Android/protection-runtime/src/main/java/com/cooorgi/protection/runtime/dexembed/DexEmbedManager.java#L50)
- [SecureClassLoader.java#L16](D:/program/github/Android/protection-runtime/src/main/java/com/cooorgi/protection/runtime/dexembed/SecureClassLoader.java#L16)

### 7.3 一次性/分阶段/按需

- `DexEmbedManager` 对单次调用来说是“一次性加载一个成功 source”。
- `ShellLoaderCoordinator` 支持 attach/onCreate 两阶段触发（可开关）。
- 代码里没有按类粒度的懒加载计划器，更多是“阶段性触发 + source 优选”。

### 7.4 ClassLoader 技术

- 首选 `dalvik.system.InMemoryDexClassLoader`（反射）。
- 次选 `dalvik.system.DexClassLoader`。
- 非 Android 回退 `URLClassLoader`（用于 JVM 测试/本地验证）。

参考：[SecureClassLoader.java#L34](D:/program/github/Android/protection-runtime/src/main/java/com/cooorgi/protection/runtime/dexembed/SecureClassLoader.java#L34)

---

## 8. 核心模块与类说明

- `protection-build`
  - `ExtractDexTask`：找并复制输入 Dex，输出元数据/报告。
  - `SplitDexSegmentsTask`：分段、索引、可选 HMAC 签名。
  - `EncryptDexPayloadTask`：可选 AES-GCM 加密，输出 ENC envelope。
  - `EmbedDexToSoTask` / `EmbedDexToResTask`：封装并写入对应载体。
- `protection-runtime`
  - `DexEmbedManager`：加载主控（source->decrypt->verify->classloader）。
  - `DefaultDexPayloadDecryptor`：解析 STUB/SEG/ENC。
  - `DexPayloadIntegrityVerifier`：hash 与 segment 索引签名验证。
  - `SecureClassLoader`：ClassLoader 选择与实例化。
  - `DexLoadOrchestrator`：策略和风险联动入口。
- `protection-loader`
  - `ShellLoaderCoordinator`：attach/onCreate 阶段编排。
- `native/protection-dex-loader`
  - `dex_payload_provider.c`：native payload provider stub。

---

## 9. 关键技术总结

1. Dex 提取：`findPrimaryDex + copy`，作用是形成独立 payload 输入；当前强度为骨架。  
2. Dex 分段：平均分片 + `PDEX-SEG-V1`，作用是避免单块明文；强度中等（结构简单）。  
3. Dex 加密：AES-GCM + 环境变量密钥，作用是提升离线读取门槛；强度中等，依赖密钥治理。  
4. 载体封装：`PDEX-STUB-V1` 包装写入 `.so`/资源，作用是统一载体格式；当前 `.so` 仍为 stub。  
5. 完整性：SHA-256 + HMAC 索引签名，作用是检测篡改；签名门控可配置。  
6. 动态加载：InMemoryDexClassLoader / DexClassLoader，作用是运行时恢复执行。  
7. 策略联动：risk/policy 可阻断或偏好 native source，作用是风险环境收敛。

---

## 10. 流程图

### 10.1 构建期 Dex 处理流程

```mermaid
flowchart TD
    A[输入目录 dex.embedding.input] --> B[ExtractDexTask]
    B --> C{SplitDexSegmentsTask}
    C -->|NONE/不满足分段条件| C1[Passthrough]
    C -->|开启分段| C2[PDEX-SEG-V1 分段封装]
    C1 --> D[EncryptDexPayloadTask]
    C2 --> D
    D -->|NONE| D1[Passthrough]
    D -->|AES_GCM| D2[PDEX-ENC-V1 加密封装]
    D1 --> E[EmbedDexToSoTask]
    D2 --> E
    E --> F[EmbedDexToResTask]
    E --> G[libcore_payload.so (stub container)]
    F --> H[assets/core_payload.dat]
```

说明：任务链是真实可执行的，但目前默认输入并非自动接 AGP 输出，且 `.so` 为容器桩。

### 10.2 运行时 Dex 加载流程

```mermaid
flowchart TD
    A[ShellLoaderCoordinator attach/onCreate] --> B[读取 DexEmbedConfig]
    B --> C[DexLoadOrchestrator 策略/风险判定]
    C -->|BLOCK/高风险严格模式| X[FAILED]
    C --> D[遍历 DexPayloadSource]
    D --> E[DexEmbedManager.decrypt]
    E --> F[DexPayloadIntegrityVerifier]
    F --> G[写入 workingDirectory]
    G --> H[SecureClassLoader]
    H -->|InMemoryDexClassLoader 优先| I[SUCCESS]
    H -->|DexClassLoader/URLClassLoader 回退| I
```

说明：当前支持阶段触发和失败降级；未形成“应用壳自动接管 + 业务按需分段加载”的完整产品级状态机。

---

## 11. 当前实现评估与改进建议

### 11.1 实现成熟度判断

- Dex 处理链：**已打通（构建任务级）**  
- Dex 嵌入载体：**部分实现（`.so` 为 stub，资源载体可用）**  
- Dex 运行时加载：**已实现核心链路（含策略联动）**  
- Android 生产闭环：**未完整打通**（AGP variant 输入、APK 回注、JNI 实载体绑定仍缺）

### 11.2 已打通链路

- 构建：Extract -> Split -> Encrypt -> EmbedSo/EmbedRes。  
- 运行时：source -> decrypt -> verify -> classloader。  
- 治理：配置与 strict/fallback、索引签名门控、风险策略联动。

### 11.3 占位/短板（根据当前代码判断）

1. 提取仍是“复制第一个 dex”，未做真实核心类剥离。  
2. `.so` 嵌入目前不是 ELF 真嵌入，仅容器文件。  
3. 构建输入目录未直接接 AGP variant 产物。  
4. 当前 `PDEX-STUB-V1` 解封装后不递归处理；若外层包裹了 `PDEX-SEG/ENC`，需额外适配解析链。  
5. `DexEmbedManager` 先落盘再加载，内存加载路径仍有明文落盘窗口。  

### 11.4 优先改进建议

1. 把 Dex 输入切到 AGP Variant API，完成真实编译产物接入。  
2. 让运行时解封装支持“STUB -> SEG/ENC 递归解析”，并与签名校验联动。  
3. 将 `.so` 载体从 stub 过渡到 JNI 实取数与产物注入链。  
4. 在内存加载路径减少明文落盘（或落盘加密 + 生命周期擦除）。  
5. 在壳层增加更清晰的生命周期状态机（attach/onCreate/业务触发阶段）。

