# T23 - 资源载体增强

## 1. 任务编号
T23

## 2. 任务名称
资源载体结构升级与回收策略

## 3. 任务目标
将资源载体从单文件 envelope 升级为分片结构 + 元数据索引 + 生命周期回收控制。

## 4. 背景说明
当前资源载体为单个 `core_payload.dat`，治理粒度与恢复弹性不足。

## 5. 当前现状
- `EmbedDexToResTask` 已支持资源写入与索引文件
- 运行时可通过 `ResourceDexProvider` 读取

## 6. 任务范围
做什么：
- 支持多资源分片命名规范（按段号/层级）
- 增加索引版本、过期策略、回收策略字段
不做什么：
- 不改动业务资源目录结构规范以外内容

## 7. 依赖关系
- 前置：T21
- 后置：T24/T29

## 8. 设计方案
- `EmbedDexToResTask` 输出 `assets/protection/payload/*.bin`
- 生成 `payload_manifest.json`（version/items/hash/layout）
- runtime 由 `ResourceDexProvider` + manifest 组装

## 9. 涉及模块/类/文件
- `protection-build/EmbedDexToResTask`
- `protection-runtime/ResourceDexProvider`
- `config/protection/dex-embedding/baseline.properties`

## 10. 输入输出
- 输入：加密 payload
- 输出：资源分片 + manifest + 报告

## 11. 验收标准
- 分片资源可被 runtime 重组读取
- manifest 篡改可被检测

## 12. 测试方案
- 单测：manifest 解析与校验
- 集成：资源缺片/顺序错误/哈希错误场景

## 13. 风险与注意事项
- 资源压缩策略对读取时延有影响
- 渠道构建需保持资源命名稳定

## 14. 与“商业级壳化链路”的对应关系
提供可与 `.so` 互为备份的第二载体，提升可用性与对抗分层能力。

