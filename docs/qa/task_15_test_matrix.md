# Task-15 测试矩阵与灰度验收基线

## 1. 目标
- 建立可重复执行的上线前验收流程，输出可审计结论。

## 2. 设备与渠道矩阵
- 基线文件：`config/protection/test-matrix/device-matrix.csv`
- 覆盖要求：
  - Android API 26+（8.0+）
  - 主流 ROM（AOSP/OneUI/MIUI/EMUI/ColorOS/OriginOS）
  - 多渠道包（Google Play、厂商应用商店）

## 3. 篡改回归样本
- 基线文件：`config/protection/test-matrix/tamper-samples.txt`
- 样本类型：
  - 重签名
  - 资源替换
  - 常量补丁
  - Hook 注入
  - 调试器附加

## 4. 性能与稳定性阈值
- 基线文件：`config/protection/test-matrix/performance-thresholds.properties`
- 关键指标：
  - `build.max.seconds`
  - `crash.rate.max`
  - `false.positive.rate.max`
  - `block.rate.max`

## 5. 灰度放量策略
- 基线文件：`config/protection/test-matrix/rollout-plan.yaml`
- 分阶段放量：5% -> 20% -> 50% -> 100%
- 每阶段必须满足阈值门禁，否则触发回滚策略。

## 6. 自动验收脚本
- 脚本：`scripts/qa/run_task15_acceptance.ps1`
- 输出：
  - `build/reports/protection/task15/task_15_acceptance_report.json`
  - `build/reports/protection/task15/task_15_acceptance_report.md`
- 决策结果：
  - `PASS`
  - `CONDITIONAL_PASS`
  - `REJECT`
