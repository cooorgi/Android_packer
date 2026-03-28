# T25 - 内存加载与明文落盘窗口收敛

## 1. 任务编号
T25

## 2. 任务名称
最小化明文落盘窗口与生命周期擦除

## 3. 任务目标
将默认加载路径调整为内存优先，并缩短/规避明文文件落盘窗口。

## 4. 背景说明
当前 `DexEmbedManager` 先落盘再加载，存在可观测窗口。

## 5. 当前现状
- `SecureClassLoader` 已优先 `InMemoryDexClassLoader`
- 但 `DexEmbedManager` 固定写文件后加载

## 6. 任务范围
做什么：
- 优先直接内存加载（避免写临时 dex）
- 必须落盘时增加临时文件生命周期擦除
不做什么：
- 不做系统级防 dump 技术

## 7. 依赖关系
- 前置：T24
- 后置：T26/T30

## 8. 设计方案
- 新增 `loadPayloadBytes(...)` API（直接 byte[]）
- `DexEmbedManager` 按配置决定是否允许落盘回退
- 加入 finally 清理与失败回收

## 9. 涉及模块/类/文件
- `protection-runtime/DexEmbedManager`
- `protection-runtime/SecureClassLoader`
- `DexEmbedConfig` 新增策略字段

## 10. 输入输出
- 输入：已校验明文 payload bytes
- 输出：ClassLoader 实例与可观测窗口收敛报告

## 11. 验收标准
- 内存加载成功场景下不生成明文 dex 文件
- 落盘回退场景会自动清理临时文件

## 12. 测试方案
- 单测：无落盘断言
- 异常测试：加载失败后文件是否清除

## 13. 风险与注意事项
- 部分 Android 版本/ROM 可能需要落盘回退
- 需保证与 DexClassLoader 兼容

## 14. 与“商业级壳化链路”的对应关系
显著降低运行时暴露面，是从工程可用向商用防护演进的关键强化项。

