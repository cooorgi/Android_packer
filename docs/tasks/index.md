# Android 应用保护任务总览（重拆分版）

## 0. 生产级壳化扩展任务集
- Dex 嵌入与加载生产化任务总览：`docs/tasks_shellization/index.md`
- 生产级壳化链路蓝图：`docs/architecture/production_shellization_blueprint.md`

## 1. 文档对齐结论
- 目标统一为：**合规、可发布、可灰度回滚、可持续运维**。
- 技术路线统一为：**构建期保护 + 运行时检测 + 策略控制 + 日志闭环**。
- 对齐差异与判断依据见：`docs/alignment_summary.md`。
- 环境检查与配置结果见：`docs/environment_check_result.md`。

## 2. 任务清单（独立文件）

| 编号 | 任务名称 | 简述 | 依赖 | 文件 |
|---|---|---|---|---|
| Task-01 | 工程骨架与模块边界 | 建立多模块结构与统一初始化入口 | 无 | `docs/tasks/task_01_project_scaffold.md` |
| Task-02 | 开发环境与构建基线 | 固化 JDK/Gradle/SDK 与版本约束 | Task-01 | `docs/tasks/task_02_environment_baseline.md` |
| Task-03 | Gradle 插件框架与编排 | 构建期插件扩展、任务注册与顺序控制 | Task-01, Task-02 | `docs/tasks/task_03_gradle_plugin_framework.md` |
| Task-04 | 混淆规则与白名单治理 | R8 规则模板、冲突检测与回退策略 | Task-03 | `docs/tasks/task_04_obfuscation_rules.md` |
| Task-05 | 字符串/常量保护 | 编译期替换、运行时解密与性能控制 | Task-03 | `docs/tasks/task_05_string_constant_protection.md` |
| Task-06 | 资源保护与映射稳定 | 资源重排、映射追踪、兼容验证 | Task-03 | `docs/tasks/task_06_resource_protection.md` |
| Task-07 | 包加固与再签名 | AAB/APK 加固、签名链校验、产物输出 | Task-04, Task-05, Task-06 | `docs/tasks/task_07_package_hardening_resign.md` |
| Task-08 | 本地完整性校验 | 签名/哈希/关键类校验与评分 | Task-01 | `docs/tasks/task_08_runtime_integrity_local.md` |
| Task-09 | Play Integrity 客户端接入 | Token 获取、重放防护、结果归一化 | Task-08 | `docs/tasks/task_09_play_integrity_integration.md` |
| Task-10 | 运行时风险检测 | Root/Hook/调试/模拟器多信号检测 | Task-01 | `docs/tasks/task_10_runtime_risk_detection.md` |
| Task-11 | 策略引擎与分级处置 | 多源评分、放行/降级/阻断决策 | Task-08, Task-09, Task-10 | `docs/tasks/task_11_policy_engine.md` |
| Task-12 | 策略下发与本地回退 | 远程策略拉取、签名校验、缓存回滚 | Task-11 | `docs/tasks/task_12_policy_distribution.md` |
| Task-13 | 日志、告警与合规脱敏 | 采样、脱敏、离线缓存与告警通道 | Task-11 | `docs/tasks/task_13_logging_alerting_compliance.md` |
| Task-14 | CI/CD 与多变体发布 | 流水线编排、渠道构建、发布门禁 | Task-03, Task-07 | `docs/tasks/task_14_cicd_multi_variant.md` |
| Task-15 | 测试矩阵与灰度验收 | 功能、篡改、兼容、性能与回归验收 | Task-07, Task-11, Task-12, Task-13, Task-14 | `docs/tasks/task_15_test_matrix_and_rollout.md` |
| Task-16 | 后端策略与校验服务（可选） | 策略中心、完整性校验与风险关联 | Task-11, Task-12 | `docs/tasks/task_16_backend_service_optional.md` |
| Task-17 | Dex 嵌入 .so/资源保护链路 | 构建期提取 + 双载体嵌入 + 运行时动态加载骨架 | Task-03, Task-07, Task-08 | `docs/tasks/task_17_dex_embedding_so_res.md` |

## 3. 任务依赖关系（Mermaid）
```mermaid
flowchart LR
  T01[Task-01] --> T02[Task-02]
  T01 --> T03[Task-03]
  T02 --> T03

  T03 --> T04[Task-04]
  T03 --> T05[Task-05]
  T03 --> T06[Task-06]
  T04 --> T07[Task-07]
  T05 --> T07
  T06 --> T07

  T01 --> T08[Task-08]
  T08 --> T09[Task-09]
  T01 --> T10[Task-10]
  T08 --> T11[Task-11]
  T09 --> T11
  T10 --> T11

  T11 --> T12[Task-12]
  T11 --> T13[Task-13]
  T03 --> T14[Task-14]
  T07 --> T14

  T07 --> T15[Task-15]
  T11 --> T15
  T12 --> T15
  T13 --> T15
  T14 --> T15

  T11 --> T16[Task-16 可选]
  T12 --> T16

  T03 --> T17[Task-17]
  T07 --> T17
  T08 --> T17
``` 

## 4. 推荐执行顺序
1. **阶段 A（基线）**：Task-01 → Task-02 → Task-03
2. **阶段 B（构建期）**：Task-04/05/06 并行 → Task-07
3. **阶段 C（运行时）**：Task-08/10 并行 → Task-09 → Task-11
4. **阶段 D（Dex 保护增强）**：Task-17（依赖 Task-03/07/08，建议在进入全面发布前完成）
5. **阶段 E（策略与观测）**：Task-12 与 Task-13 并行
6. **阶段 F（交付）**：Task-14 → Task-15
7. **阶段 G（可选增强）**：Task-16（根据团队资源与上线节奏决定）

## 5. 提交节奏建议
- 每个任务单独分支/提交，避免跨模块大改。
- 每个任务提交必须附带：输入输出、关键实现点、验收证据。
- P0 任务（Task-01~Task-03、Task-04、Task-07、Task-08、Task-09、Task-11、Task-14、Task-15）优先合并。
