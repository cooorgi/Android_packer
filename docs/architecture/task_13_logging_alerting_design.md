# Task-13 日志、告警与合规脱敏设计

## 1. 目标
- 在运行时建立可观测闭环：采样、脱敏、离线缓存、告警触发、指标统计。
- 与策略引擎事件口径保持一致，便于审计与联动处置。

## 2. 组件设计
- `SecurityEvent`：统一事件模型（类型、等级、时间戳、负载）。
- `SamplingPolicy`：按等级百分比采样，限制流量成本。
- `SensitiveDataRedactor`：对设备/账号等敏感字段做不可逆哈希脱敏。
- `OfflineEventQueue`：上报失败时本地排队，支持容量上限与保留时长清理。
- `AlertEngine`：高风险事件按阈值 + 时间窗触发，含去重窗口。
- `SecurityLogger`：编排采样、脱敏、上报、离线恢复、告警和指标记录。
- `SecurityEventFactory`：将完整性、风险、策略决策结果映射为统一事件。

## 3. 事件口径
- `policy_decision`：
  - `policyAction`：`ALLOW`/`DEGRADE`/`BLOCK`
  - `policyVersion`
  - `reasonCodes`、`reasonCount`
- `runtime_risk`：
  - `riskScore`、`riskLevel`、`signalCount`
- `integrity_check`：
  - `integrityScore`、`integrityStatus`、`riskLevel`、`eventCount`

## 4. 指标定义
- 发送与缓存：
  - `sent_total`
  - `queued_offline_total`
  - `flush_failed_total`
  - `dropped_sampling_total`
- 告警：
  - `alert_triggered_total`
  - `alert_emit_failed_total`
- 维度指标：
  - `event.<eventType>.total`
  - `severity.<low|medium|high>.total`
  - `policy_action.<ALLOW|DEGRADE|BLOCK>.total`

## 5. 关键流程
1. 收到事件后先做采样判定。
2. 通过采样的事件先做字段脱敏再参与后续流程。
3. 事件尝试上报；失败则进入离线队列。
4. 下一次上报成功后自动冲刷离线队列。
5. 高风险事件按阈值与窗口触发告警，并通过去重窗口抑制告警风暴。

## 6. 验收映射
- 敏感字段不明文：`SensitiveDataRedactor` + 单测。
- 高风险告警时效：`AlertEngine` 阈值/窗口 + 单测。
- 离线日志恢复：`OfflineEventQueue` + `SecurityLogger.flushOffline` + 单测。
- 指标口径对齐：`SecurityEventFactory` 与 `policy_action.*` 指标 + 单测。
