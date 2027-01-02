# 优化（OPTIMIZATIONS）

本分类共 10 项配置。每个条目包含名称与配置键、说明、类型、默认值、参考选项和所属分类。

### 展示框优化(optItemFrame)

优化展示框与地图画的渲染和数据存储。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`优化（OPTIMIZATIONS）`

### 展示框优化-展示框边框可见性(26.1+)(optItemFrame-FrameVisibility)

展示框边框的可见性（26.1+）：永远可见、无物品时可见或永不可见。

- 类型：`选项`
- 默认值：`无物品时可见(平衡)`
- 参考选项：`永远可见(低性能)`，`无物品时可见(平衡)`，`永不可见(高性能)`
- 分类：`优化（OPTIMIZATIONS）`

### 告示牌文本优化(optSignText)

缓存告示牌文本状态，提升渲染性能。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`优化（OPTIMIZATIONS）`

### 朝向检测优化(optDirection)

加速方块朝向名称的查找。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`优化（OPTIMIZATIONS）`

### MiniHUD掉帧优化(optMiniHud)

异步更新 MiniHUD 的 HUD 行，减少卡顿。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`优化（OPTIMIZATIONS）`

### 计分板优化(optScoreBoard)

缓存计分板分数列表，提升渲染性能。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`优化（OPTIMIZATIONS）`

### 实体光照优化(optEntityLight)

使用固定实体光照值，提升渲染性能。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`优化（OPTIMIZATIONS）`

### 快速模型渲染(26.2+)(fastModelRender)

合并相同渲染类型的几何体，加快物品模型渲染（26.2+）。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`优化（OPTIMIZATIONS）`

### 多线程投影加载(1.21.5+)(asyncLitematicaLoad)

使用多线程异步加载投影，减少卡顿（1.21.5+）。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`优化（OPTIMIZATIONS）`

### 多线程投影加载线程数(asyncLitematicaLoadThreadAmount)

多线程投影加载使用的线程数，最大不超过逻辑处理器数量。

- 类型：`整数`
- 默认值：`2`
- 参考选项：`1` ~ `电脑逻辑处理器数量`
- 分类：`优化（OPTIMIZATIONS）`
