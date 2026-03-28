# Task-15 测试矩阵与灰度验收设计

## 1. 设计目标
- 将上线前验证流程结构化为“矩阵配置 + 自动执行 + 决策输出”。

## 2. 输入资产
- 设备矩阵：`config/protection/test-matrix/device-matrix.csv`
- 篡改样本：`config/protection/test-matrix/tamper-samples.txt`
- 阈值配置：`config/protection/test-matrix/performance-thresholds.properties`
- 灰度策略：`config/protection/test-matrix/rollout-plan.yaml`

## 3. 执行流程
1. 运行 `:protection-runtime:test` 和 `:protection-build:test`。
2. 运行 `clean build` 并统计耗时。
3. 读取测试结果 XML 汇总失败数。
4. 将观测指标（Crash/误报/阻断）与阈值比较。
5. 输出 JSON 与 Markdown 验收报告，并生成上线建议。

## 4. 决策逻辑
- `REJECT`：
  - 任意 P0 用例失败。
- `CONDITIONAL_PASS`：
  - 性能或稳定性指标超阈值但未触发 P0 失败。
- `PASS`：
  - P0 通过且性能/稳定性均满足阈值。

## 5. 可审计性
- 报告包含：
  - 输入阈值与实测指标
  - 测试统计（数量/失败/错误）
  - 决策结果与原因
- 结果可直接作为发布评审材料与回滚依据。
