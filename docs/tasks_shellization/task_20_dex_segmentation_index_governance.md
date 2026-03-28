# T20 - Dex 分段与索引治理增强

## 1. 任务编号
T20

## 2. 任务名称
分段策略升级与索引元数据治理

## 3. 任务目标
将当前平均分段升级为可配置分段策略，并标准化索引 schema 与签名治理。

## 4. 背景说明
当前 `splitEvenly` 简单平均分段，易被快速重组，策略表达弱。

## 5. 当前现状
- 支持 `PDEX-SEG-V1`
- 支持可选 HMAC 索引签名

## 6. 任务范围
做什么：
- 增加分段策略：按模块/敏感级别/大小阈值
- 统一 segment index schema（版本、序号、依赖、哈希）
不做什么：
- 不引入高复杂对抗算法

## 7. 依赖关系
- 前置：T19
- 后置：T21/T27

## 8. 设计方案
- 新增 `SegmentationStrategy` 枚举与策略实现
- `SplitDexSegmentsTask` 输出版本化索引 `pdex_index_v2.json`
- 保持 V1 向后兼容读取

## 9. 涉及模块/类/文件
- `protection-build/SplitDexSegmentsTask`
- 新增 `protection-build/.../SegmentationPlanner`
- `config/protection/dex-embedding/baseline.properties`

## 10. 输入输出
- 输入：`core-extracted.dex`
- 输出：多段 envelope + 版本化索引 + 报告

## 11. 验收标准
- 至少支持 2 种分段策略
- 索引签名校验在 runtime 侧可通过

## 12. 测试方案
- 单测：分段稳定性、索引一致性
- 篡改测试：段顺序/哈希篡改应失败

## 13. 风险与注意事项
- 分段过细会增加启动时恢复成本
- 签名 key 需统一治理

## 14. 与“商业级壳化链路”的对应关系
提供“可治理、可演进、可审计”的分段基础设施，是后续递归封装与完整性链的骨干。

