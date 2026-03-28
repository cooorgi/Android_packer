# Task-08 本地完整性校验设计

## 1. 目标
- 建立本地完整性校验基线：签名指纹 + 关键资产哈希 + 风险评分输出。

## 2. 模型
- `IntegrityCheckConfig`
  - allowed signatures
  - required asset hashes
  - score threshold / penalty weights
- `IntegrityCheckInput`
  - runtime signatures
  - runtime asset hashes
  - deep check 开关
- `IntegrityCheckResult`
  - score / status / riskLevel / events

## 3. 校验器
- `LocalIntegrityChecker`
  - `evaluate(config, input)`
  - 支持轻量校验（仅签名）与深度校验（签名+资产）

## 4. 事件标准
- `SIGNATURE_MISMATCH`
- `ASSET_MISSING`
- `ASSET_HASH_MISMATCH`

## 5. 风险分级
- `score >= 80`：`LOW`
- `50 <= score < 80`：`MEDIUM`
- `< 50`：`HIGH`

状态判定：
- `score >= threshold`：`PASS`
- 否则：`FAIL`
