# T28 - 风险/策略联动深化

## 1. 任务编号
T28

## 2. 任务名称
风险评分与策略动作驱动加载控制

## 3. 任务目标
将“允许/降级/阻断”策略深入到加载阶段、载体选择、功能开关。

## 4. 背景说明
当前 `DexLoadOrchestrator` 已有 BLOCK/DEGRADE 与 native 优选，仍偏粗粒度。

## 5. 当前现状
- 高风险 + strict 可失败
- DEGRADE 时偏向 native source

## 6. 任务范围
做什么：
- 细化策略动作矩阵（stage、carrier、feature）
- 支持策略版本回滚与灰度
不做什么：
- 不引入在线强依赖导致离线不可用

## 7. 依赖关系
- 前置：T26/T27
- 后置：T30/T31

## 8. 设计方案
- 扩展 `PolicyDecision` 的加载控制字段
- `DexLoadOrchestrator` 引入阶段上下文参数
- 与 `PolicyDistributionManager` 联动

## 9. 涉及模块/类/文件
- `protection-runtime/DexLoadOrchestrator`
- `protection-runtime/policy/*`
- `protection-runtime/policydist/*`

## 10. 输入输出
- 输入：risk result + policy decision + stage context
- 输出：阶段加载动作（ALLOW/DEGRADE/BLOCK + carrier policy）

## 11. 验收标准
- 风险升级时动作可动态收紧
- 策略回滚后行为可恢复

## 12. 测试方案
- 单测：策略矩阵覆盖
- 集成：模拟策略变更与加载结果验证

## 13. 风险与注意事项
- 规则复杂度上升，需避免策略漂移
- 必须保留安全默认值

## 14. 与“商业级壳化链路”的对应关系
使系统从“静态壳”升级为“策略驱动壳”，是商用方案差异化能力。

