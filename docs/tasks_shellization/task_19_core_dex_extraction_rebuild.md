# T19 - 核心 Dex 真实剥离与重组

## 1. 任务编号
T19

## 2. 任务名称
按核心类列表进行真实 Dex 剥离/重组

## 3. 任务目标
将 `ExtractDexTask` 从“复制第一个 dex”升级为“按核心类列表提取核心 dex + 生成壳侧替身/桥接信息”。

## 4. 背景说明
当前仅记录 class list 数量，不真正改变 dex 内容，保护价值有限。

## 5. 当前现状
- `ExtractDexTask` 直接 `Files.copy(...)`
- `core-class-list.txt` 仅用于报告

## 6. 任务范围
做什么：
- 实现类级别提取器（建议引入 dex 处理库）
- 生成 `core.dex` 与剩余主 dex 映射元数据
不做什么：
- 不做复杂控制流扰动与 native 化

## 7. 依赖关系
- 前置：T18
- 后置：T20/T21

## 8. 设计方案
- 新增 `DexExtractionEngine`
- 输入 class list，输出：
  - `core-extracted.dex`
  - `residual-mapping.json`
  - `class-relocation-report.txt`

## 9. 涉及模块/类/文件
- `protection-build/ExtractDexTask`
- 新增 `protection-build/.../DexExtractionEngine`
- `config/protection/dex-embedding/core-class-list.txt`

## 10. 输入输出
- 输入：variant dex + core class list
- 输出：核心 dex + 映射 + 报告

## 11. 验收标准
- class list 中类真实从核心 dex 可见
- 主 dex 中对应类不再保留原实现（或替身化）
- sample app 启动可运行

## 12. 测试方案
- 单测：类存在性检查
- 集成：构建后反编译/索引校验

## 13. 风险与注意事项
- 多 dex / multidex 边界处理复杂
- 反射类与序列化类需白名单保护

## 14. 与“商业级壳化链路”的对应关系
这是从 PoC 到真实壳化的第一道硬门槛，直接决定核心代码是否真正脱离默认 dex 暴露面。

