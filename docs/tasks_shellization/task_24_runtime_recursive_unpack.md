# T24 - 运行时递归解封装联动

## 1. 任务编号
T24

## 2. 任务名称
STUB/SEG/ENC 多层递归解析与校验联动

## 3. 任务目标
打通运行时递归解封装链，保证多层 envelope 能完整解包并联动完整性校验。

## 4. 背景说明
现状存在 `PDEX-STUB-V1` 外层封装后递归链不足问题，影响多层载荷可靠性。

## 5. 当前现状
- `DefaultDexPayloadDecryptor` 支持 ENC/SEG/STUB
- `DexPayloadIntegrityVerifier` 支持基础 hash/signature 验证

## 6. 任务范围
做什么：
- 统一递归解析器，设置最大深度
- 解包与校验对齐执行顺序
不做什么：
- 不引入额外加密算法

## 7. 依赖关系
- 前置：T21/T22/T23
- 后置：T25/T26/T27

## 8. 设计方案
- 在 decryptor 增加递归解析与深度保护
- 在 verifier 中支持嵌套 envelope 递归校验
- 失败统一返回标准错误码/状态

## 9. 涉及模块/类/文件
- `protection-runtime/DefaultDexPayloadDecryptor`
- `protection-runtime/DexPayloadIntegrityVerifier`
- `protection-runtime/DexEmbedManager`

## 10. 输入输出
- 输入：多层 envelope payload
- 输出：最终明文 dex + 完整校验结果

## 11. 验收标准
- STUB->SEG、STUB->ENC、ENC->SEG 都能正确处理
- 任一层篡改都可阻断

## 12. 测试方案
- 新增递归单测
- 增加错误深度、损坏字段测试

## 13. 风险与注意事项
- 递归链需防止栈过深
- 异常信息应避免泄露敏感字段

## 14. 与“商业级壳化链路”的对应关系
是多层载体协同的运行时核心能力，没有该能力无法支撑复杂封装策略。

