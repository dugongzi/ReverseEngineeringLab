<p align="center">
  <img src="app/src/main/ic_launcher-playstore.png" width="120" height="120" alt="逆向靶场 PRO" />
</p>

<h1 align="center">逆向靶场 PRO</h1>

<p align="center">
  <b>Android 逆向练习靶场</b><br />
  练手 / 关于：Hook 测试、抓包检测、机器码识别与 VIP 设备绑定演示
</p>

<p align="center">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-blue.svg" alt="License: GPL-3.0" /></a>
  <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84.svg?logo=android&logoColor=white" alt="Android 7.0+" />
  <img src="https://img.shields.io/badge/Kotlin%20%2F%20Java-02569B.svg" alt="Kotlin / Java" />
</p>

---

<table align="center">
  <tr>
    <th align="center" width="50%">JsXposed</th>
    <th align="center" width="50%">Release</th>
  </tr>
  <tr>
    <td align="center"><a href="https://jsxposed.org"><b>jsxposed.org</b></a></td>
    <td align="center"><a href="https://www.yuque.com/ababa-haoqq/hake3e/ts43ti2b0a0n52cw?#"><b>Release</b></a></td>
  </tr>
</table>

## 功能

[抓包专题使用说明](docs/capture.md) · 外部与本地标签、内置抓包工具的使用范围和记录保留方式

| 模块 | 说明 |
| --- | --- |
| VipHook / VipHook2 / VipHook3 | VIP 状态、加密数据、会员类型等 Hook 练习 |
| UpdateHook | 版本号校验与更新检测 |
| ScreenshotHook | 截屏检测 |
| 抓包检测 | 网络抓包识别 |
| 加密 hook | 加密参数处理练习 |
| HmacHook / Md5ShaHook | HMAC、MD5、SHA 摘要练习 |
| 通讯录测试 | 通讯录读取 |
| 定位测试 | 定位获取与地图 |
| 机器码识别功能测试 | 本机识别码、兑换码兑换 VIP、设备绑定演示 |

## 构建

需要 JDK 17+ 与 Android SDK（minSdk 24）。

```bash
./gradlew assembleDebug
```

签名凭证保存在本地 `local.properties`（已被 git 忽略，不会入库）；release 构建使用 `app/muxue.jks`（同样不入库）。

## 相关站点

| 站点 | 说明 |
| --- | --- |
| [jsxposed.org](https://jsxposed.org) | JsXposed 官网；应用右下角按钮可直接打开 |
| [Release](https://www.yuque.com/ababa-haoqq/hake3e/ts43ti2b0a0n52cw?#) | Release 下载与使用说明 |

## 许可证

本项目按 **GNU GPL v3.0** 分发（[LICENSE](LICENSE)）。
