# Android 生产级壳化链路蓝图（基于当前 Dex 嵌入分析）

## 1. 当前差距分析

### 1.1 当前已实现能力
- 构建期链路：`Extract -> Split -> Encrypt -> EmbedSo/EmbedRes`
- 运行时链路：`source -> decrypt -> verify -> classloader`
- 配置与策略联动：`DexEmbedConfig + DexLoadOrchestrator + Policy/Risk`
- 壳层阶段入口：`attachBaseContext/onCreate` 框架已存在

### 1.2 关键短板（当前代码）
- 未真实接入 AGP Variant API（输入仍可落在静态目录）
- `ExtractDexTask` 仍偏“复制第一个 dex”模式
- `.so` 载体是 stub 容器，不是 native 真实闭环
- 外层封装递归链历史上不完整（已开始补齐，仍需全链统一）
- 明文落盘窗口仍存在（管理与回收需加强）
- 缺少生产级壳层生命周期状态机
- 缺少 APK/AAB 回注 + 重签名发布闭环

### 1.3 生产级总体差距判断
- 当前定位：可验证 PoC / 工程骨架
- 商业级必须优先补齐：T18/T19/T22/T24/T29/T30
- 第二阶段优化：分段策略细化、策略联动细粒度、性能和兼容性优化

## 2. 总体任务清单

完整任务集见：[docs/tasks_shellization/index.md](D:/program/github/Android/docs/tasks_shellization/index.md)

优先级建议：
1. 闭环优先：T18/T19/T21/T22/T23/T24/T29
2. 对抗增强：T20/T25/T26/T27/T28
3. 质量治理：T30/T31

## 3. 对抗性防御增强方案（工程化）

### 3.1 Dex 载体分层
- 主载体：`.so`（核心高敏段）
- 辅载体：`assets`（回退段与冗余段）
- 分级保护：核心段/通用段分别配置不同策略

### 3.2 递归解封装链
- 统一 envelope 语义：`STUB -> SEG -> ENC -> payload`
- 每层都包含版本、哈希、签名字段
- 解封装与校验保持同构顺序，避免“只解不验”

### 3.3 加载链完整性
- 启动前：配置、签名、策略快照校验
- 加载中：段完整性与载体一致性校验
- 加载后：类可达性与行为门控校验

### 3.4 内存与落盘控制
- 内存加载优先；落盘仅作兼容回退
- 临时文件最短生命周期与失败即清理
- 增加严格模式：禁止落盘回退

### 3.5 生命周期阶段化加载
- attach：最小核心引导段
- onCreate：核心业务段
- 业务触发：按需功能段

### 3.6 风险联动
- 低风险：标准加载
- 中风险：降级路径（native 优先、限制扩展段）
- 高风险：阻断核心载荷并仅允许基础能力

### 3.7 可维护性
- 配置化（profile/channel/strict/fallback）
- 模块边界保持：`build/runtime/loader/native`
- 每项增强必须配套测试与 CI gate

## 4. 生产级壳化链路蓝图

### 4.1 构建期链路图

```mermaid
flowchart LR
    A[AGP Variant Dex] --> B[核心 Dex 剥离]
    B --> C[分段与索引]
    C --> D[加密封装]
    D --> E1[写入 Native 载体]
    D --> E2[写入资源载体]
    E1 --> F[APK/AAB 回注]
    E2 --> F
    F --> G[重签名与验证]
    G --> H[发布产物]
```

### 4.2 运行时链路图

```mermaid
flowchart TD
    A[Shell attach/onCreate] --> B[读取配置与策略]
    B --> C{风险与策略判定}
    C -->|BLOCK| X[阻断/降级]
    C -->|ALLOW/DEGRADE| D[读取载体 so/assets]
    D --> E[递归解封装 STUB/SEG/ENC]
    E --> F[多阶段完整性校验]
    F --> G[ClassLoader 加载]
    G --> H[生命周期清理与事件上报]
```

### 4.3 模块关系图

```mermaid
flowchart LR
    subgraph Build
      B1[protection-build]
    end
    subgraph Runtime
      R1[protection-runtime]
      L1[protection-loader]
    end
    subgraph Native
      N1[protection-native]
    end
    subgraph Governance
      C1[config/protection]
      Q1[CI Gate + QA]
    end
    B1 --> N1
    B1 --> R1
    L1 --> R1
    R1 --> N1
    C1 --> B1
    C1 --> R1
    Q1 --> B1
    Q1 --> R1
    Q1 --> L1
```

## 5. 配置与治理链路
- 配置来源：`baseline.properties` + profile/channel + 环境变量
- 密钥治理：`dex.encryption.key.env` 与 `dex.index.signature.key.env`
- 策略治理：`strict/fallback` + risk/policy 联动动作
- 报告治理：构建报告、运行时事件、CI gate 统一归档

## 6. 测试链路
- 功能：构建与运行时路径正确性
- 兼容：Android 版本、ABI、渠道差异
- 性能：启动耗时、内存峰值、包体积变化
- 篡改：segment/hash/signature/载体缺失场景
- 回归：关键任务变更后自动回归

## 7. CI/CD 链路
- 自动构建：variant + protection pipeline
- 自动校验：签名、完整性、测试矩阵
- 自动报告：机器可读 JSON + 人工审阅 Markdown
- 自动门禁：P0/P1 风险阈值阻断

## 8. 分阶段落地建议

### Phase 1（先打通生产闭环）
- T18/T19/T22/T23/T24/T29
- 目标：真实输入、真实载体、真实回注签名可发布

### Phase 2（增强对抗性）
- T20/T21/T25/T26/T27/T28
- 目标：递归封装、阶段加载、完整性与策略联动增强

### Phase 3（完善治理与测试）
- T30/T31
- 目标：建立持续回归、CI 门禁、发布审计闭环

