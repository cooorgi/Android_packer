# Task-04 混淆规则与白名单治理设计

## 1. 规则分层
- `config/protection/rules/baseline-rules.pro`
  - 最低安全基线规则（P0）
- `config/protection/rules/whitelist-rules.pro`
  - 反射/序列化关键类白名单（可审计）
- `config/protection/rules/thirdparty-rules.pro`
  - 第三方 SDK keep 规则
- `config/protection/profiles/<profile>/proguard-rules.pro`
  - profile 级补充规则

## 2. 插件接入点
- 在 `obfuscation` 阶段前增加 `validateRules` 阶段：
  - `protection<Profile>ValidateRules`
  - 校验通过后才进入 `protection<Profile>Obfuscation`

## 3. 校验内容
- 必需规则文件存在性（baseline/whitelist）
- keep 冲突检测：
  - 同一类同时出现 `-keep class ...` 与 `-keep,allowobfuscation class ...`
- 审计报告生成：
  - `build/reports/protection/<profile>/rules-validation.txt`
- 合并规则产物：
  - `build/intermediates/protection/<profile>/merged-rules.pro`

## 4. 失败策略
- `failOnCriticalChecks=true`
  - 规则冲突直接失败（阻断）
- `failOnCriticalChecks=false`
  - 进入回退模式，仅使用 baseline + whitelist 生成合并规则
