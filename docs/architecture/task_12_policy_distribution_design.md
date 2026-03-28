# Task-12 策略下发与本地回退设计

## 1. 目标
- 实现策略拉取、签名验证、版本比较、本地缓存与回滚流程。

## 2. 组件
- `PolicyFetcher`
  - 拉取最新策略包（本地/网络实现可替换）
- `PolicySignatureVerifier`
  - HMAC-SHA256 签名校验
- `PolicyDistributionManager`
  - 刷新流程编排与状态输出
- `PolicyCache`
  - 当前策略与历史版本缓存、回滚

## 3. 生效流程
1. fetch
2. context 过滤（channel/deviceTag）
3. verify signature
4. compare version
5. activate and cache

## 4. 失败策略
- 拉取失败：`FETCH_FAILED`，保持旧版本
- 验签失败：`VERIFY_FAILED`，保持旧版本
- 版本非更新：`SKIPPED_OLD_VERSION`
- 上下文不匹配：`SKIPPED_CONTEXT`

## 5. 回滚
- `rollback()` 将 active 策略回退到前一版本
- 无历史版本时 `ROLLBACK_SKIPPED`
