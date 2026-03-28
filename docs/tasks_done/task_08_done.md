# Task-08 完成报告

## 1. Task 编号
- Task-08

## 2. Task 名称
- 本地完整性校验

## 3. 任务目标
- 在运行时提供签名与关键资产一致性校验基线，并输出标准化评分结果供后续策略模块消费。

## 4. 实现内容
- 新增完整性模型：
  - `IntegrityCheckConfig`
  - `IntegrityCheckInput`
  - `IntegrityCheckResult`
  - `IntegrityEvent`
- 新增本地校验器：
  - `LocalIntegrityChecker`
  - 支持轻量与深度校验
- 在 `ProtectionSdk` 增加完整性校验入口：
  - `evaluateIntegrity(...)`
- 新增完整性基线配置样例：
  - `config/protection/integrity/local-baseline.properties`
- 新增单元测试覆盖：
  - 正常样本通过
  - 签名不匹配检测
  - 资产哈希篡改检测
  - 轻量模式忽略资产深检

## 5. 修改文件列表
- `protection-runtime/build.gradle`
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/ProtectionSdk.java`
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/integrity/IntegrityCheckConfig.java`
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/integrity/IntegrityCheckInput.java`
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/integrity/IntegrityCheckResult.java`
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/integrity/IntegrityEvent.java`
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/integrity/LocalIntegrityChecker.java`
- `protection-runtime/src/test/java/com/cooorgi/protection/runtime/integrity/LocalIntegrityCheckerTest.java`
- `config/protection/integrity/local-baseline.properties`
- `docs/architecture/task_08_local_integrity_design.md`
- `docs/tasks_done/task_08_done.md`
- `README.md`

## 6. 核心设计/实现说明
- 通过可配置惩罚分模型计算完整性分数，统一输出 `score/status/riskLevel/events`。
- 支持多签名指纹匹配，适配多渠道证书场景。
- 深度校验可按开关控制，满足启动轻量与关键路径深检分层策略。

## 7. 验证方法
- `.\scripts\env\setup_session_env.ps1`
- `.\gradlew.bat :protection-runtime:test`
- `.\gradlew.bat clean build`

## 8. 验证结果
- `:protection-runtime:test` 通过。
- `clean build` 通过。

## 9. 验收结论
- 通过。
- 已满足：
  - 签名/资产校验能力
  - 标准化事件与评分输出
  - 多签名与轻重校验模式

## 10. 遗留问题
- 当前哈希输入由调用方提供；后续可在 Android 环境中接入真实包签名与文件哈希采集。

## 11. 下一 Task 建议
- 执行 Task-09（Play Integrity 客户端接入）。
