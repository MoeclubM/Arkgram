<p align="center">
  <img src="TMessagesProj/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png" width="88" height="88" alt="ArkGram 图标">
</p>

<h1 align="center">ArkGram</h1>

<p align="center">基于 Telegram Android 的开源客户端，提供多账号、翻译、自定义 AI 和米黄色主题。</p>

<p align="center">
  <a href="https://github.com/MoeclubM/Arkgram/releases/latest"><strong>下载 APK</strong></a> ·
  <a href="https://play.google.com/store/apps/details?id=moe.telecom.arkgram">Google Play</a> ·
  <a href="docs/releases">更新日志</a>
</p>

## 下载与安装

正式版支持 Android 7.0（API 24）及以上，包含 ARMv7、ARM64、x86 和 x86_64。下列版本使用各自的包名，可以同时安装。

| 版本 | 安装方式 | Android 包名 |
| --- | --- | --- |
| 独立版 | 从 GitHub Release 下载并安装 `ArkGram-版本号.apk` | `moe.telecom.arkgram.web` |
| 商店版 | 从 Google Play 安装，由 Play 管理更新 | `moe.telecom.arkgram` |
| 测试版 | 从 [Beta 构建](https://github.com/MoeclubM/Arkgram/actions/workflows/beta.yml) 下载 APK | `moe.telecom.arkgram.beta` |

## 主要功能

- **多账号**支持最多 32 个账号，沿用 Telegram 的账号切换方式。
- **翻译**支持消息和聊天翻译，可选 Telegram、其他翻译服务或自定义模型。
- **自定义 AI**支持 OpenAI Chat Completions、Responses 和 Claude Messages 接口，可用于应用内的 AI 入口与聊天总结。
- **界面和内容**提供带米黄色强调色的浅色与深色主题、可调整的底栏、Markdown 显示和广告过滤设置。
- **媒体与设置**支持调整下载速度与媒体质量、管理下载文件、导入和导出增强设置。

### 开发版界面设置

- 在「设置 → 语言」切换应用语言时，ArkGram 增强功能会同步切换。语言包缺少的文案由内置翻译补齐，支持简体中文、繁体中文、英语、阿拉伯语、德语、西班牙语、意大利语、韩语、荷兰语、巴西葡萄牙语、俄语和乌克兰语。其他语言缺少的文案使用英语。
- 在「设置 → ArkGram → 界面风格」切换 Liquid Glass（默认）、Material Design 2 和 Material Design 3。切换后立即生效，也会随配置导出。三种风格共用当前主题和强调色。
- MD2 使用实色底栏、平铺列表和描边输入框，MD3 使用带选中标记的底栏、内嵌分组和填充输入框。ArkGram 设置中的开关、风格选择框和文本编辑弹窗使用 Android Material Components。切回 Liquid Glass 后沿用之前的模糊和透明度偏好。
- 支持模糊效果的 Android 13 及以上设备可在「设置 → ArkGram → 液态玻璃」开启效果。开启后，底栏会随触摸移动高光，聊天工具栏和浮动按钮会显示边缘折射，增强设置弹窗会使用磨砂背景。开启时会同时启用界面模糊和透明效果。省电模式可能暂时停用特效。

## 源码构建

当前基于 Telegram Android 13.4.6（7421）。构建环境需要 JDK 17、Android SDK 36、Build Tools 36.0.0、NDK 27.2.12479018 和 CMake 3.22.1。[上游源码](https://github.com/DrKLO/Telegram/commit/4a0740dc2)

```powershell
git clone --recursive --shallow-submodules https://github.com/MoeclubM/Arkgram.git
cd Arkgram
```

已克隆的仓库可以使用 `git submodule update --init --recursive --depth=1` 补齐子模块。

配置 Android SDK 和本机签名后，使用仓库自带的 Gradle Wrapper 构建。Windows 使用 `.\gradlew.bat`，Linux 和 macOS 使用 `./gradlew`。

| 产物 | Gradle 任务 |
| --- | --- |
| 调试 APK | `:TMessagesProj_App:assembleAfatDebug` |
| 商店版 APK / AAB | `:TMessagesProj_App:assembleBundleAfatRelease` / `:TMessagesProj_App:bundleBundleAfatRelease` |
| 独立版 APK / AAB | `:TMessagesProj_AppStandalone:assembleAfatStandalone` / `:TMessagesProj_AppStandalone:bundleAfatStandalone` |

### 自行分发

- 申请自己的 Telegram API ID 和 API Hash，并修改 `TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java`。[Telegram 应用管理](https://my.telegram.org/apps)
- 在 `gradle.properties` 设置应用包名和版本，使用自己的名称和标识，并注明是非官方客户端。
- 在 Firebase 中为实际包名配置应用，将自己的 `google-services.json` 放入相应模块。
- 将签名文件放在 `TMessagesProj/config/release.keystore`，通过本机 `local.properties` 或 CI 私密变量提供 `RELEASE_KEY_ALIAS`、`RELEASE_KEY_PASSWORD` 和 `RELEASE_STORE_PASSWORD`。请勿提交私密凭据。

发版说明写入 `docs/releases/<标签>.md`。CI 按版本标签构建和签名，公开发布独立版 APK，并将签名 AAB 保存在构建产物中。商店上传使用 `-store.aab`。商店版版本代码跟随上游，独立版版本代码按构建时间递增。[Release 工作流](https://github.com/MoeclubM/Arkgram/actions/workflows/release.yml)

## 反馈与贡献

反馈问题时请提供 ArkGram 版本、Android 版本和复现步骤。欢迎提交代码或文档修订，构建及测试由 GitHub Actions 验证。[问题反馈](https://github.com/MoeclubM/Arkgram/issues) · [提交改动](https://github.com/MoeclubM/Arkgram/pulls)

## 隐私与许可证

下载的聊天文件保存在系统公共目录 `Download/ArkGram`。AI 请求会发送到用户配置的服务。数据处理和账号删除说明见隐私政策。请勿在公开问题中附上验证码、密码或 API 密钥。[隐私政策](https://www.telecom.moe/arkgram/privacy/) · [支持邮箱](mailto:moecaa@telecom.moe)

ArkGram 是非官方客户端，与 Telegram 官方无隶属关系。源码采用 GNU GPL v2，第三方组件沿用各自的许可证。[许可证](LICENSE) · [Telegram API](https://core.telegram.org/api) · [MTProto](https://core.telegram.org/mtproto)
