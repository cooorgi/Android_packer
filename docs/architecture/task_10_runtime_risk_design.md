# Task-10 运行时风险检测设计

## 1. 目标
- 对 Root/调试/Hook/模拟器多信号进行统一评分，输出稳定风险结构给策略引擎。

## 2. 核心模型
- `RuntimeRiskConfig`
  - 检测开关
  - 各信号权重
  - ROM 白名单标签
- `RuntimeRiskInput`
  - rooted/debuggerAttached/hookFrameworkDetected/emulatorDetected
  - romTags
- `RuntimeRiskResult`
  - score / riskLevel / signals

## 3. 信号分类
- 高置信：`ROOT`、`HOOK_FRAMEWORK`
- 中/低置信：`DEBUGGER`、`EMULATOR`

## 4. 评分策略
- 累加信号权重并限制上限 100
- 白名单 ROM 命中时降低惩罚（权重折半）
- 风险等级：
  - `score >= 70` -> `HIGH`
  - `30 <= score < 70` -> `MEDIUM`
  - `< 30` -> `LOW`

## 5. 配置样例
- `config/protection/risk-detection/baseline.properties`
