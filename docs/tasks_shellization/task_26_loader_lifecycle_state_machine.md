# T26 - 壳层生命周期状态机

## 1. 任务编号
T26

## 2. 任务名称
attach/onCreate/业务触发阶段化状态机

## 3. 任务目标
将当前 `ShellLoaderCoordinator` 的双阶段调用升级为可观测状态机，支持阶段化加载策略。

## 4. 背景说明
当前阶段入口已存在，但未形成状态流转、事件上报、失败回退矩阵。

## 5. 当前现状
- `onAttachBaseContext` / `onCreate` 已有
- `failFast` 可配置，但无统一状态机模型

## 6. 任务范围
做什么：
- 定义状态：INIT/ATTACH_PRELOAD/CREATE_CORE/LAZY_FEATURE/FAILED/DEGRADED
- 定义事件与转移规则
不做什么：
- 不改业务功能流程

## 7. 依赖关系
- 前置：T24/T25
- 后置：T28/T30

## 8. 设计方案
- 新增 `LoaderStateMachine`、`LoaderEvent`
- `ShellLoaderCoordinator` 改为驱动状态机执行
- 与日志/策略模块联动记录阶段结果

## 9. 涉及模块/类/文件
- `protection-loader/ShellLoaderCoordinator`
- 新增 `protection-loader/LoaderStateMachine*`
- `protection-runtime/logging` 对接

## 10. 输入输出
- 输入：生命周期事件 + 风险策略 + payload source
- 输出：阶段执行结果 + 状态快照

## 11. 验收标准
- 阶段失败可明确进入 DEGRADED 或 FAILED
- 状态迁移可回放并用于排障

## 12. 测试方案
- 状态机单测（覆盖所有转移）
- 集成测试（attach 失败后 onCreate 行为）

## 13. 风险与注意事项
- 状态机过复杂会影响维护成本
- 需要严格定义幂等行为

## 14. 与“商业级壳化链路”的对应关系
状态机是生产壳层可运维、可观测、可回归的核心工程能力。

