# Task-14 CI/CD 与多变体发布设计

## 1. 目标
- 将保护任务链接入 CI/CD，形成可阻断门禁。
- 支持多变体发布产物命名规范化，保证可追溯。
- 输出机器可读报告，供审计系统或自动化平台消费。

## 2. 关键设计
- 插件扩展新增 CI 维度配置：
  - `releaseVersion`
  - `buildNumber`
  - `gateBlockOnP0/P1/P2`
- Profile 配置新增：
  - `channel`
  - `protectionMode`
- 包加固产物统一命名：
  - `<artifact>-<version>-<channel>-b<build>-<mode>.<ext>`

## 3. 新增门禁任务
- `ProtectionCiGateTask`
  - 输入：各阶段报告（prepare/obfuscation/rules/string/resource/package）
  - 输出：
    - `pipeline-gate.txt`
    - `pipeline-report.json`
  - 规则：
    - `FAILED*` -> `P0`
    - `WARN*` / `FALLBACK*` -> `P1`
    - `SKIPPED*` -> `P2`
  - 阻断策略由 `gateBlockOnP0/P1/P2` 控制。

## 4. 流程编排
1. 各保护任务执行并输出文本报告。
2. `protection<Profile>CiGate` 聚合报告并评估门禁。
3. 门禁通过：流水线继续；门禁阻断：任务失败并输出原因。

## 5. 可追溯性
- 所有阶段产物与报告保持 `build/reports/protection/<profile>/` 隔离。
- 机器报告包含：
  - profile/channel/version/build/mode
  - 每阶段状态与严重级别
  - gate 结果与阻断原因

## 6. CI 落地
- 新增 GitHub Actions：
  - `.github/workflows/protection-ci.yml`
- 采用矩阵并行执行插件功能测试，覆盖多 profile 与 mode 组合。
