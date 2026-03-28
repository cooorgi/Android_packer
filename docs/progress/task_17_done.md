# Task-17 完成记录：Dex 嵌入 .so / 资源保护链路

## 任务编号
Task-17

## 任务名称
Dex 核心代码嵌入保护（.so / 资源）

## 任务目标
引入“构建期提取 + 双载体嵌入 + 运行时动态加载”的工程骨架，增强合法应用保护能力并保持可维护性。

## 本次完成内容
1. 构建期新增 `ExtractDexTask / EmbedDexToSoTask / EmbedDexToResTask`。
2. 插件编排接入 Dex 任务链与 CI gate 报告收集。
3. runtime 新增 `dexembed` 包与 `DexEmbedManager` 等核心类。
4. 新增 native 载体骨架目录 `native/protection-dex-loader`。
5. 补充配置基线、任务文档、架构文档、功能测试与单元测试。

## 关键说明
当前实现是工程骨架，不包含敏感对抗细节，不用于绕过平台审核。
