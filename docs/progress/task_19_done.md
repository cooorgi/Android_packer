# Task 完成报告 - T19

## 1. Task 编号
T19

## 2. Task 名称
核心 Dex 真实剥离与重组（Phase-1）

## 3. 任务目标
将 `ExtractDexTask` 从“固定复制第一个 dex”升级为“按核心类列表进行 class-aware 提取选择”，为后续真实类迁移/重组铺路。

## 4. 实现内容
- 新增 `DexExtractionEngine`：
  - 遍历输入目录全部 dex 文件。
  - 在 `CLASS_LIST` 模式下按类描述符匹配（`Lpkg/Class;`）统计命中。
  - 选择命中最多的 dex 作为提取源（平票按路径稳定排序）。
- `ExtractDexTask` 改造为调用 `DexExtractionEngine`，输出增强元数据：
  - `matched_class_count`
  - `matched_dex_summary`
  - `payload_size`
- 新增功能测试：
  - `shouldSelectDexContainingCoreClassDescriptor`
  - 验证在多个 dex 输入场景下可按核心类匹配选择正确源 dex。

## 5. 修改文件列表
- `protection-build/src/main/java/com/cooorgi/protection/build/DexExtractionEngine.java`
- `protection-build/src/main/java/com/cooorgi/protection/build/ExtractDexTask.java`
- `protection-build/src/test/java/com/cooorgi/protection/build/ProtectionBuildPluginFunctionalTest.java`

## 6. 核心设计/实现说明
- 本阶段是“真实剥离”的前置阶段，先解决“按核心类识别 dex 来源”的确定性问题。
- 与直接复制第一个 dex 相比，提取逻辑已与核心类配置产生真实耦合。

## 7. 验证方法
- 执行：`./gradlew.bat :protection-build:test`

## 8. 验证结果
- 通过（BUILD SUCCESSFUL）。
- 新增核心类匹配选择测试通过。

## 9. 验收结论
- 已达成本阶段目标：`ExtractDexTask` 具备 class-aware 提取能力。

## 10. 遗留问题
- 仍未完成“类级真实迁移/剥离后的 dex 重建”；这是 T19 下一子阶段（Phase-2）的核心工作。

## 11. 下一 Task 建议
- 进入 T20：Dex 分段与索引治理增强。

