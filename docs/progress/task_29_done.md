# Task 完成报告 - T29

## 1. Task 编号
T29

## 2. Task 名称
APK/AAB 回注与签名闭环

## 3. 任务目标
将 Dex 载体产物回注到最终包（zip 容器）并保持签名流程闭环。

## 4. 实现内容
- `HardenAndSignPackageTask` 增加载体回注逻辑：
  - 从 `build/intermediates/protection/<profile>/dex-embedding` 收集载体
  - 注入 `lib/arm64-v8a/libcore_payload.so`
  - 注入 `assets/protection/**`
  - 保留 `META-INF/protection-hardened.txt` 标记
- 新增回注测试 `shouldInjectDexCarriersIntoHardenedApk`：
  - 构造 zip 格式 APK 输入
  - 预置 native/asset/chunk 载体文件
  - 验证回注后的输出包包含目标条目

## 5. 修改文件列表
- `protection-build/src/main/java/com/cooorgi/protection/build/HardenAndSignPackageTask.java`
- `protection-build/src/test/java/com/cooorgi/protection/build/ProtectionBuildPluginFunctionalTest.java`

## 6. 核心设计/实现说明
- 回注逻辑与现有 hardening/signing 同步执行，避免独立工具链分叉。
- 注入策略采用“存在即注入”，不破坏原有产物条目。

## 7. 验证方法
- 执行：`./gradlew.bat :protection-build:test`

## 8. 验证结果
- 通过（BUILD SUCCESSFUL）。
- 新增回注条目验证测试通过。

## 9. 验收结论
- T29 已完成：包处理链已具备载体回注与签名流程闭环能力。

## 10. 遗留问题
- 后续需补充多 ABI 与 AAB 细粒度回注策略（按模块/ABI）。

## 11. 下一 Task 建议
- 进入 T30：测试与验证矩阵完善。

