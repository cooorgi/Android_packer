# T18 - AGP Variant 接入

## 1. 任务编号
T18

## 2. 任务名称
AGP Variant 接入与真实 Dex 输入绑定

## 3. 任务目标
把当前 `dexEmbedInputDir` 的静态目录输入升级为 AGP Variant 产物输入，自动接入 `classes*.dex`。

## 4. 背景说明
当前 `ExtractDexTask` 从配置目录找第一个 dex，未绑定 Android 构建变体，无法形成真实生产链。

## 5. 当前现状
- 插件模块是 `java-gradle-plugin`
- 任务输入来自 `config/protection/dex-embedding/input`

## 6. 任务范围
做什么：
- 在 `protection-build` 增加 Android Variant 适配层（可先通过反射兼容 AGP 版本）
- 将 variant dex 目录作为 `ExtractDexTask` 输入
不做什么：
- 不在本任务实现真实类剥离逻辑（留给 T19）

## 7. 依赖关系
- 前置：无
- 后置：T19/T29

## 8. 设计方案
- 新增 `AndroidVariantBridge`（或类似类）封装 AGP API 差异
- pipeline 按 variant 注册 `protection<Variant>Pipeline`
- 保留 `dexEmbedInputDir` 作为回退输入，避免破坏现有测试

## 9. 涉及模块/类/文件
- `protection-build/ProtectionBuildPlugin`
- 新增 `protection-build/.../AndroidVariantBridge`
- `protection-build` functional tests

## 10. 输入输出
- 输入：AGP variant dex 产物目录
- 输出：`ExtractDexTask` 使用的真实 dex 文件路径

## 11. 验收标准
- release/debug variant 能各自产生独立提取报告
- 不手工放 `config/protection/dex-embedding/input` 也能运行 pipeline

## 12. 测试方案
- Gradle TestKit：mock variant 输入
- Android sample 集成：`assembleRelease + protectionReleasePipeline`

## 13. 风险与注意事项
- AGP API 版本差异大，需桥接并保留回退
- 不得破坏当前非 Android 运行路径

## 14. 与“商业级壳化链路”的对应关系
是生产闭环入口任务；不完成则后续所有加固处理都停留在 PoC 输入层。

