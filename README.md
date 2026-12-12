# 魅族15性能优化助手（Meizu15Booster）

适配 Android 7.1.1（API 25）及以上，面向无 Root 魅族15设备。

## 当前版本功能
- 设备信息、RAM、内部存储、电池状态读取
- 基础 CPU 负载读取（系统允许时）
- 卡顿诊断建议
- 微信、抖音启动入口
- 微信应用详情、电池、存储、应用管理和开发者选项入口
- GitHub Actions 自动构建 Debug APK

## 构建
GitHub Actions → Android APK Build。构建成功后，在 Artifacts 下载 `Meizu15Booster-debug-apk`。

## 能力边界
普通无 Root Android 应用不能任意结束其他应用、清理其他应用私有缓存、修改 CPU/GPU 频率或禁用系统服务。本项目只提供设备诊断、建议和系统设置入口，不会删除用户个人文件。
