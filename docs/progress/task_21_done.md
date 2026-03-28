# Task 完成报告 - T21

## 1. Task 编号
T21

## 2. Task 名称
Dex 加密与封装格式增强

## 3. 任务目标
升级加密封装协议并打通 `key_id` 治理，使构建期与运行时校验形成一致约束。

## 4. 实现内容
- `EncryptDexPayloadTask` 升级 AES-GCM 输出为 `PDEX-ENC-V2`：
  - 增加字段：`version`、`key_id`、`payload_type`
  - 保留 `PDEX-ENC-V1` 兼容读取能力
- `ProtectionBuildPlugin` 在注册加密任务时传递 `dexPayloadKeyId`。
- `DexEmbedConfig` 与 `DexEmbedConfigLoader` 增加 `expectedPayloadKeyId`（读取 `dex.payload.key.id`）。
- `DexPayloadIntegrityVerifier` 增加 ENC envelope `key_id` 校验。
- `DefaultDexPayloadDecryptor` 增加 `PDEX-ENC-V2` 识别。
- `ShellLoaderCoordinator` fail-fast 重建配置时保留 `expectedPayloadKeyId`。

## 5. 修改文件列表
- `protection-build/src/main/java/com/cooorgi/protection/build/EncryptDexPayloadTask.java`
- `protection-build/src/main/java/com/cooorgi/protection/build/ProtectionBuildPlugin.java`
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/dexembed/DexEmbedConfig.java`
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/dexembed/DexEmbedConfigLoader.java`
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/dexembed/DefaultDexPayloadDecryptor.java`
- `protection-runtime/src/main/java/com/cooorgi/protection/runtime/dexembed/DexPayloadIntegrityVerifier.java`
- `protection-loader/src/main/java/com/cooorgi/protection/loader/ShellLoaderCoordinator.java`
- `protection-runtime/src/test/java/com/cooorgi/protection/runtime/dexembed/DexEmbedConfigLoaderTest.java`
- `protection-runtime/src/test/java/com/cooorgi/protection/runtime/dexembed/DexPayloadIntegrityVerifierTest.java`

## 6. 核心设计/实现说明
- 封装协议升级采用“增强但兼容”原则：运行时同时接受 V1/V2，构建优先生成 V2。
- `key_id` 用于把 payload 与配置治理绑定，降低错 key/错环境配置导致的 silent fallback 风险。

## 7. 验证方法
- 执行：`./gradlew.bat :protection-build:test :protection-runtime:test :protection-loader:test`

## 8. 验证结果
- 通过（BUILD SUCCESSFUL）。
- 新增 key_id 校验测试通过。

## 9. 验收结论
- T21 已完成：封装协议与密钥配置治理链已打通。

## 10. 遗留问题
- 仍需在后续任务中强化密钥来源治理（例如受控密钥分发）与更细粒度策略联动。

## 11. 下一 Task 建议
- 进入 T22：`.so` 真实载体闭环。

