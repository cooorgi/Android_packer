# Task-16 完成报告

## 1. Task 编号
- Task-16

## 2. Task 名称
- 后端策略与校验服务（可选）

## 3. 任务目标
- 提供可联调后端能力，支撑策略中心、完整性校验与风险聚合。

## 4. 本次完成内容
- 新增后端模块 `protection-backend`（Java 17 + application）。
- 实现策略能力：
  - `PolicyService`（发布、拉取、回滚、签名验签）
- 实现完整性校验能力：
  - `IntegrityVerificationService`（token 校验）
  - `ReplayGuard`（requestId 防重放）
- 实现风险聚合能力：
  - `RiskStatsService`（误报率、阻断率、命中率）
- 实现 HTTP 接口：
  - `BackendHttpServer` + `BackendMain`
- 新增后端基线配置、设计文档与单元测试。

## 5. 新增/修改的文件列表
- `settings.gradle`
- `protection-backend/build.gradle`
- `protection-backend/src/main/java/com/cooorgi/protection/backend/BackendMain.java`
- `protection-backend/src/main/java/com/cooorgi/protection/backend/BackendHttpServer.java`
- `protection-backend/src/main/java/com/cooorgi/protection/backend/PolicyBundle.java`
- `protection-backend/src/main/java/com/cooorgi/protection/backend/PolicyService.java`
- `protection-backend/src/main/java/com/cooorgi/protection/backend/ReplayGuard.java`
- `protection-backend/src/main/java/com/cooorgi/protection/backend/IntegrityVerificationService.java`
- `protection-backend/src/main/java/com/cooorgi/protection/backend/IntegrityVerificationResult.java`
- `protection-backend/src/main/java/com/cooorgi/protection/backend/RiskEvent.java`
- `protection-backend/src/main/java/com/cooorgi/protection/backend/RiskStats.java`
- `protection-backend/src/main/java/com/cooorgi/protection/backend/RiskStatsService.java`
- `protection-backend/src/test/java/com/cooorgi/protection/backend/PolicyServiceTest.java`
- `protection-backend/src/test/java/com/cooorgi/protection/backend/IntegrityVerificationServiceTest.java`
- `protection-backend/src/test/java/com/cooorgi/protection/backend/RiskStatsServiceTest.java`
- `config/protection/backend/baseline.properties`
- `docs/architecture/task_16_backend_service_design.md`
- `docs/tasks_done/task_16_done.md`
- `README.md`

## 6. 核心设计/实现说明
- 策略服务按渠道维护历史版本，发布即签名，回滚可恢复上一个版本。
- 完整性校验将 requestId 作为幂等键，TTL 窗口内重复请求直接判定重放。
- 风险统计服务提供累计和比率指标，便于与 Task-15 的灰度门禁联动。
- HTTP 接口采用轻量内置服务器，便于本地联调与 PoC 验证。

## 7. 验证方式
- `.\scripts\env\setup_session_env.ps1`
- `.\gradlew.bat :protection-backend:test`
- `.\gradlew.bat clean build`

## 8. 验证结果
- `:protection-backend:test` 通过。
- `clean build` 通过。

## 9. 遇到的问题与处理方式
- 问题：部分目录编辑存在工具写入限制。
- 处理：采用临时文件覆盖策略，并以模块测试与全量构建作为最终校验。

## 10. 当前是否满足验收标准
- 通过（作为可选能力已落地）。
- 对应验收项：
  - 客户端可拉取并验签策略：已满足。
  - token 校验字段与客户端决策可对齐：已满足。
  - 回滚能力可演练：已满足。
  - 数据留痕可审计：已满足。

## 11. 下一任务建议
- 全部任务已完成，进入联调与上线演练阶段。
