# 开源 Android 应用加固/保护/混淆工具技术研究（2026-03）

## 1. 项目概览

本报告面向“合法应用保护”场景，聚焦开源 Android 相关保护工具，覆盖混淆、重构、RASP 与安全分析工具链。目标是为自研 Android 加固系统提供可复用能力与架构参考。

调研时间：2026-03-28  
调研方法：以官方 GitHub/官方文档为主，补充 Android 官方文档与 AOSP/R8 仓库信息。  
说明：对无法直接从公开页面确认的内容，会显式标注“根据当前代码/文档推测”。

### 1.1 调研对象清单（10个）

| 项目 | 定位 | 维护状态（基于公开页面） | 许可证 |
|---|---|---|---|
| Obfuscapk | APK 黑盒混淆/重构 | 已归档，停止维护 | MIT |
| dProtect | ProGuard 扩展型混淆 | 低活跃（主仓更新较早） | GPL-2.0 |
| ProGuard | 字节码 shrink/optimize/obfuscate | 活跃 | GPL-2.0 |
| R8 | Android 官方优化/混淆器 | 高活跃 | 开源（AOSP/R8 仓） |
| AndResGuard | 资源混淆与重打包 | 中低活跃（社区仍使用） | Apache-2.0 |
| ReDex | Dex 级优化框架 | 活跃 | MIT |
| Free-RASP-Android | 运行时风险检测 SDK | 活跃（含 freemium 模式） | MIT（开源部分） |
| MobSF | 移动安全静动态分析平台 | 高活跃 | GPL-3.0 |
| RMS | 运行时动态分析/Hook 工具界面 | 活跃 | GPL-3.0 |
| Apktool | APK 逆向工程与重构工具 | 活跃 | Apache-2.0 |

---

## 2. 开源项目逐个分析

## 2.1 Obfuscapk

### 项目概览
- 名称：Obfuscapk
- 地址：https://github.com/ClaudiuGeorgiu/Obfuscapk
- 协议：MIT
- 维护状态：页面明确标注“项目已归档，不再维护”
- 定位：APK 黑盒混淆与重构（无需源代码）

### 核心能力
- 基于 APK 反编译后改写 smali/manifest/resources。
- 支持多种插件式混淆器（命名改写、插桩、字符串相关处理等）。
- 支持 rebuild/zipalign/sign 流程拼装。

### 技术原理（重点）
- 核心技术是 `apktool` 反编译与回编译链路。
- 通过插件系统按顺序执行“变换器”，操作对象是反编译产物，不是 Java/Kotlin 源代码。
- 适合黑盒实验和批处理评估；本质是“重构+改写”，不是商业壳化。

### 模块结构分析
- CLI/编排层：解析参数、组织插件链。
- 插件层：每个 obfuscator 实现统一接口。
- 构建辅助层：调用 apktool、apksigner、zipalign。
- 输入输出：输入 APK/AAB，输出可安装重打包产物（依赖签名配置）。

### 运行流程
1. 输入 APK。
2. 使用 apktool 解包/反编译。
3. 顺序执行插件改写。
4. 回编译并对齐、签名。
5. 输出混淆后 APK。

### 优点
- 黑盒、自动化、插件化，研究价值高。
- 对“无源代码样本”仍可实验。

### 局限
- 官方已归档，长期演进风险高。
- 对抗强度有限，难达商业壳级别。
- 构建稳定性强依赖 apktool 与样本兼容性。

---

## 2.2 dProtect

### 项目概览
- 名称：dProtect
- 地址：https://github.com/open-obfuscator/dProtect
- 协议：GPL-2.0
- 维护状态：低活跃（主仓 release 较早，组织内其他仓仍有更新）
- 定位：在 ProGuard 之上增强代码混淆能力

### 核心能力
- 在传统符号混淆基础上增加算术、字符串、常量、控制流等混淆规则。
- 兼容 Android Gradle 集成方式（类似 ProGuard 配置方式）。

### 技术原理（重点）
- 沿用 ProGuard 规则生态，增加自定义混淆指令（例如字符串/常量/控制流规则）。
- 设计目标是“降低迁移成本”：已有 ProGuard 经验可直接迁移到 dProtect。
- 对逆向影响主要体现在“语义阅读成本”增加，而非壳层级运行时保护。

