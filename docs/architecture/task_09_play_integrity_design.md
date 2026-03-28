# Task-09 Play Integrity 客户端接入设计

## 1. 目标
- 建立可测试的 Play Integrity 客户端抽象，覆盖 nonce 生成、防重放、结果归一化与异常降级。

## 2. 组件
- `PlayIntegrityProvider`
  - 外部 API 抽象（便于替换真实实现）
- `PlayIntegrityClient`
  - 发起请求、处理异常、归一化结果
- `NonceGenerator` + `NonceRegistry`
  - nonce 生成与 TTL 防重放
- `PlayIntegrityCheckResult`
  - `status/riskLevel/errorCode/normalizedSignals`

## 3. 归一化字段
- `play.app_recognized`
- `play.device_integrity`
- `play.license_valid`

## 4. 分级策略
- 全通过：`PASS` / `LOW`
- 部分通过：`WARN` / `MEDIUM`
- 多项失败：`FAIL` / `HIGH`
- 运行异常或 nonce 重放：`ERROR` / `HIGH`

## 5. 当前边界
- 当前为客户端抽象层与可测试实现（`MockPlayIntegrityProvider`）。
- 后续可在 Android 环境接入真实 Play Integrity SDK 与服务端校验链路。
