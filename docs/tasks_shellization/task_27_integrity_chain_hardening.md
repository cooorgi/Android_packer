# T27 - 完整性校验链增强

## 1. 任务编号
T27

## 2. 任务名称
多阶段完整性校验（启动前/加载中/加载后）

## 3. 任务目标
将完整性校验从“单点 hash/signature”升级为多阶段链路校验与统一判定。

## 4. 背景说明
当前有 payload hash、segment 签名，但缺少全链路阶段化判定与载体一致性校验。

## 5. 当前现状
- `DexPayloadIntegrityVerifier` 已实现基本校验
- `DexEmbedManager` 在加载前执行校验

## 6. 任务范围
做什么：
- 增加载体来源校验与加载后类可达校验
- 输出统一完整性事件模型
不做什么：
- 不加入平台外高风险对抗技术

## 7. 依赖关系
- 前置：T20/T21/T24
- 后置：T28/T30

## 8. 设计方案
- 新增 `IntegrityStage`（PRELOAD/INFLIGHT/POSTLOAD）
- `DexLoadResult` 增加 integrity evidence 字段
- 严格模式下任一阶段失败阻断

## 9. 涉及模块/类/文件
- `protection-runtime/DexPayloadIntegrityVerifier`
- `protection-runtime/DexEmbedManager`
- `protection-runtime/logging/SecurityEvent*`

## 10. 输入输出
- 输入：envelope、plain payload、config、载体信息
- 输出：阶段校验结论与可审计事件

## 11. 验收标准
- 三阶段校验可独立追踪
- 篡改样例至少覆盖 5 种失败路径

## 12. 测试方案
- 单测：每个 stage 的 pass/fail
- 集成：模拟篡改并验证 gate 阻断

## 13. 风险与注意事项
- 校验开销影响启动耗时
- 日志要做脱敏处理

## 14. 与“商业级壳化链路”的对应关系
完整性链直接决定防篡改可信度，是商业评审中的核心指标。

