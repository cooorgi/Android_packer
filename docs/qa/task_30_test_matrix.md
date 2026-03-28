# Task-30 测试矩阵执行说明

## 1. 目标
- 为 Dex 壳化链路提供可重复执行的回归矩阵，覆盖构建、运行时与回注链。

## 2. 执行脚本
- `scripts/qa/run_task30_matrix.ps1`

## 3. 执行内容
- build-tests：`:protection-build:test`
- runtime-tests：`:protection-runtime:test :protection-loader:test`
- packaging-flow：关键包回注测试用例（`shouldInjectDexCarriersIntoHardenedApk`）

## 4. 报告输出
- `build/reports/protection/task30/task_30_matrix_report.json`
- `build/reports/protection/task30/task_30_matrix_report.md`

## 5. 通过标准
- 三个步骤全部 exitCode=0
- `allPassed=true`

