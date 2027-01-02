# 功能（FUNCTIONS）

本分类共 59 项配置。每个条目包含名称与配置键、说明、类型、默认值、参考选项和所属分类。

### 打开设置界面(openGui)

打开 ASA 设置界面的快捷键。

- 类型：`快捷键`
- 默认值：`Z,K`
- 参考选项：任意按键组合
- 分类：`功能（FUNCTIONS）`

### 检查更新(checkUpdates)

启动时检查模组更新。

- 类型：`布尔值`
- 默认值：`true`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 苦力怕预警器(creeperWarner)

附近有苦力怕时在动作栏提示并播放音效。

- 类型：`布尔值`
- 默认值：`true`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 苦力怕预警器范围(creeperWarner-Range)

苦力怕预警器的检测半径（以玩家为中心，0–64）。

- 类型：`浮点`
- 默认值：`8`
- 参考选项：`0` ~ `64`
- 分类：`功能（FUNCTIONS）`

### 剩余物品显示Overlay(remainItemOverlay)

显示主手物品、名称与剩余数量（含潜影盒）。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 剩余物品显示Overlay-Y偏移(remainItemOverlay-yOffset)

Overlay 的垂直偏移，单位：像素。

- 类型：`整数`
- 默认值：`0`
- 参考选项：任意整数
- 分类：`功能（FUNCTIONS）`

### 剩余物品显示Overlay-X偏移(remainItemOverlay-xOffset)

Overlay 的水平偏移，单位：像素。

- 类型：`整数`
- 默认值：`0`
- 参考选项：任意整数
- 分类：`功能（FUNCTIONS）`

### TAB菜单过滤器(tabFilter)

过滤 TAB 列表中的无用玩家和常驻假人。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 启用TAB菜单过滤器-白名单(enableTabFilterWhiteList)

只显示白名单中的玩家。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 启用TAB菜单过滤器-前缀(enableTabFilter-Prefix)

隐藏名称以指定前缀开头的玩家。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 触发假人杀戮光环(triggerFakeKillAura)

对附近符合当前模式的假人触发杀戮光环。

- 类型：`快捷键`
- 默认值：`未绑定`
- 参考选项：任意按键组合
- 分类：`功能（FUNCTIONS）`

### 假人杀戮光环范围(fakeKillAuraRange)

假人杀戮光环的检测半径（以玩家为中心，0–32）。

- 类型：`浮点`
- 默认值：`4`
- 参考选项：`0` ~ `32`
- 分类：`功能（FUNCTIONS）`

### 假人杀戮光环模式(fakeKillAuraMode)

假人识别模式：混合模式（延迟或前缀任一满足）、延迟模式或前缀模式。

- 类型：`选项`
- 默认值：`混合模式`
- 参考选项：`混合模式`，`延迟模式`，`前缀模式`
- 分类：`功能（FUNCTIONS）`

### 假人杀戮光环前缀(fakeKillAuraPrefix)

前缀模式下用于识别假人的名称前缀。

- 类型：`字符串`
- 默认值：`bot_`
- 参考选项：任意字符串
- 分类：`功能（FUNCTIONS）`

### 启用假人杀戮光环黑名单(enableFakeKillAuraBlackList)

启用后，黑名单中的假人不会被处理。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 启用假人杀戮光环白名单(enableKillAuraWhiteList)

启用后，只处理白名单中的假人。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 低生命值自动执行命令/发送聊天消息(lowHealthAutoSendMessageOrCmd)

生命值低于阈值时自动发送聊天消息或执行命令。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 生命值阈值(healthValve)

触发低生命值操作的生命值阈值（1–20）。

- 类型：`浮点`
- 默认值：`4`
- 参考选项：`1` ~ `20`
- 分类：`功能（FUNCTIONS）`

### 低生命值发送冷却(lowHealthSendCooldown)

