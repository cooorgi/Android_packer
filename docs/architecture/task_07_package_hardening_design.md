# Task-07 包加固与再签名流水线设计

## 1. 目标
- 在构建末端对 APK/AAB 产物执行加固处理、签名摘要生成与校验报告输出。

## 2. 输入
- `config/protection/package-hardening/input/*.apk`
- `config/protection/package-hardening/input/*.aab`

## 3. 输出
- 加固产物：
  - `build/outputs/protection/<profile>/hardened-packages/`
- 签名摘要：
  - 与产物同目录的 `*.sig`
- 审计报告：
  - `build/reports/protection/<profile>/package-hardening-report.txt`

## 4. 核心流程
1. 包结构识别（apk/aab）
2. 加固处理：
   - zip 产物注入 `META-INF/protection-hardened.txt`
   - 非 zip 产物追加 hardened 标记
3. 生成 SHA-256 指纹并写入 `*.sig`
4. 二次校验指纹一致性
5. 输出审计报告（数量、指纹、校验结果）

## 5. 失败策略
- `failOnCriticalChecks=true`：
  - 指纹校验失败或 required 类型缺失时阻断
- `failOnCriticalChecks=false`：
  - 输出 `WARN` 报告并继续
