# Task-17：Dex 核心代码嵌入（.so / 资源）保护链路

## 任务编号
Task-17

## 任务名称
Dex 核心代码嵌入保护（构建期剥离 + 运行时恢复）

## 任务目标
在合法应用保护前提下，引入可工程化的 Dex 载体切换能力，将核心代码片段从主 dex 逻辑上剥离为独立 payload，并嵌入 `.so` 或资源载体，配合运行时动态加载骨架，提升逆向门槛。

## 任务范围
- 构建期：
  - 核心类清单读取
  - Dex 提取任务（骨架）
  - Dex 嵌入 `.so` 载体任务（骨架）
  - Dex 嵌入资源载体任务（骨架）
  - 产物索引与报告
- 运行时：
  - Native / Resource payload provider
  - payload 解包与完整性校验接口
  - 动态 classloader 骨架与加载回退
- 文档：
  - 方案设计文档、流程图、配置说明

## 依赖关系
- 前置依赖：Task-03（构建插件框架）、Task-07（包处理链路）、Task-08（运行时完整性）
- 后续依赖：
  - Task-14（CI/CD 发布门禁）可纳入 Dex 嵌入报告
  - Task-15（测试矩阵）需补充 Dex 嵌入场景验收

## 输入输出
- 输入：
  - `config/protection/dex-embedding/input/*.dex`
  - `config/protection/dex-embedding/core-class-list.txt`
- 输出：
  - `build/intermediates/protection/<profile>/dex-embedding/core-extracted.dex`
  - `build/intermediates/protection/<profile>/dex-embedding/native/libcore_payload.so`
  - `build/intermediates/protection/<profile>/dex-embedding/assets/core_payload.dat`
  - `build/reports/protection/<profile>/dex-*.txt|json`

## 实现要点
1. 通过 `protection { dexEmbeddingEnabled ... }` 统一开关与模式。
2. 引入三段式任务链：
   - `ExtractDexTask`
   - `EmbedDexToSoTask`
   - `EmbedDexToResTask`
3. 引入 `DexEmbeddingSupport` 抽取公共文件处理与报告逻辑。
4. 运行时引入 `DexEmbedManager` 与 `SecureClassLoader`，支持 strict/fallback 行为控制。
5. 仅提供合法防护骨架，不引入规避审计或绕过平台机制的实现。

## 验收标准
- 插件可注册并执行 `protection<Profile>ExtractDex / EmbedDexToSo / EmbedDexToRes`。
- 任务链可生成载体与报告文件。
- 运行时骨架可在单元测试中完成 payload 读取、解包、加载路径选择与降级。
- 文档包含构建与运行时流程图、配置说明、合规说明。
