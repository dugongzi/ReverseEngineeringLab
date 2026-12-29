# Git 工作流规范

本文件约定 **逆向靶场 PRO**（`com.wanfengyyds.muxue`）项目的分支策略、提交规范、版本管理与 APK 打包发布流程。

---

## 1. 分支模型

| 分支 | 用途 | 说明 |
| --- | --- | --- |
| `master` | 主干 / 发布分支 | 始终保持可构建、可发布；受保护，禁止直接强推 |
| `feature/<name>` | 功能开发 | 从 `master` 切出，完成后合并回 `master` |
| `fix/<name>` | 缺陷修复 | 从 `master` 切出，修复后合并回 `master` |
| `docs/<name>` | 文档修改 | 仅改 README、说明等非代码文件 |

> 小改动可直接在 `master` 上完成；涉及多处改动或实验性功能请走特性分支。

```bash
# 新建特性分支
git checkout master
git pull origin master
git checkout -b feature/vip-binding

# 完成后合并回主干
git checkout master
git pull origin master
git merge --no-ff feature/vip-binding
git push origin master
```

---

## 2. 提交信息规范（Conventional Commits）

格式：`<type>(<scope>): <subject>`

- **type**（必填）：
  - `feat`：新增功能
  - `fix`：缺陷修复
  - `docs`：仅文档变更
  - `style`：代码格式（不影响逻辑）
  - `refactor`：重构（不改功能）
  - `perf`：性能优化
  - `test`：测试相关
  - `build`：构建 / 依赖 / 打包配置
  - `chore`：杂项（忽略文件、配置等）
- **scope**（可选）：如模块名 `vip`、`gps`、`build`。
- **subject**：中文描述，简洁明了，动词开头，不加句号。

示例：

```
feat(vip): 新增 VIP 设备绑定演示
fix(gps): 修复定位权限申请崩溃
build: 升级 AGP 至 8.8.2
docs: README 顶部改为 JsXposed / Release 入口
```

---

## 3. 日常开发流程

```bash
git checkout master
git pull origin master          # 同步最新代码
git checkout -b feature/xxx     # 切出特性分支（可选）

# ... 编码、自测、构建通过后 ...

git add <具体文件>              # 按需精确添加，避免误提交
git commit -m "feat(scope): 说明"
git push origin feature/xxx

# 回到主干合并（或提交 PR 合并）
git checkout master
git merge --no-ff feature/xxx
git push origin master
```

约定：

- 提交前确保 `./gradlew assembleDebug` 通过。
- **不要提交** `local.properties`、签名文件 `*.jks`、`build/` 等敏感/产物文件（见第 5 节）。
- 一次提交只做一件事，保持提交粒度清晰、可回滚。

---

## 4. 版本管理

版本号在 `app/build.gradle.kts` 的 `releaseName` 中维护。主版本可多位，次版本和修订号各占一位。构建时去掉小数点生成 `versionCode`，微验后台使用相同的数字版本码。

| 版本名 | 版本码 |
|---|---|
| 10.0.1 | 1001 |
| 10.0.9 | 1009 |
| 10.1.0 | 1010 |
| 11.0.0 | 1100 |

发布前务必更新 `releaseName`，确认生成的版本码递增，并同步更新 `README.md` / Release 说明。

---

## 5. 敏感文件与忽略规则

以下文件**禁止入库**（已在 `.gitignore` 中声明）：

| 文件 | 原因 |
| --- | --- |
| `local.properties` | 含本地 SDK 路径与签名密码 |
| `app/muxue.jks` | 发布签名密钥库 |
| `/build`、`/app/release/` | 构建产物 |
| `.gradle`、`.idea/*`、`*.iml` | 本地环境 / IDE 配置 |

签名凭证通过 `local.properties` 读取（不入库）：

```properties
keystore.file=app/muxue.jks
keystore.alias=muxue
keystore.password=****
keystore.keyPassword=****
```

---

## 6. 打包 APK

### 6.1 Debug（调试包，无需签名）

```bash
./gradlew assembleDebug
# 产物：app/build/outputs/apk/debug/app-debug.apk
```

### 6.2 Release（发布包，使用 app/muxue.jks 签名）

需先准备好 `local.properties`（含 `keystore.*`）与 `app/muxue.jks`：

```bash
./gradlew assembleRelease
# 产物：app/build/outputs/apk/release/app-release.apk
```

Windows PowerShell 下使用批处理脚本：

```powershell
.\gradlew.bat assembleRelease
```

清理后重新构建：

```bash
./gradlew clean assembleRelease
```

---

## 7. 发布检查清单（Release Checklist）

- [ ] `versionCode` 已递增、`versionName` 已更新
- [ ] `./gradlew assembleRelease` 构建成功、无报错
- [ ] `app-release.apk` 已签名并可正常安装运行
- [ ] 代码已提交并推送（`git status` 干净）
- [ ] 更新 README / Release 说明