### 模块结构分析
- 规则解析与编排层：读取 dprotect 规则。
- 字节码变换层：对 class 层进行增强混淆。
- Gradle 接入层：构建脚本集成与任务触发。

### 运行流程
1. 构建阶段读取规则文件。
2. 在 shrink/obfuscate 流程中执行增强变换。
3. 输出变换后字节码/产物。

### 优点
- 与 ProGuard 生态兼容，接入成本低。
- 规则化表达，便于 CI 管理。

### 局限
- 活跃度相对有限。
- 仍属编译期保护，缺少完整运行时链路。

---

## 2.3 ProGuard

### 项目概览
- 名称：ProGuard
- 地址：https://github.com/Guardsquare/proguard
- 协议：GPL-2.0
- 维护状态：活跃（近期仍有 release）
- 定位：Java/Android 字节码 shrink/optimize/obfuscate 基础设施

### 核心能力
- 删除无用类/字段/方法。
- 代码优化与重写。
- 标识符混淆（重命名）。

### 技术原理（重点）
- 静态可达性分析 + 规则驱动保留（keep rules）。
- 在“减体积 + 提升运行效率 + 基础混淆”三者间做工程平衡。
- 主要解决“体积/可见性”问题，不直接等同于壳化防护。

### 模块结构分析
- CLI/Gradle Task 接入层。
- 规则与图分析层。
- 字节码改写层。
- 输出 mapping 与优化后产物。

### 运行流程
1. 读取输入 jar/class 与规则。
2. 进行 shrink/optimize/obfuscate。
3. 生成输出产物与 mapping。

### 优点
- 生态成熟，工具链兼容广。
- 可作为任何保护系统的“基础层”。

### 局限
- 强度受规则质量影响大。
- 缺少原生运行时防护与策略联动。

---

## 2.4 R8（Android 官方）

### 项目概览
- 名称：R8（含 D8）
- 地址：https://r8.googlesource.com/r8 、https://developer.android.com/topic/performance/app-optimization/enable-app-optimization
- 协议：开源（AOSP/R8 仓；license 文件含 BSD/第三方许可集合）
- 维护状态：高活跃（主分支持续更新，AGP 深度集成）
- 定位：Android 官方优化器（shrinker+optimizer+obfuscator+dexing 相关链路）

### 核心能力
- 代码收缩、优化、混淆、资源压缩联动（结合 AGP 配置）。
- 与 keep rules 强绑定，支持细粒度保留策略。

### 技术原理（重点）
- 多阶段静态分析与重写。
- 与 Android 构建系统强耦合，产物稳定性和兼容性优于第三方拼装链。
- 通过规则控制“保护强度 vs 运行稳定性”。

### 模块结构分析
- AGP 集成层（构建期开关和规则注入）。
- 编译优化层（图分析与重写）。
- 输出层（dex/classfile + mapping）。

### 运行流程
1. Release 构建启用最小化/压缩选项。
2. R8 执行 shrink/optimize/obfuscate。
3. 输出 dex 与 mapping，进入后续打包流程。

### 优点
- 官方支持、持续维护、与 AGP 兼容最佳。
- 是生产 Android 构建优化的事实标准。

### 局限
- 非壳方案，不提供完整 Dex 加密加载链。
- 无内建 RASP/云策略联动。

---

## 2.5 AndResGuard

### 项目概览
- 名称：AndResGuard
- 地址：https://github.com/shwenzhang/AndResGuard
- 协议：Apache-2.0
- 维护状态：中低活跃（根据公开仓信息与配置栈可见一定年代特征）
- 定位：资源混淆、资源压缩与重打包

### 核心能力
- 资源路径/名称短化（如 res 路径和资源名映射）。
- 支持 7zip 重打包与体积优化。
- 支持白名单和 mapping 保留。

### 技术原理（重点）
- 将资源层作为独立保护面：减小可读性并压缩体积。
- 通过 mapping/whiteList 降低运行期资源查找兼容问题。
- 对抗 Apktool 的“资源可读性”有帮助，但并非核心代码防护。

