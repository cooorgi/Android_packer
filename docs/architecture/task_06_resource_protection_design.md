# Task-06 资源保护与映射稳定设计

## 1. 目标
- 对资源文件进行重命名保护并输出映射，提升资源逆向成本。
- 通过兼容检查避免动态引用、多语言、暗色主题资源缺失。

## 2. 输入配置
- `config/protection/resource-protection/input/`
- `config/protection/resource-protection/whitelist.txt`
- `config/protection/resource-protection/compatibility.properties`

## 3. 输出产物
- 保护后资源目录：
  - `build/intermediates/protection/<profile>/resources-protected/`
- 映射文件：
  - `build/reports/protection/<profile>/resource-mapping.csv`
- 兼容报告：
  - `build/reports/protection/<profile>/resource-compatibility.txt`

## 4. 核心策略
- 白名单资源保持原始路径（`WHITELIST_KEEP`）。
- 非白名单资源重命名为 `r_<index>_<hash>.<ext>`（`RENAME`）。
- 兼容检查覆盖：
  - `dynamicRefs`
  - `multilingual`
  - `darkMode`

## 5. 失败策略
- `failOnCriticalChecks=true`：兼容错误阻断构建。
- `failOnCriticalChecks=false`：输出 `WARN` 报告并继续。
