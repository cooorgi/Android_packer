# Task 完成报告 - T20

## 1. Task 编号
T20

## 2. Task 名称
Dex 分段与索引治理增强

## 3. 任务目标
增强分段策略能力，并将索引升级为可治理的版本化结构。

## 4. 实现内容
- `SplitDexSegmentsTask` 新增分段策略分发：
  - `FIXED`（原平均分段）
  - `CORE_HEAVY`（首段偏大，后续均分）
- 分段 envelope 增加治理字段：
  - `index_version=2`
  - `segmentation_mode`
  - 每段 `offset/size/sha256/base64`
- 索引 JSON 升级为 v2 字段：
  - `indexVersion`
  - `segmentationMode`
- 新增功能测试 `shouldApplyCoreHeavySegmentationAndEmitIndexV2`，验证策略生效与索引字段正确。

## 5. 修改文件列表
- `protection-build/src/main/java/com/cooorgi/protection/build/SplitDexSegmentsTask.java`
- `protection-build/src/test/java/com/cooorgi/protection/build/ProtectionBuildPluginFunctionalTest.java`

## 6. 核心设计/实现说明
- 在不破坏现有 `PDEX-SEG-V1` 可读性的前提下，增加索引治理语义和分段策略扩展点。
- `CORE_HEAVY` 用于支持“核心段优先保护”的后续策略演进。

## 7. 验证方法
- 执行：`./gradlew.bat :protection-build:test`

## 8. 验证结果
- 通过（BUILD SUCCESSFUL）。
- 新增分段策略测试通过。

## 9. 验收结论
- T20 已完成：分段策略和索引治理能力已增强并可测试。

## 10. 遗留问题
- 后续需进一步引入“按功能模块/类群”的分段规划器（非纯字节策略）。

## 11. 下一 Task 建议
- 进入 T21：Dex 加密与封装增强（协议与密钥治理）。

