# Android 生产级壳化链路任务清单（Dex 嵌入与加载）

## 1. 总体目标
- 以当前 PoC 为基线，补齐 `构建期 -> 产物回注 -> 运行时加载 -> 策略联动 -> CI 门禁` 的完整闭环。
- 优先修复当前关键短板：AGP 接入、真实 Dex 剥离、递归解封装、`.so` 载体闭环、明文落盘窗口、签名回注闭环。

## 2. 任务列表（A~N）

| 编号 | 任务名 | 对应方向 | 依赖 |
|---|---|---|---|
| T18 | AGP Variant 接入 | A | - |
| T19 | 核心 Dex 真实剥离与重组 | B | T18 |
| T20 | Dex 分段与索引治理增强 | C | T19 |
| T21 | Dex 加密与封装格式增强 | D | T20 |
| T22 | `.so` 真实载体闭环 | E | T21 |
| T23 | 资源载体增强 | F | T21 |
| T24 | 运行时递归解封装联动 | G | T21,T22,T23 |
| T25 | 内存加载与明文窗口收敛 | H | T24 |
| T26 | 壳层生命周期状态机 | I | T24,T25 |
| T27 | 完整性校验多阶段增强 | J | T20,T21,T24 |
| T28 | 风险/策略联动深化 | K | T26,T27 |
| T29 | APK/AAB 回注与签名闭环 | L | T18,T22,T23 |
| T30 | 测试与验证体系 | M | T24~T29 |
| T31 | 文档与 CI/CD 门禁 | N | T30 |

## 3. 推荐执行顺序
1. T18 -> T19 -> T20 -> T21
2. T22 + T23（并行）
3. T24 -> T25 -> T26 -> T27 -> T28
4. T29 -> T30 -> T31

## 4. 产出目录
- [T18](D:/program/github/Android/docs/tasks_shellization/task_18_agp_variant_integration.md)
- [T19](D:/program/github/Android/docs/tasks_shellization/task_19_core_dex_extraction_rebuild.md)
- [T20](D:/program/github/Android/docs/tasks_shellization/task_20_dex_segmentation_index_governance.md)
- [T21](D:/program/github/Android/docs/tasks_shellization/task_21_dex_encryption_envelope_upgrade.md)
- [T22](D:/program/github/Android/docs/tasks_shellization/task_22_native_so_carrier_closure.md)
- [T23](D:/program/github/Android/docs/tasks_shellization/task_23_resource_carrier_enhancement.md)
- [T24](D:/program/github/Android/docs/tasks_shellization/task_24_runtime_recursive_unpack.md)
- [T25](D:/program/github/Android/docs/tasks_shellization/task_25_memory_load_plaintext_window_control.md)
- [T26](D:/program/github/Android/docs/tasks_shellization/task_26_loader_lifecycle_state_machine.md)
- [T27](D:/program/github/Android/docs/tasks_shellization/task_27_integrity_chain_hardening.md)
- [T28](D:/program/github/Android/docs/tasks_shellization/task_28_policy_risk_linkage.md)
- [T29](D:/program/github/Android/docs/tasks_shellization/task_29_pack_reinject_resign_closure.md)
- [T30](D:/program/github/Android/docs/tasks_shellization/task_30_test_validation_matrix.md)
- [T31](D:/program/github/Android/docs/tasks_shellization/task_31_docs_cicd_gate.md)

