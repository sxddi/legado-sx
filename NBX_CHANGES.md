# legado-Nbx 分支说明（与 master 的区别）

> 本分支是 `sxddi/legado-sx` 的个人自用增强分支。
> 项目血统：[gedoor/legado](https://github.com/gedoor/legado) → [Luoyacheng/legado（阅读 Sigma）](https://github.com/luoyacheng/legado) → [Jingshiro/legado](https://github.com/Jingshiro/legado) → **legado-Nbx（本分支）**。

## 与 master 的差异构成

相对 `master` 的代码差异包含两部分：

1. **上游 Jingshiro 分支的后续功能增强**（阅读记录 2.0、想法批注/Obsidian 导出、AI 助手、云备份、视频播放、主题管理、书名渐变遮罩、代码编辑器等，随较新的源码一并带入）；
2. **Nbx 自用改动**（本文重点，见下）。

## Nbx 自用改动清单

### 1. 同名书真正共存

- `books` 表的 `(name, author)` 由唯一索引改为普通索引，并新增 Room 迁移 `100 → 101`
  （原唯一索引配合 `@Insert(REPLACE)`，添加同名同作者书会**静默删掉书架上已有的那本**）；
- 书架、书架管理、阅读页、漫画页等所有进入书籍详情页的入口统一补传 `bookUrl`，
  详情页 / 目录 / 正文 / 导出四者严格指向同一本书，同名本地书与多书源在线书互不顶替；
- 搜索页、发现页的「已在书架」标记改为按 `bookUrl` 或「来源 + 书名 + 作者」判断，仅同名不再误标；
- 从阅读页返回详情页时按当前 `bookUrl` 刷新，不再按书名重新匹配。

### 2. 导出 TXT 增强

- 书籍详情页导出 TXT 改为弹窗确认，两个选项：
  - **直接导出**：只写已缓存章节，不联网；
  - **缓存再导出**：先并发 3 章补齐缺失章节（降低封号风险）再导出；
- 未缓存章节、本地书内容读取失败的章节**直接跳过**，导出文件里不再出现 `null` 占位
  和「获取本地书籍内容失败 …」这类错误文本；
- UTF-8 导出时写入 BOM：修复 ES 文件管理器等工具按 GB18030 猜测编码导致的整篇乱码；
- 本地书籍导出前弹确认框（提示将写入全部本地内容）；目录为空时提示先刷新目录。

### 3. 阅读菜单日/夜切换按钮

按钮文字随当前状态切换显示「夜间模式 / 日间模式」（此前是写死的「深色模式」）。

### 4. 启动图标

更换为深蓝底 + 手绘书本图案（与媒体卡片封面同款），适配 Android 8+ 自适应图标，
系统媒体播放卡片右下角的 App 角标与封面观感统一。

### 5. 其他

- 关于页署名改为「阅读 · Nbx自用版」，附自用声明；
- 本次新增的界面文案仅保留中文，不新增其他语言条目；
- Room schema `76~101.json` 全量入库，保证数据库迁移可校验。

## 构建与签名

```bash
# JDK 17
./gradlew :app:assembleAppRelease -x lint
```

- `versionName` 由构建时间生成（格式 `3.yy.MMddHH`，如 `3.26.112212`），versionCode 为其去掉小数点；
- 仓库**不含签名文件**（`.gitignore` 已排除 `*.jks` / `keystore.properties`）；
  自行签名请配置 `RELEASE_STORE_FILE` / `RELEASE_KEY_ALIAS` / `RELEASE_STORE_PASSWORD` / `RELEASE_KEY_PASSWORD`
  或使用 debug 变体构建；
- `.github/workflows/build_and_release.yml` 继承上游 CI 配置。

## 预构建 APK

`apk/legado-Nbx-3.26.112212.apk`（版本 `3.26.112212`）为本分支当前已构建产物，
包名 `io.legado.app.release`。仅供自用备份与安装，请勿分发。
