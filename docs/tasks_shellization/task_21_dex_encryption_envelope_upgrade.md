# T21 - Dex 加密与封装格式增强

## 1. 任务编号
T21

## 2. 任务名称
加密封装格式升级与密钥治理

## 3. 任务目标
在保留 AES-GCM 基线下，升级 envelope 格式并完善密钥治理、版本兼容与递归可解析性。

## 4. 背景说明
当前 `PDEX-ENC-V1` + `PDEX-STUB-V1` 可用，但多层封装一致性和版本治理不足。

## 5. 当前现状
- `EncryptDexPayloadTask` 支持 `AES/GCM/NoPadding`
- key 来自环境变量（base64）

## 6. 任务范围
做什么：
- 定义统一 envelope header（version, alg, keyId, iv, payloadType, nextLayer）
- 引入 keyId 与 profile/channel 绑定校验
不做什么：
- 不引入远程 KMS 强依赖（先本地环境变量治理）

## 7. 依赖关系
- 前置：T20
- 后置：T22/T23/T24/T27

## 8. 设计方案
- 扩展 `EncryptDexPayloadTask` 输出 `PDEX-ENC-V2`
- `DexEmbedConfig` 新增 key governance 字段
- runtime decryptor 支持 V1/V2 双栈解析

## 9. 涉及模块/类/文件
- `protection-build/EncryptDexPayloadTask`
- `protection-runtime/DefaultDexPayloadDecryptor`
- `protection-runtime/DexEmbedConfig(Loader)`

## 10. 输入输出
- 输入：分段 payload + key env
- 输出：增强加密 envelope + metadata

## 11. 验收标准
- V1 兼容通过
- V2 加密与解密链通过
- keyId 不匹配可阻断

## 12. 测试方案
- 单测：V1/V2 解密一致性
- 异常测试：错误 key、错误 iv、错误 tag

## 13. 风险与注意事项
- 版本升级时必须保持兼容路径
- 日志不可输出密钥明文

## 14. 与“商业级壳化链路”的对应关系
形成“可迭代封装协议”，使构建与运行时能长期演进而不频繁破坏生产兼容。