### 模块结构分析
- `AndResGuard-cli` 命令行模块。
- `AndResGuard-core` 核心处理模块。
- `AndResGuard-gradle-plugin` 构建接入。
- `AndResGuard-example` 样例。

### 运行流程
1. 输入 APK 或在 Gradle 流程中挂载任务。
2. 解析资源表并按规则重命名/压缩。
3. 生成 mapping，重打包输出产物。

### 优点
- 资源层保护可独立落地。
- 对包体积控制有实际价值。

### 局限
- 对代码级逆向阻断有限。
- 部分历史配置依赖（如旧仓库生态）增加接入成本。

---

## 2.6 ReDex

### 项目概览
- 名称：ReDex
- 地址：https://github.com/facebook/redex
- 协议：MIT
- 维护状态：活跃（有较新的 release）
- 定位：Dex 字节码优化框架

### 核心能力
- 面向 dex 的优化 pass 框架。
- 对 APK 体积和性能进行后端优化。

### 技术原理（重点）
- 在“dex 已生成但尚未最终封装”阶段执行优化。
- 采用 pass pipeline，可插拔扩展。
- 重点是优化与工程可扩展，不是专用壳化产品。

### 模块结构分析
- `libredex`/`opt` 等优化核心。
- `pyredex`/`redex.py` 编排入口。
- 配置与检查器模块（规则化控制）。

### 运行流程
1. 读取 APK/dex。
2. 按配置执行多个 pass。
3. 写回优化产物并交付打包。

### 优点
- Dex 级处理能力强，插件化好。
- 适合大应用优化流水线。

### 局限
- 学习和调参成本较高。
- 非完整加固壳，运行时防护能力弱。

---

## 2.7 Free-RASP-Android（Talsec）

### 项目概览
- 名称：Free-RASP-Android
- 地址：https://github.com/talsec/Free-RASP-Android
- 协议：MIT（开源部分）；整体为 freemium（含二进制部分）
- 维护状态：活跃（近期仍有 release）
- 定位：运行时应用自保护（RASP）SDK

### 核心能力
- 风险环境检测（root、调试/Hook 迹象、模拟器、篡改等）。
- 运行期安全事件监测与联动。

### 技术原理（重点）
- 在 App 运行时持续采集环境信号并做风险判断。
- 强调“检测与响应”，不是构建期混淆工具。
- 对逆向影响体现为“提高动态调试与篡改成本”。

### 模块结构分析
- SDK 模块（接入 App）。
- 示例 App（`FreeRASPDemoApp`）用于验证与演示。
- 文档与策略配置入口（厂商侧）。

### 运行流程
1. App 集成 SDK。
2. 启动后执行风险检测。
3. 告警/上报/执行策略动作。

### 优点
- 运行时防护能力直接可用。
- 检测类能力覆盖较广。

### 局限
- 开源部分 + 二进制部分混合，透明度有限。
- 对企业治理要求较高（策略、误报、合规）。

---

## 2.8 MobSF

### 项目概览
- 名称：Mobile Security Framework（MobSF）
- 地址：https://github.com/MobSF/Mobile-Security-Framework-MobSF
- 协议：GPL-3.0
- 维护状态：高活跃（持续版本发布）
- 定位：移动应用静态/动态安全分析平台

### 核心能力
- APK/IPA 等静态分析。
- Android/iOS 动态分析与运行时观察。
- CI/CD 接入（REST API/自动化流程）。

### 技术原理（重点）
- “分析平台”而非“加固引擎”。
- 通过规则库、反编译链、动态沙箱等方式输出漏洞与风险报告。
- 对加固工程的价值在于“评估与回归验证”，不是直接防护。

### 模块结构分析
- Web 平台与任务编排模块。
- 静态分析模块（清单、代码、依赖、权限等）。
- 动态分析模块（运行期行为、流量与 hook 观测）。
- 报告与 API 模块。

### 运行流程
1. 上传 APK/源码。
2. 触发静态分析。
3. 可选动态分析会话。
4. 输出结构化报告与 API 结果。

