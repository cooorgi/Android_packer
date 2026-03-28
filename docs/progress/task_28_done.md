# Task 完成报告 - T28

## 1. Task 编号
T28

## 2. Task 名称
策略联动深化（阶段化加载控制）

## 3. 任务目标
将策略联动从“单一加载动作”升级为“按加载阶段（attach/onCreate/business）控制”。

## 4. 实现内容
- 新增 `DexLoadStage` 枚举：
  - `ATTACH_BASE_CONTEXT` / `ON_CREATE` / `BUSINESS_TRIGGER`
- `DexLoadOrchestrator` 新增带 `stage` 的重载 `load(...)`：
  - 高风险 + DEGRADE + 业务触发阶段可直接阻断
  - attach 阶段默认强化 native 优选策略
- `ProtectionSdk` 新增带 `stage` 的 `loadEmbeddedDexWithPolicy(...)` 重载。
- `ShellLoaderCoordinator` 调用时显式传入阶段上下文。
- 新增测试 `shouldBlockBusinessStageWhenHighRiskAndDegrade`。

## 5. 修改文件列表
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/dexembed/DexLoadStage.java`
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/dexembed/DexLoadOrchestrator.java`
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/ProtectionSdk.java`
- `protection-loader/src/main/java/com/cooorgi/protection/loader/ShellLoaderCoordinator.java`
- `protection-runtime/src/test/java/com/cooorgi/protection/runtime/dexembed/DexLoadOrchestratorTest.java`

## 6. 核心设计/实现说明
- 增加 stage 上下文后，策略可按生命周期细化，不再是全局统一动作。
- 重点落地“业务触发阶段更严格”的防护收敛策略。

## 7. 验证方法
- 执行：`./gradlew.bat :protection-runtime:test :protection-loader:test`

## 8. 验证结果
- 通过（BUILD SUCCESSFUL）。
- 新增阶段化策略测试通过。

## 9. 验收结论
- T28 已完成：策略/风险联动具备阶段化控制能力。

## 10. 遗留问题
- 后续可继续引入按 feature 维度的策略细化（非本任务范围）。

## 11. 下一 Task 建议
- 进入 T29：APK/AAB 回注与签名闭环。

