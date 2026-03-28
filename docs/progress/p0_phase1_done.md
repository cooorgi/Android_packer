# P0 阶段修复完成说明（Phase-1）

## 范围
- P0-1 后端密钥治理与管理接口鉴权
- P0-2 UNKNOWN 门禁阻断
- P0-3 真实签名链路骨架

## 完成项
1. 后端去硬编码密钥，改为配置 + 环境变量注入。
2. 管理接口新增 HMAC 签名鉴权（含 timestamp/nonce/replay/clock skew 校验）。
3. 管理接口默认限制为 loopback，支持按配置开放。
4. CI gate 将 UNKNOWN/ERROR/FAILED 映射为 P0 并阻断。
5. 无阶段报告时 CI gate 阻断。
6. 包签名链路支持 AUTO/APKSIGNER/JARSIGNER/SIMULATION 四种模式。
7. 在 AUTO 模式下缺少真实签名前置时可控降级，并在报告中显式标记。

## 核心配置
- 后端配置：`config/protection/backend/baseline.properties`
- 签名配置样例：`config/protection/package-hardening/signing-baseline.properties`

## 验证建议
- `./gradlew.bat :protection-backend:test`
- `./gradlew.bat :protection-build:test`
- `./gradlew.bat clean build`

## 后续（P1）
- 接入 Android Gradle Plugin Variant 真实构建链
- 打通 build/runtime/backend 配置装配闭环
- 修复 version/signature/policy 中优先级问题