### 优点
- 一体化强，自动化与可视化成熟。
- 适合作为加固前后效果评估平台。

### 局限
- 不是加壳方案。
- 动态分析环境搭建有成本。

---

## 2.9 RMS（Runtime Mobile Security）

### 项目概览
- 名称：RMS-Runtime-Mobile-Security
- 地址：https://github.com/m0bilesecurity/RMS-Runtime-Mobile-Security
- 协议：GPL-3.0
- 维护状态：活跃（版本持续更新）
- 定位：基于 Frida 的运行时分析与交互工具

### 核心能力
- 运行期类/方法发现、hook、调用追踪。
- Web UI 驱动的动态分析交互。

### 技术原理（重点）
- 依赖 Frida 与 frida-server。
- 通过脚本注入在运行时进行观测和干预。
- 本质是分析工具，用于安全测试与验证，不是保护 SDK。

### 模块结构分析
- Node.js CLI/UI 层。
- Frida agent/script 层。
- 设备连接与会话管理层。

### 运行流程
1. 本地安装并启动 RMS。
2. 连接目标设备与 frida-server。
3. 在 Web 界面执行运行时观测与脚本。

### 优点
- 动态分析效率高，适合安全测试。
- 与移动逆向研究生态兼容。

### 局限
- 不是防护产品。
- 依赖调试环境，生产端不可直接替代 RASP。

---

## 2.10 Apktool

### 项目概览
- 名称：Apktool
- 地址：https://github.com/iBotPeaches/Apktool
- 协议：Apache-2.0
- 维护状态：活跃（持续发布与 PR 更新）
- 定位：APK 反编译/重编译基础工具

### 核心能力
- 解码资源到近似原始形式。
- 反汇编/重建 APK，便于分析和修改。

### 技术原理（重点）
- 通过解析 APK 结构、资源表、smali 等实现还原与重建。
- 是众多 APK 重构类工具（如 Obfuscapk、部分审计链）的底座。

### 模块结构分析
- 资源解码模块。
- 反汇编与重建模块。
- CLI 与脚本封装模块。

### 运行流程
1. `apktool d` 反编译。
2. 修改资源或 smali。
3. `apktool b` 重建 APK。

### 优点
- 开源成熟、社区广泛使用。
- 是逆向与防护研究的通用基础设施。

### 局限
- 本身不是加固器。
- 反而常作为“分析端”工具被对抗。

---

## 3. 技术分类总结

## 3.1 代码混淆类
- 代表：ProGuard、R8、dProtect、ReDex（偏优化+变换）。
- 解决问题：减小代码可读性、减少冗余代码、提升部分性能。
- 不解决问题：完整壳层、运行时主动防护、云端策略治理。

## 3.2 APK 重构类
- 代表：Obfuscapk、AndResGuard、Apktool（底座）。
- 解决问题：APK 黑盒改写、资源混淆、重打包自动化。
- 不解决问题：强运行时防护与高对抗动态保护。

## 3.3 RASP（运行时保护）
- 代表：Free-RASP-Android。
- 解决问题：运行环境风险检测、策略化响应。
- 不解决问题：构建期深度代码重构与壳化封装。

## 3.4 安全分析工具
- 代表：MobSF、RMS。
- 解决问题：静动态评估、验证加固效果、发现风险。
- 不解决问题：直接交付“防护能力”。

## 3.5 综合安全框架（开源现状）
- 现状：完全开源且接近商业壳平台的一体化方案较少。
- 结论：通常需要“多工具拼装 + 自研核心链路”。

---

## 4. 开源方案 vs 商业加固（360/腾讯/顶象等）

| 维度 | 开源主流方案（总体） | 商业加固平台（总体） |
|---|---|---|
| 壳层机制 | 通常缺失或较弱 | 通常完整 |
| Dex 加密 | 多数缺失或轻量 | 常见且体系化 |
| 动态加载链 | 少量 PoC 级 | 完整工程链常见 |
| 运行时防护 | 依赖单独 RASP SDK | 常为一体化策略 |
| 云端策略治理 | 多数缺失 | 常见（策略下发/风控联动） |
| 抗逆向能力 | 中低到中 | 中高到高 |
| 可控性/透明度 | 高（源码可审） | 低到中（黑盒能力多） |
| 工程复杂度 | 组合复杂、维护分散 | 平台接入简化但成本高 |

