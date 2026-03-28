# Task 完成报告 - T18

## 1. Task 编号
T18

## 2. Task 名称
AGP Variant 接入与真实 Dex 输入绑定

## 3. 任务目标
把 Dex 提取输入从静态目录模式升级为优先使用 Android Variant 产物路径，并与 mergeDex 任务联动。

## 4. 实现内容
- 新增 `AndroidVariantBridge`，用于识别 Android-like 工程并解析 variant dex 输入目录候选。
- `ProtectionBuildPlugin.registerExtractDex(...)` 增加 variant 路径优先逻辑：
  - 识别到 mergeDex 任务时自动 `dependsOn`。
  - 自动注入 variant dex 目录到 `ExtractDexTask`。
  - 保留 `dexEmbedInputDir` 作为回退。
- 新增功能测试 `shouldUseVariantDexInputWhenMergeDexTaskAvailable`，验证无需手工 input 目录时仍可提取 dex。

## 5. 修改文件列表
- `protection-build/src/main/java/com/cooorgi/protection/build/AndroidVariantBridge.java`
- `protection-build/src/main/java/com/cooorgi/protection/build/ProtectionBuildPlugin.java`
- `protection-build/src/test/java/com/cooorgi/protection/build/ProtectionBuildPluginFunctionalTest.java`

## 6. 核心设计/实现说明
- 采用“Android 插件检测 + 扩展检测 + mergeDex 任务名检测”三层识别，兼容非 Android 测试场景。
- 采用“variant 输入优先、配置目录回退”的输入策略，确保不破坏既有流程。
- 通过任务依赖保证 `ExtractDexTask` 执行前 dex 产物已经生成。

## 7. 验证方法
- 执行：
  - `./gradlew.bat :protection-build:test`
  - `./gradlew.bat :protection-runtime:test :protection-loader:test`

## 8. 验证结果
- 全部通过（BUILD SUCCESSFUL）。
- 新增功能测试通过，验证了 variant dex 输入自动接入路径。

## 9. 验收结论
- 当前 Task 目标达成：完成“构建期 Dex 输入由静态目录向 variant 产物优先”迁移。

## 10. 遗留问题
- 仍需在后续任务进一步接入更深层 AGP Variant API（artifact provider 级）并做多 AGP 版本兼容强化。

## 11. 下一 Task 建议
- 进入 T19：核心 Dex 真实剥离与重组。

