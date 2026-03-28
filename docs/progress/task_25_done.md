# Task 完成报告 - T25

## 1. Task 编号
T25

## 2. Task 名称
内存加载与明文落盘窗口收敛

## 3. 任务目标
实现“内存优先加载 + 可控落盘回退”，降低运行时明文 dex 落盘暴露窗口。

## 4. 实现内容
- `SecureClassLoader` 新增内存优先接口：
  - `loadPayload(byte[] payloadBytes, ..., boolean allowDiskFallback)`
  - 优先 `InMemoryDexClassLoader`
  - 仅在允许回退时落盘并走 `DexClassLoader/URLClassLoader`
- `DexEmbedManager` 改为传入 payload bytes，按配置控制落盘回退。
- `DexEmbedConfig` 新增 `allowDiskFallback` 字段与 getter。
- `DexEmbedConfigLoader` 新增配置项读取：
  - `dex.runtime.allow.disk.fallback`（默认 true）
- `ShellLoaderCoordinator` fail-fast 复制配置时保留该字段。
- 新增测试 `shouldFallbackWhenDiskFallbackDisabledAndInMemoryUnavailable` 验证禁用落盘回退行为。
- `baseline.properties` 补充 `dex.runtime.allow.disk.fallback=true`。

## 5. 修改文件列表
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/dexembed/SecureClassLoader.java`
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/dexembed/DexEmbedManager.java`
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/dexembed/DexEmbedConfig.java`
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/dexembed/DexEmbedConfigLoader.java`
- `protection-loader/src/main/java/com/cooorgi/protection/loader/ShellLoaderCoordinator.java`
- `protection-runtime/src/test/java/com/cooorgi/protection/runtime/dexembed/DexEmbedConfigLoaderTest.java`
- `protection-runtime/src/test/java/com/cooorgi/protection/runtime/dexembed/DexEmbedManagerTest.java`
- `config/protection/dex-embedding/baseline.properties`

## 6. 核心设计/实现说明
- 把“是否允许落盘”从实现细节提升为显式配置，便于按渠道/场景做策略控制。
- 在可用环境优先内存加载，磁盘仅作为兼容回退。

## 7. 验证方法
- 执行：`./gradlew.bat :protection-runtime:test :protection-loader:test :protection-build:test`

## 8. 验证结果
- 通过（BUILD SUCCESSFUL）。
- 新增禁用落盘回退测试通过。

## 9. 验收结论
- T25 已完成：内存优先加载路径已落地，明文落盘窗口得到可配置收敛。

## 10. 遗留问题
- 部分运行环境可能仍需落盘回退，后续需补充设备矩阵验证其行为差异。

## 11. 下一 Task 建议
- 进入 T26：壳层生命周期状态机。

