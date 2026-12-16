# 微信NewUI v1.3.8

- versionCode：`16`
- versionName：`1.3.8.release`
- Release tag：`16-1.3.8.release`
- APK：`wechat-glass-1.3.8.apk`
- 源码：`wechat-glass-1.3.8-source.zip`
- 作用域：仅 `com.tencent.mm`（微信）

## 1.3.8 变更

### 修复

- **输入框玻璃采集层壁纸不同步**：输入框的 `GlassFooterDrawable` 与
  `LiquidGlassPanel` 采集源从消息列表 `ScrollControlRecyclerView` 改为
  `ChattingContent`（壁纸 + 消息列表，不包含 footer，不递归）。顶栏胶囊本来就是
  这个采集源，现在输入框与顶栏一致。
- **壁纸缓存不刷新**：`sWallpaper` 不再只在为 `null` 时加载；改为按位图对象 /
  纯色值变化节流刷新（500ms 检查，未变化不复制），图片晚加载或聊天中途换背景时，
  输入框、气泡、面板都会同步到新壁纸。

## 1.3.7 变更

### 修复

- **聊天页手势条背景不透明**：删除 decor 底部那块不透明的 `navFiller`，聊天根
  `ChattingUILayout` / `ChattingContent` / 壁纸真正铺满到 2400px；输入栏按导航栏
  inset 上抬，不再和 gesture pill 重叠。壁纸聊天页现在能直接透出手势条背景。
- **聊天页整体反复横跳**：去掉每 250ms 重复 `setDecorFitsSystemWindows(false)` +
  `requestApplyInsets()` 的校准，改为仅在窗口尺寸变化时重设；`setPadding` 只在值
  真的变化时调用；scroll 高度只在窗口尺寸变化后修正一次，避免和微信自己的布局
  每 600ms 互相打架。
- **AOSP / Android 16+ 顶栏压进状态栏**：`installTopBarPreDraw()` 不再无条件把
  ActionBar 的 `translationY` 清零；改为按“状态栏高度 − bar 实际布局顶部”计算目标
  偏移，MIUI（bar 本身已让出状态栏）和 AOSP（bar 在 0，需要整体下移）都正确。
- **顶栏玻璃比图标低一个 bar 高度**：`updateTopGeometry()` 先同步顶栏偏移再计算
  chip 的 `minTopForStatus`，AOSP 上不再给 chip 多加一份状态栏高度。
- **低版本 API 崩溃兜底**：`EdgeForce` / `GlobalEdgeToEdge` 的
  `setDecorFitsSystemWindows()` 增加 API 30 判断；`BubbleDrawable` 的玻璃气泡在
  API 31 以下直接退回不透明气泡，不再每帧抛异常。

### 新增

- **GUI「去掉消息气泡描边」开关**：关闭玻璃气泡路径里那条 1.2dp `#9E9E9E`
  描边；通过现有 CONFIG 广播实时下发，无需重启微信。

### 兼容性说明

- Android 16/17 上系统强制 edge-to-edge、且状态栏 inset 的回报方式和旧版不同，
  顶栏偏移现在由运行时布局位置推导，不再写死状态栏高度。
- 三键导航 / 手势导航都按实际 `navigationBars` inset 处理；API 29 以下三键导航
  的系统栏本身不透明属于平台限制。

## 1.3.6 及更早

见 git 历史与各版本 Release note。
