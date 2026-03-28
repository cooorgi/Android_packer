# Task-16 后端策略与校验服务设计（可选）

## 1. 目标
- 提供客户端可联调的后端基础能力：
  - 策略发布/拉取/回滚
  - 完整性 token 校验（含防重放）
  - 风险统计聚合

## 2. 模块结构
- 新增模块：`protection-backend`
- 核心服务：
  - `PolicyService`
  - `IntegrityVerificationService`
  - `RiskStatsService`
- 启动入口：
  - `BackendMain`
  - `BackendHttpServer`

## 3. 接口约定
- `POST /api/v1/policy/publish?channel=&version=` + body（策略内容）
- `GET /api/v1/policy/pull?channel=`
- `POST /api/v1/policy/rollback?channel=`
- `POST /api/v1/integrity/verify?requestId=&token=`
- `POST /api/v1/risk/ingest?blocked=&falsePositive=&policyHit=`
- `GET /api/v1/risk/stats`

## 4. 关键机制
- 策略签名：HMAC-SHA256，发布即签名，拉取可验签。
- 回滚：按 channel 保留历史版本并支持回退。
- 防重放：`requestId` 在 TTL 窗口内不可重复通过。
- 风险统计：累计总量、阻断量、误报量、命中量及对应比率。

## 5. 可审计性
- 策略版本、签名、发布时间可追踪。
- 完整性校验返回状态/风险级别/原因码。
- 风险统计支持误报率、阻断率、命中率输出。