结论：开源工具“可研究、可扩展、可验证”，商业平台“链路完整、交付成熟、对抗更强”。

---

## 5. 技术趋势总结

- 趋势1：仅混淆（obfuscation）已不够，正在向“混淆 + 运行时检测”组合演进。
- 趋势2：构建期保护与运行时保护边界正在融合，强调全生命周期治理。
- 趋势3：静态保护仍是基础，但动态策略联动（RASP/策略引擎）成为核心增量。
- 趋势4：Android 生态中 R8/AGP 官方链路地位增强，第三方工具更多走“增强层”。
- 趋势5：Native 侧与 LLVM 侧混淆能力（如 O-MVLL）成为高阶补充方向（主要用于 native 代码）。

---

## 6. 对自研 Android 加固系统的启发（重点）

## 6.1 可直接复用的开源能力

- 构建期基础：R8/ProGuard 规则体系与 keep-rule 工程治理。
- 资源保护：AndResGuard 思路（资源名/路径混淆 + mapping）。
- APK 处理链：Apktool/zipalign/apksigner 等标准工具链能力。
- 评估体系：MobSF + RMS 作为“防护效果验证与回归测试”平台。

## 6.2 必须自研的关键能力

- Dex 加密与分段封装：实现可配置、可验证、可回滚的封装格式。
- 壳层与加载器：Application 生命周期接入、递归解封装、ClassLoader 装载控制。
- 运行时防护：完整性校验、环境风险检测、策略化阻断/降级。
- 后端治理：密钥管理、策略签名校验、审计日志与灰度策略。

## 6.3 推荐高层架构（工程化）

1. `protection-build`：AGP Variant 接入、核心 Dex 剥离、分段、加密、载体写入、回注签名。
2. `protection-runtime`：壳层状态机、递归解封装、完整性多阶段校验、内存加载控制。
3. `protection-native`：native 载体读取接口与最小暴露面。
4. `protection-policy/backend`：策略下发、签名校验、风险联动、审计追踪。
5. `qa-lab`：样例 App、性能基准、篡改实验、CI 门禁。

## 6.4 落地建议（分阶段）

- Phase 1（闭环优先）：AGP 接入 + APK/AAB 回注签名 + 运行时最小可用加载链。
- Phase 2（对抗增强）：多段封装、完整性分阶段校验、策略联动阻断。
- Phase 3（治理成熟）：密钥托管、可观测性、兼容性矩阵、自动回归与门禁。

---

## 7. 总结

开源 Android 保护生态的现实格局是：  
“基础工具很成熟（R8/ProGuard/Apktool/MobSF），但完整商业级壳化链路通常不存在单一开源替代”。  

对自研系统而言，最佳路线不是“寻找一个全能开源项目”，而是：  
“以官方构建链和成熟开源工具为底座，自研 Dex 封装加载、运行时防护、策略治理三条核心链路，并用分析工具持续验证”。

---

## 参考来源（官方优先）

1. Obfuscapk: https://github.com/ClaudiuGeorgiu/Obfuscapk  
2. dProtect: https://github.com/open-obfuscator/dProtect  
3. open-obfuscator 组织页: https://github.com/open-obfuscator  
4. ProGuard: https://github.com/Guardsquare/proguard  
5. Android R8 官方文档: https://developer.android.com/topic/performance/app-optimization/enable-app-optimization  
6. R8 源码仓: https://r8.googlesource.com/r8  
7. AOSP external/r8: https://android.googlesource.com/platform/external/r8/%2Brefs  
8. AndResGuard: https://github.com/shwenzhang/AndResGuard  
9. ReDex: https://github.com/facebook/redex  
10. Free-RASP-Android: https://github.com/talsec/Free-RASP-Android  
11. MobSF: https://github.com/MobSF/Mobile-Security-Framework-MobSF  
12. RMS: https://github.com/m0bilesecurity/RMS-Runtime-Mobile-Security  
13. Apktool: https://github.com/iBotPeaches/Apktool  

