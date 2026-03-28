# T22 - `.so` 真实载体闭环

## 1. 任务编号
T22

## 2. 任务名称
从 stub 容器升级到 Native 真实载体

## 3. 任务目标
将 `libcore_payload.so` 从“文件容器”升级为“NDK 编译产物 + JNI 读取接口 + 构建注入”的闭环链路。

## 4. 背景说明
当前 `.so` 写入只是 envelope 文本，`native/protection-dex-loader` 也是固定 stub 数据。

## 5. 当前现状
- 有 `dex_payload_provider.c` 桩接口
- 未自动注入真实 payload

## 6. 任务范围
做什么：
- 生成 native payload 对象文件或资源段
- 编译为真实 `.so` 并通过 JNI 导出读取接口
不做什么：
- 不引入高风险对抗细节

## 7. 依赖关系
- 前置：T21
- 后置：T24/T29

## 8. 设计方案
- 新增 `NativeCarrierAssemblerTask`
- 在构建阶段将加密 payload 转换为 C 数组或二进制段
- JNI API：`byte[] getEmbeddedPayload(String profile, String channel)`

## 9. 涉及模块/类/文件
- `native/protection-dex-loader/*`
- `protection-build/EmbedDexToSoTask`
- `protection-runtime/NativeDexProvider`

## 10. 输入输出
- 输入：加密 envelope payload
- 输出：真实 `.so` 与 JNI 访问链

## 11. 验收标准
- JNI 能返回构建期注入 payload
- runtime 使用 native source 可成功加载

## 12. 测试方案
- NDK 单测/集成测试
- Android 设备侧加载验证

## 13. 风险与注意事项
- ABI 差异（arm64-v8a/armeabi-v7a）
- so 体积与启动开销控制

## 14. 与“商业级壳化链路”的对应关系
这是“.so 载体可信闭环”关键节点，决定 native 载体是否真实可用。