两次自动发送消息或执行命令之间的冷却时间，单位：秒；0 为关闭冷却（0–3600）。

- 类型：`整数`
- 默认值：`50`
- 参考选项：`0` ~ `3600`
- 分类：`功能（FUNCTIONS）`

### 发送内容-消息(SendContent-Message)

低生命值时发送的聊天内容。

- 类型：`字符串`
- 默认值：`!s`
- 参考选项：任意字符串
- 分类：`功能（FUNCTIONS）`

### 发送内容-指令(SendContent-Command)

低生命值时执行的命令（无需 `/`）。

- 类型：`字符串`
- 默认值：`spectator`
- 参考选项：任意字符串
- 分类：`功能（FUNCTIONS）`

### 发送模式(SendContent-Mode)

低生命值通知的发送方式：发送聊天消息、发送命令或自动。

- 类型：`选项`
- 默认值：`自动`
- 参考选项：`发送聊天消息`，`发送命令`，`自动`
- 分类：`功能（FUNCTIONS）`

### 强制方块挖掘冷却(forceBlockMiningCoolDown)

强制遵循原版方块挖掘冷却规则。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 平坦挖掘(flatMining)

不潜行时禁止破坏脚下方块。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 随时可以断开连接(canAlwaysDisconnect)

在重新配置和连接界面保持断开连接按钮可用。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 启用自动垃圾清理(enableInventoryCleaner)

打开容器时自动清理垃圾物品。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 启用自动垃圾清理-切换模式(inventoryCleanerSwitchMode)

切换自动垃圾清理模式的快捷键。

- 类型：`快捷键`
- 默认值：`未绑定`
- 参考选项：任意按键组合
- 分类：`功能（FUNCTIONS）`

### 启用自动垃圾清理-清理模式(inventoryCleanerMode)

清理模式：丢出物品或转移至容器。

- 类型：`选项`
- 默认值：`丢出物品`
- 参考选项：`丢出物品`，`转移至容器`
- 分类：`功能（FUNCTIONS）`

### 启用自动垃圾清理-保存背包物品(inventoryCleaner-SaveInventoryItem)

将玩家背包中的物品保存到已启用的白名单或黑名单。

- 类型：`快捷键`
- 默认值：`未绑定`
- 参考选项：任意按键组合
- 分类：`功能（FUNCTIONS）`

### 启用自动垃圾清理-白名单(enbaleInventoryCleanerWhiteList)

只清理白名单中的物品。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 启用自动垃圾清理-黑名单(enbaleinventoryCleanerBlackList)

清理黑名单以外的物品。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 挂载Logger信息到MiniHUD(mountLoggerOnMinihud)

把 TAB 列表中的 Logger 行追加到 MiniHUD。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 启用挂载Logger信息到MiniHUD-白名单(enable-mountLoggerOnMinihudWhitelist)

只挂载包含白名单关键字的 TAB 行。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 启用挂载Logger信息到MiniHUD-黑名单(enable-mountLoggerOnMinihudBlacklist)

隐藏包含黑名单关键字的 TAB 行。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 可在游戏中打开多人游戏菜单(canOpenMutilPlayerScreenOnGaming)

在游戏中为暂停菜单增加多人游戏按钮。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 启用自定义方块碰撞箱(enableCustomBlockBlockShape)

将指定方块的碰撞箱改为完整方块。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 启用自定义方块碰撞箱白名单(enableCustomBlockBlockShapeWhiteList)

只对白名单中的方块应用自定义碰撞箱。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 启用自定义方块碰撞箱黑名单(enableCustomBlockBlockShapeBlackList)

黑名单中的方块保持原版碰撞箱。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 启用自定义方块交互碰撞箱(enableCustomBlockBlockInteractionShape)

将指定方块的交互碰撞箱改为完整方块。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 启用自定义方块交互碰撞箱-白名单(enableCustomBlockBlockInteractionShape-Whtelist)

