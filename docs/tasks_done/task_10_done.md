# Task-10 完成报告

## 1. Task 编号
- Task-10

## 2. Task 名称
- 运行时风险检测

## 3. 任务目标
- 建立 Root/调试/Hook/模拟器多信号检测与评分输出能力，支持策略引擎直接消费。

## 4. 实现内容
- 新增风险检测模型：
  - `RuntimeRiskConfig`
  - `RuntimeRiskInput`
  - `RuntimeRiskResult`
  - `RiskSignal` / `RiskSignalType`
- 新增检测器：
  - `RuntimeRiskDetector`
- 在 `ProtectionSdk` 增加入口：
  - `evaluateRuntimeRisk(config, input)`
- 新增基线配置样例：
  - `config/protection/risk-detection/baseline.properties`
- 新增单元测试覆盖：
  - 高风险样本识别
  - 正常样本低风险
  - 单类检测开关控制
  - 白名单 ROM 降低误报惩罚

## 5. 修改文件列表
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/ProtectionSdk.java`
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/risk/RuntimeRiskConfig.java`
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/risk/RuntimeRiskInput.java`
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/risk/RuntimeRiskResult.java`
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/risk/RiskSignal.java`
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/risk/RiskSignalType.java`
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/risk/RuntimeRiskDetector.java`
- `protection-runtime/src/test/java/com/cooorgi/protection/runtime/risk/RuntimeRiskDetectorTest.java`
- `config/protection/risk-detection/baseline.properties`
- `docs/architecture/task_10_runtime_risk_design.md`
- `docs/tasks_done/task_10_done.md`
- `README.md`

## 6. 核心设计/实现说明
- 以多信号累加评分替代单信号硬阻断，降低误报影响。
- 通过配置开关可单独关闭某类检测，支持灰度与逐步放量。
- 引入 ROM 白名单折扣机制，减少定制系统下的过度惩罚。

## 7. 验证方法
- `.\scripts\env\setup_session_env.ps1`
- `.\gradlew.bat :protection-runtime:test`
- `.\gradlew.bat clean build`

## 8. 验证结果
- `:protection-runtime:test` 通过（含新增风险检测测试）。
- `clean build` 通过。

## 9. 验收结论
- 通过。
- 已满足：
  - 信号采集模型与评分输出
  - 开关控制与白名单治理
  - 结果结构稳定可用于后续策略模块

## 10. 遗留问题
- 当前输入信号由调用方注入；后续可补充 Android 侧采集器与设备特征适配。

## 11. 下一 Task 建议
- 执行 Task-11（策略引擎与分级处置）。
