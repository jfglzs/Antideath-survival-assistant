# 命令（COMMANDS）

本分类共 5 项配置。每个条目包含名称与配置键、说明、类型、默认值、参考选项和所属分类。

### /pm命令(commandPm)

启用 /pm 命令，支持批量操作假人。  
`/pm <前缀> <开始值> <结束值> <Action>`  
`/pm <开始值> <结束值> <Action>`  
`/pm <模式> <操作>（按范围操作假人）`

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`命令（COMMANDS）`

### /pm 命令批量操作范围(commandPmByRange)

按范围模式（BY_RANGE_PING / BY_RANGE_PREFIX）选择假人时的半径，单位：方块。

- 类型：`浮点`
- 默认值：`4`
- 参考选项：`1` ~ `64`
- 分类：`命令（COMMANDS）`

### /pm命令执行冷却(commandPmExecutionCooldown)

每执行一个 Action 后的等待时间，单位：毫秒。

- 类型：`整数`
- 默认值：`10`
- 参考选项：`1` ~ `1000`
- 分类：`命令（COMMANDS）`

### /pm命令默认前缀(commandPmPrefix)

省略前缀时 /pm 命令使用的假人名称前缀。

- 类型：`字符串`
- 默认值：`bot_`
- 参考选项：任意字符串
- 分类：`命令（COMMANDS）`

### 自动宝库命令 /autovault(commandAutoVault)

启用 /autovault 命令，自动生成假人并循环开启宝库。  
用法：  
`/autovault player <前缀> <开始值> <结束值> <方块X> <方块Y> <方块Z>`  
等效于：  
`/player _AntiDeath_ spawn at <方块X> <方块Y> <方块Z> facing <dir> <in>`  
`/autovault set <宝库X> <宝库Y> <宝库Z>`

- 类型：`布尔值`
- 默认值：`false`
- 参考选项：`true`，`false`
- 分类：`命令（COMMANDS）`