只对白名单中的方块应用自定义交互碰撞箱。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 启用自定义方块交互碰撞箱-黑名单(enableCustomBlockBlockInteractionShape-Blacklist)

黑名单中的方块保持原版交互碰撞箱。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 启用自定义投影方块替换(enableCustomLitematicaBlockReplace)

放置投影时把方块替换为指定方块。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 启用自动盒子补货(enableAutoBlockRestrok)

从潜影盒补充手上的物品（需要开启 Tweakeroo 的自动补货）。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 自动盒子补货-末影箱取货支持(enableAutoBlockRestrokEnderChestSupport)

允许从末影箱中的潜影盒补充物品。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 启用自动盒子补货-白名单(enableAutoBlockRestrok-Whitelist)

只对白名单中的物品补货。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 启用自动盒子补货-黑名单(enableAutoBlockRestrok-blackList)

黑名单中的物品不补货。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 触发-潜影盒物品分离器(trigger-boxItemSplitter)

按下后保存主手物品并启用潜影盒物品分离器。  
自动打开玩家背包（不包括快捷栏）中的所有潜影盒，并丢出符合条件的物品。

- 类型：`快捷键`
- 默认值：`未绑定`
- 参考选项：任意按键组合
- 分类：`功能（FUNCTIONS）`

### 强制使用烟花火箭(forceUseFireWork)

右键时优先使用手持烟花火箭。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 右键告示牌执行命令(useSignRunCommand)

告示牌某行以 / 开头时，潜行右键告示牌会自动执行该命令。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 旁观假人TP菜单(spectatorTelePortMenu)

在旁观传送菜单中单独列出假人。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### TAB菜单过滤延迟为0的玩家(tapHideFake)

开启后 TAB 菜单将不会显示延迟为 0 的玩家。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 触发静默烟花(silentFirework)

按下指定快捷键后触发静默烟花。

- 类型：`快捷键`
- 默认值：`未绑定`
- 参考选项：任意按键组合
- 分类：`功能（FUNCTIONS）`

### 触发静默珍珠(silentEnderPearl)

按下指定快捷键后触发静默珍珠。

- 类型：`快捷键`
- 默认值：`未绑定`
- 参考选项：任意按键组合
- 分类：`功能（FUNCTIONS）`

### 触发静默物品拿取(triggerItemSilentTakeOut)

触发后自动将指定物品拿到快捷栏。

- 类型：`快捷键`
- 默认值：`未绑定`
- 参考选项：任意按键组合
- 分类：`功能（FUNCTIONS）`

### 静默物品拿取-物品ID(itemSilentTakeOutItem)

静默物品拿取使用的物品 ID。

- 类型：`字符串`
- 默认值：`minecraft:air`
- 参考选项：任意字符串
- 分类：`功能（FUNCTIONS）`

### 静默物品潜影盒补货支持(silentItemBoxRestrock)

允许静默物品（烟花、珍珠、自定义物品等）从潜影盒补货。

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### Servux 发包转换模式(servuxConvertMode)

Servux 协议转换模式：自动（握手探测）、直传（不转换）或新转旧（新版客户端连接旧版 Servux）。

- 类型：`选项`
- 默认值：`自动`
- 参考选项：`自动`，`直传`，`新转旧`
- 分类：`功能（FUNCTIONS）`

### 投影旧版不支持任务转指令(servuxLitematicaTaskToCmd)

转旧版 Servux 时，将旧版不支持的投影创造模式填充、替换、删除任务自动转为原版指令执行。

- 类型：`布尔值`
- 默认值：`true`
- 参考选项：`true`，`false`
- 分类：`功能（FUNCTIONS）`

### 更新投影 Servux 连接(servuxReconnectLitematica)

触发后让 Litematica 重新尝试连接服务端的 Servux。

- 类型：`选项`
- 默认值：`更新`
- 参考选项：`更新`
- 分类：`功能（FUNCTIONS）`
