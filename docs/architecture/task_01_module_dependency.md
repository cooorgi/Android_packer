# Task-01 模块依赖图

```mermaid
flowchart LR
  SA[sample-app] --> RT[protection-runtime]
  RT --> CM[protection-common]
  BL[protection-build] --> CM
```

## 设计说明
- `protection-common` 仅承载共享模型与接口，禁止依赖 runtime/build 模块。
- `protection-runtime` 提供统一初始化入口 `ProtectionSdk.initialize(...)`。
- `protection-build` 仅保留构建侧扩展模型，后续 Task-03 在此基础上接入 Gradle 插件逻辑。
- `sample-app` 作为最小可运行样例，验证运行时初始化链路。
