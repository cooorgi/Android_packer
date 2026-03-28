# Task-05 字符串/常量保护设计

## 1. 目标
- 对高价值字符串进行编译期加密，降低静态明文暴露风险。
- 在运行时通过统一解密器还原字符串，保持业务行为不变。

## 2. 输入与输出
- 输入：
  - `config/protection/string-protection/strings.properties`
  - `config/protection/string-protection/whitelist.txt`
- 输出：
  - `build/generated/sources/protection/<profile>/.../ProtectedStrings<Profile>.java`
  - `build/reports/protection/<profile>/string-protection.txt`

## 3. 编排位置
- 任务：`protection<Profile>GenerateProtectedStrings`
- 顺序：`obfuscation -> generateProtectedStrings -> resourceProtection`

## 4. 核心策略
- 加密算法：`XOR + SHA-256(seed) + Base64`
- seed 规则：`<profile>::<key>`
- 白名单策略：
  - 白名单值不加密，用于关键性能路径或可公开文案

## 5. 运行时解密
- 类：`com.cooorgi.protection.runtime.StringDecryptor`
- 方法：`decrypt(String encryptedBase64, String seed)`

## 6. 失败与降级
- 字符串源文件缺失：生成空类并记录 `SKIPPED_NO_INPUT`
- profile 关闭字符串保护：生成空类并记录 `SKIPPED`
