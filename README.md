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
    <th align="center" width="50%">沐雪 AI</th>
    <th align="center" width="50%">JsXposed</th>
  </tr>
  <tr>
    <td align="center"><a href="https://muxueai.pro"><b>muxueai.pro</b></a></td>
    <td align="center"><a href="https://jsxposed.org"><b>jsxposed.org</b></a></td>
  </tr>
</table>

## 功能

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

## VIP 设备绑定演示

「练手 → 机器码识别功能测试」用一个完整流程演示 VIP 与设备的绑定原理：

1. 页面展示由设备信息生成的**本机识别码**
2. 右上角**菜单 → 卡密生成器**：自定义 VIP 时长，生成绑定本机识别码的兑换码
3. 回到测试页输入兑换码并兑换，渲染出 **VIP 到期日期**
4. 兑换码与设备识别码不匹配时提示失败——用于说明绑定关系

## 构建

需要 JDK 17+ 与 Android SDK（minSdk 24）。

```bash
./gradlew assembleDebug
```

签名凭证保存在本地 `local.properties`（已被 git 忽略，不会入库）；release 构建使用 `app/muxue.jks`（同样不入库）。

## Release

[点击查看 Release 与使用说明](https://www.yuque.com/ababa-haoqq/hake3e/ts43ti2b0a0n52cw?#)

## 相关站点

| 站点 | 说明 |
| --- | --- |
| [muxueai.pro](https://muxueai.pro) | 沐雪 AI 官网 |
| [jsxposed.org](https://jsxposed.org) | JsXposed 官网；应用右下角按钮可直接打开 |

## 许可证

本项目按 **GNU GPL v3.0** 分发（[LICENSE](LICENSE)）。
