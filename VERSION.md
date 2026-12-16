# 微信NewUI v1.3.9

- versionCode：`17`
- versionName：`1.3.9.release`
- Release tag：`17-1.3.9.release`
- APK：`wechat-glass-1.3.9.apk`
- 源码：`wechat-glass-1.3.9-source.zip`
- 作用域：仅 `com.tencent.mm`（微信）

## 1.3.9 变更

### 微信 8.0.81 适配

- **资源 id 整体偏移**：聊天页 ActionBar、标题、菜单、ChatFooter、输入框等 id 改为
  运行时按资源名解析（`Ui.wechatId`），同时保留 8.0.79 的旧数值回退。
- **存储入口变化**：`ConversationIndex` 先按对象结构验证 `o61.i9` 的新存储入口
  （`.r()` / `.s()` / 数据库字段），失败才回退 8.0.79 的 `l51.i9`；数据库原始查询
  自动选择新 `C(String, String[])` 或旧 `A(String, Object[])`。
- **首页会话列表改为 RecyclerView**：识别 `ConversationRecyclerView`，自建 M3 首页、
  顶栏背景和分组入口都可在新列表上挂载；旧 `ConversationListView` 路径保持。
- **顶栏搜索/更多入口**：不再依赖会重新洗牌的右侧按钮组 id，改为在 Toolbar 里按
  结构寻找两个可点击图片按钮；图标在首次布局后再复制，避免出现空胶囊。
- **聊天页右上角“更多”**：按 44dp 圆形胶囊并居中到原生按钮，修复按钮过长。
- **Blur 控制器包名变化**：`ll5.*`（8.0.79）/ `bp5.*`（8.0.81）按完整类结构探测，
  探测失败不会误用同名无关类。
- **EdgeToEdgeWrapperLayout**：改用公开的 `getStatusBarStrategy` /
  `setStatusBarStrategy(ALWAYS_HIDE)`，兼容旧版字段回退。
- **聊天输入框**：输入框高度改由 `EditText` 的 `minHeight/padding` 驱动，不再强制
  改内层容器高度；多行时保持胶囊圆角半径，玻璃覆盖层随输入栏尺寸同步更新。

### 1.3.8 修复

- 输入框玻璃采集源改为 `ChattingContent`（壁纸 + 消息列表）。
- 壁纸缓存按位图对象/纯色变化节流刷新。

### 1.3.7 修复

- 聊天页手势条透明、输入栏按导航 inset 上抬。
- 修复聊天页反复横跳、AOSP 顶栏压进状态栏、顶栏玻璃比图标低一个 bar 高度。
- GUI 新增“去掉消息气泡描边”。

### 已知问题

- 首次进入聊天时输入框内层染色与多行圆角仍在打磨。
- WeChat 8.0.81 首页原生列表的 RecyclerView 适配器过滤（非 M3 自建页模式）尚未重写。

## 1.3.6 及更早

见 git 历史与各版本 Release note。
