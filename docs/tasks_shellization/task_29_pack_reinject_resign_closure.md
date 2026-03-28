# T29 - APK/AAB 回注与重签名闭环

## 1. 任务编号
T29

## 2. 任务名称
产物回注、重打包、重签名可发布闭环

## 3. 任务目标
把 Dex 载体与壳层产物回注到真实 APK/AAB，完成重签名与校验，形成可发布流水线。

## 4. 背景说明
当前 `HardenAndSignPackageTask` 已有产物处理与签名能力，但 Dex 回注闭环未完全结合。

## 5. 当前现状
- 支持模拟/真实签名模式
- 支持 zip marker hardening

## 6. 任务范围
做什么：
- 将 `.so`/资源载荷回注到最终 APK/AAB
- 接入 `apksigner/jarsigner` 全链验证
不做什么：
- 不改变业务打包系统的发布流程规范

## 7. 依赖关系
- 前置：T18/T22/T23
- 后置：T30/T31

## 8. 设计方案
- 在 package 阶段新增 `DexCarrierInjectStep`
- 输出 `*-protected-signed.apk|aab`
- 验证清单：包结构、签名、载体一致性

## 9. 涉及模块/类/文件
- `protection-build/HardenAndSignPackageTask`
- 新增 `protection-build/.../DexCarrierInjector`
- CI 脚本与样例工程配置

## 10. 输入输出
- 输入：原始 APK/AAB、载体产物、签名材料
- 输出：受保护签名产物 + 报告

## 11. 验收标准
- 产物可安装运行
- 签名验证通过
- 载体文件存在且可被 runtime 读取

## 12. 测试方案
- 自动化安装/启动 smoke test
- `apksigner verify` + 结构差异检查

## 13. 风险与注意事项
- AAB 与 APK 处理链差异
- 签名材料治理与安全存储

## 14. 与“商业级壳化链路”的对应关系
这是生产发布能力的硬条件，不完成无法进入真实交付。

