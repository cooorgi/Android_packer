# Task-11 策略引擎与分级处置设计

## 1. 目标
- 汇聚完整性、Play Integrity、运行时风险三类输入，输出可解释决策动作。

## 2. 输入模型
- `PolicyInput`
  - `IntegrityCheckResult`
  - `PlayIntegrityCheckResult`
  - `RuntimeRiskResult`

## 3. 配置模型
- `PolicyConfig`
  - `minIntegrityScore`
  - `riskScoreDegradeThreshold`
  - `riskScoreBlockThreshold`
  - `blockOnPlayFail`
  - `version`

## 4. 决策输出
- `PolicyDecision`
  - `action`：`ALLOW` / `DEGRADE` / `BLOCK`
  - `reasonCodes`
  - `audit`（输入快照）
  - `policyVersion`

## 5. 决策规则（默认）
- 高风险分数命中 block 阈值 -> `BLOCK`
- 完整性分数不足 / 风险分数命中 degrade / Play 为 warn -> `DEGRADE`
- 其余 -> `ALLOW`
- `blockOnPlayFail=true` 且 Play fail/error -> `BLOCK`

## 6. 热更新与回滚
- `PolicyManager`
  - `update(nextConfig)`
  - `rollback()`
