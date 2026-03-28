# Task 完成报告 - T22

## 1. Task 编号
T22

## 2. Task 名称
`.so` 真实载体闭环（Phase-1）

## 3. 任务目标
把 `.so` 载体从“仅容器文件”推进到“可对接 NDK 编译链”的工程闭环第一阶段。

## 4. 实现内容
- `EmbedDexToSoTask` 增加 native 源生成输出：
  - 新增输出文件 `core_payload_provider.c`
  - 将 envelope 以字节数组形式写入 C 源
  - 生成 `protection_get_embedded_dex` 导出函数实现
- `ProtectionBuildPlugin` 注册 `generatedNativeSourceFile` 输出路径。
- 功能测试增强：
  - 校验 native 源文件存在
  - 校验 `protection_get_embedded_dex` 符号文本存在
  - 校验 so 报告 `container_kind=SO_WITH_NATIVE_SOURCE`

## 5. 修改文件列表
- `protection-build/src/main/java/com/cooorgi/protection/build/EmbedDexToSoTask.java`
- `protection-build/src/main/java/com/cooorgi/protection/build/ProtectionBuildPlugin.java`
- `protection-build/src/test/java/com/cooorgi/protection/build/ProtectionBuildPluginFunctionalTest.java`

## 6. 核心设计/实现说明
- 当前阶段重点是“生成可编译的 native payload 源”，为后续 NDK 真正打包 `.so` 奠定输入接口。
- 仍保留现有 `.so` 容器输出路径，确保与现有运行链兼容。

## 7. 验证方法
- 执行：`./gradlew.bat :protection-build:test`

## 8. 验证结果
- 通过（BUILD SUCCESSFUL）。
- 新增 native 源输出断言测试通过。

## 9. 验收结论
- T22 Phase-1 已完成：构建侧已经产出 native 可编译载体源码，形成 `.so` 真实闭环的关键前置能力。

## 10. 遗留问题
- 仍需在后续阶段完成 NDK 编译产物回注 APK 与运行时 JNI 直接读取链路（T22 Phase-2）。

## 11. 下一 Task 建议
- 进入 T23：资源载体增强。

