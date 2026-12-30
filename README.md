# DroidNest

DroidNest 是一个尝试在 Android 手机上运行虚拟 Android 系统的开源项目。第一阶段目标是启动通用 AOSP 测试镜像，不是把 vivo 原厂系统移植到小米手机。

## 当前状态

目前应用可以选择一个文件，并显示手机的 CPU 架构、内存、可用空间，以及应用是否能读取 `/dev/kvm`。虚拟机执行引擎和来宾系统画面**还没有实现**，所以现在不能启动 Android 镜像。

Redmi 14R 可以作为后续测试设备，但能否运行、运行速度如何，取决于系统是否允许使用虚拟化能力、可用内存以及镜像是否兼容。无法读取 `/dev/kvm` 不一定代表手机硬件不支持虚拟化。

vivo 原厂系统依赖特定 vivo 硬件上的专有驱动和组件。本项目不包含、不提取，也不分发 vivo 固件；普通刷机包不能直接当作虚拟机镜像启动。

## 用 GitHub 云端生成 APK

项目上传到 GitHub 后，每次更新都会自动尝试构建 APK：

1. 打开仓库的 **Actions（操作）** 页面。
2. 选择最新的 **Build Android APK（构建 Android 安装包）** 任务。
3. 等任务完成后，在页面下方的 **Artifacts（构建产物）** 下载 `droidnest-debug-apk`。
4. 解压下载的文件，点开 APK 安装。

安装包目前只有设备信息展示和镜像文件选择功能，**不能启动虚拟系统**。

## 本地构建

需要 JDK 17、Gradle 8.9 和 Android SDK Platform 35。在本目录运行：

```sh
gradle :app:assembleDebug
```

## 后续开发计划

1. 确定支持的 AOSP 镜像格式并检查镜像信息。
2. 选择并接入开源 ARM64 虚拟机引擎。
3. 实现虚拟机启动/停止、画面显示和触控输入。
4. 在 Redmi 14R 上测试性能并记录限制。

## 许可证

本项目使用 Apache License 2.0，详见 [LICENSE](LICENSE)。
