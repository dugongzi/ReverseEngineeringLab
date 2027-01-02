<p align="center">
  <img src="docs/screenshots/icon.png" width="112" height="112" alt="逆向靶场 PRO 新版图标" />
</p>

<h1 align="center">逆向靶场 PRO</h1>

<p align="center">
  在 Android 手机上练习应用逆向分析，从一次加密调用到影视应用中的会员权益。<br />
  <strong>Android 7.0+　·　Kotlin / Java　·　GPL-3.0</strong>
</p>

<p align="center">
  <a href="https://jsxposed.org">JSXPOSEDX 官网</a> ·
  <a href="https://www.yuque.com/ababa-haoqq/hake3e/ts43ti2b0a0n52cw?singleDoc">下载与工具包</a> ·
  <a href="docs/capture.md">抓包专题使用说明</a>
</p>

## 界面预览

<table>
  <tr>
    <th width="33%">首页</th>
    <th width="34%">全部关卡</th>
    <th width="33%">专题</th>
  </tr>
  <tr>
    <td><a href="docs/screenshots/home.png"><img src="docs/screenshots/home.png" width="100%" alt="首页展示继续训练、完成进度、最近使用和推荐专题" /></a></td>
    <td><a href="docs/screenshots/challenges.png"><img src="docs/screenshots/challenges.png" width="100%" alt="全部关卡页面展示搜索栏、收藏和已完成筛选以及双列关卡卡片" /></a></td>
    <td><a href="docs/screenshots/topic.png"><img src="docs/screenshots/topic.png" width="100%" alt="抓包专题展示本地 HTTP 服务和带本地、外部标签的训练关卡" /></a></td>
  </tr>
  <tr>
    <td align="center">继续上次的训练</td>
    <td align="center">搜索关卡，查看收藏</td>
    <td align="center">按专题选择练习与工具</td>
  </tr>
</table>

点击截图可查看原图。

## 第一次练习

1. 打开 **靶场 → 专题 → 抓包专题 → AES 加密响应**。本地 HTTP 服务默认随应用启动。
2. 连续点击两次 **请求 AES 密文**，再点 HTTP 悬浮球，分别打开两条记录。比较同一份模拟数据在两次响应中的变化。
3. 回到抓包专题，打开 **实战篇 · 获取会员权益**。进入「黄豆短剧」的个人主页刷新权益，对照免费影片与会员专享影片的播放状态，观察响应数据如何影响界面。
4. 下次打开应用时，点击首页的 **继续训练** 即可回到上次访问的关卡。

> 内置抓包工具只展示本机测试服务处理的 HTTP 请求与响应。进入标有「外部」的关卡时，悬浮球会隐藏。服务开关位于 **抓包专题 → 专题工具 → 本地 HTTP 服务**。详见[使用说明](docs/capture.md)。

## 专题与关卡

| 专题 | 训练关卡 | 观察重点 |
| --- | --- | --- |
| 会员 | 会员状态、会员进阶、会员类型 | 账号状态、等级与权益展示 |
| 抓包 | AES 加密响应、获取会员权益、获取完整视频（M3U8）、抓包检测、会员类型 | 本地与外部请求、响应内容和业务状态 |
| 加密 | AES 加密、HMAC、MD5 / SHA | 对称加密、消息认证与摘要的输入输出 |
| 系统 | 截屏测试、版本更新 | 截屏行为、版本判断与界面反馈 |
| 设备 | 通讯录、定位测试、机器码识别 | 系统权限、位置数据与设备绑定 |
| 加固对抗 | SO 层校验、环境检测、代码虚拟化、签名校验 | native 层校验、反调试检测、字节码虚拟机、重打包校验 |

## 训练记录与设置

- **收藏与完成**　普通关卡在详情页勾选。沉浸式关卡可长按关卡卡片管理，影院里的影片收藏单独保存。
- **进度与成就**　首页可查看总体进度，「我的」可展开成就条件。记录保存在本机。
- **教程与外观**　在「我的」切换深色模式、检查更新，或打开哔哩哔哩、抖音、快手和小红书的使用教程。

## 本地构建

准备 JDK 17 和 Android SDK Platform 35，在项目根目录运行 Gradle Wrapper。

```powershell
# Windows PowerShell
.\gradlew.bat :app:assembleDebug
```

```bash
# macOS / Linux
./gradlew :app:assembleDebug
```

调试包输出到 `app/build/outputs/apk/debug/`。

如需接入公告与更新服务，复制 [`.env.example`](.env.example) 为 `.env`，填写接口地址 `API_URL` 和应用编号 `APP_ID`。未配置时显示默认公告，跳过远程更新检查。

发布签名配置保存在 `local.properties`，默认密钥库为 `app/muxue.jks`。请勿提交签名文件或凭证。版本号和发布流程见 [Git 工作流规范](GIT_WORKFLOW.md)。

## 使用范围与许可

请在本靶场或已获授权的环境中练习。通讯录和定位关卡可能读取设备数据，建议使用测试设备和模拟数据。

本项目采用 [GNU GPL v3.0](LICENSE) 许可证。
