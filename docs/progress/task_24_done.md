# Task 完成报告 - T24

## 1. Task 编号
T24

## 2. Task 名称
运行时递归解封装联动

## 3. 任务目标
打通 STUB/SEG/ENC 递归解封装与完整性校验联动，并补齐资源分片重组读取能力。

## 4. 实现内容
- `DefaultDexPayloadDecryptor`：
  - 增加递归解析 `decryptInternal(...)`
  - 支持 `PDEX-STUB-V1 -> (STUB/SEG/ENC)` 递归展开
  - 增加递归深度上限保护
- `DexPayloadIntegrityVerifier`：
  - 增加递归校验流程
  - 支持嵌套 envelope 递归校验
  - 支持 `PDEX-ENC-V2` 识别
- 新增 `ResourceChunkDexProvider`：
  - 支持按 manifest + chunk 输入重组 envelope
  - 对 chunk size/sha256 做校验
- 测试补齐：
  - `DefaultDexPayloadDecryptorTest`：新增 STUB 包裹 SEG 递归解包用例
  - `DexPayloadIntegrityVerifierTest`：新增嵌套场景与 key_id 场景
  - `ResourceChunkDexProviderTest`：新增 chunk 重组成功/失败用例

## 5. 修改文件列表
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/dexembed/DefaultDexPayloadDecryptor.java`
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/dexembed/DexPayloadIntegrityVerifier.java`
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/dexembed/ResourceChunkDexProvider.java`
- `protection-runtime/src/test/java/com/cooorgi/protection/runtime/dexembed/DefaultDexPayloadDecryptorTest.java`
- `protection-runtime/src/test/java/com/cooorgi/protection/runtime/dexembed/DexPayloadIntegrityVerifierTest.java`
- `protection-runtime/src/test/java/com/cooorgi/protection/runtime/dexembed/ResourceChunkDexProviderTest.java`

## 6. 核心设计/实现说明
- 递归解封装与递归校验必须同构，避免出现“能解包但未校验到内层”的漏洞窗口。
- 增加分片资源重组 provider，为 T23 资源载体增强后的运行时消费提供基础能力。

## 7. 验证方法
- 执行：`./gradlew.bat :protection-runtime:test :protection-build:test :protection-loader:test`

## 8. 验证结果
- 通过（BUILD SUCCESSFUL）。
- 新增递归与分片重组测试均通过。

## 9. 验收结论
- T24 已完成：递归解封装与校验链已打通，分片资源具备可重组读取能力。

## 10. 遗留问题
- 需在后续任务把 chunk provider 接入默认 loader source 选择策略（策略化启用）。

## 11. 下一 Task 建议
- 进入 T25：内存加载与明文落盘窗口收敛。

