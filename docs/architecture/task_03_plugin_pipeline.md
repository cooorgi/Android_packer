# Task-03 构建插件任务编排设计

## 1. 插件 ID 与扩展
- 插件 ID：`com.cooorgi.protection.build`
- 扩展名：`protection`

扩展能力：
- `enabled`：总开关
- `failOnCriticalChecks`：关键检查失败是否阻断
- `profile(name) { ... }`：按 profile 配置阶段开关
- `clearProfiles()`：清空默认 profile（用于严格场景）

## 2. 任务链
每个 profile 自动生成以下任务链：
1. `prepare`
2. `obfuscation`
3. `stringProtection`
4. `resourceProtection`
5. `packageHardening`

并聚合为：
- `protection<Profile>Pipeline`
- `protectionPipeline`（聚合所有 profile）

## 3. 阶段开关策略
- 每个阶段可独立关闭。
- 关闭阶段不会中断链路，会生成 `SKIPPED` 报告用于审计。

## 4. 产物与可观测性
- 每个阶段输出报告文件：
  - `build/reports/protection/<profile>/<stage>.txt`
- 报告字段包含：
  - 时间戳
  - profile
  - stage
  - status（`EXECUTED` / `SKIPPED`）
