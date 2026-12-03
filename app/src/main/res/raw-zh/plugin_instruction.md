R8 Compiler 为 AutoJs6 的 `runtime.loadJarWithR8()` 编译 JAR: 在独立进程中使用 R8 8.13.17, 以完整的 release 配置 (移除未使用的代码, 优化与混淆) 把 JAR 编译为 DEX. 本插件没有界面, 只服务这一个方法; `runtime.loadJar()` 不经过本插件.

### 开始使用

1. 确认 AutoJs6 插件中心里本插件已启用.
2. 在 AutoJs6 中打开 "开发者选项": 位于设置页的 "开发者" 分类, 也可以长按 "关于应用与开发者" 页面的应用图标进入.
3. 点按 "显式 full-release R8 provider", 选择本插件对应的一项 (以 `io.github.supermonster003.autojs6.plugin.r8compiler` 开头) 并确认.
4. 准备好 JAR 与 keep 规则文件, 在脚本中调用 `runtime.loadJarWithR8()`, 示例见下文.

### 主要功能

- **完整 release 编译**: 移除未使用的代码, 优化字节码并混淆名称, 产物更小, 也更难逆向.
- **不会静默回退**: 编译失败时直接报错, 不会改用普通的 D8 编译; 只要加载成功, 产物就一定经过完整的 R8 处理.
- **报告导出**: 可以把 mapping, seeds, usage 等报告导出到指定目录, 用于日后还原混淆后的异常堆栈.
- **独立进程**: 编译在本插件自己的进程中运行, 出错不影响 AutoJs6.
- **结果缓存**: 编译结果经 AutoJs6 校验后缓存, 再次加载相同的输入时不再编译.

### 在脚本中使用

调用时必须提供 keep 规则, 指明哪些类与成员保留原名. 加载后即可按原名导入被保留的类:

```js
runtime.loadJarWithR8(
    "./libs/example.jar",
    ["./rules/example-keep.pro"],
);

importClass(example.EntryPoint);
console.log(EntryPoint.run());
```

keep 规则使用 ProGuard 语法, 例如保留 `example` 包中所有公开类与公开成员:

```
-keep public class example.** {
    public *;
}
```

- 需要导出报告时, 在最后一个参数传入一个尚不存在的目录, 例如 `runtime.loadJarWithR8(jar, rules, "./r8-report")`; 完成后该目录中有 `mapping.txt`, `seeds.txt`, `usage.txt` 与 `retrace-metadata.bin`.
- JAR 引用了不在其中的类 (例如某些 API 的存根) 时, 用第三个参数传入编译期 classpath 数组; 这些 JAR 只用于编译, 不会被加载.
- 规则文件须为 UTF-8 文本; 含 `-include`, 文件输入输出或打印类指令 (例如 `-printmapping`) 的规则会被拒绝.
- 同一时间只进行一个编译, 单次编译默认最长 120 秒.

### 运行要求

- Android 7.0 或更高版本, AutoJs6 6.8.0 或更高版本.
- AutoJs6 与本插件须使用相同的签名; 签名不同时, 选择列表中不会出现本插件.
- 本插件不需要网络与存储权限.

### 常见问题

**调用 `runtime.loadJarWithR8()` 直接失败**

本插件默认不生效, 需要先在开发者选项的 "显式 full-release R8 provider" 中选择本插件. 已选择时, 异常信息会说明是规则, 编译还是校验出了问题.

**加载后找不到类或方法**

没有被 keep 规则保留的类与成员会被移除或改名. 请在规则中保留脚本要使用的类与成员, 然后重新加载.

**停用本插件的方法**

在 "显式 full-release R8 provider" 中选择 "关闭 (runtime.loadJarWithR8 将直接失败)" 并确认. 此后 `runtime.loadJarWithR8()` 直接失败, 其他脚本不受影响.

**编译失败时改用普通编译**

本插件不会自动回退. 需要时在脚本中捕获异常, 再调用 `runtime.loadJar()`.

各个重载的完整说明见 [AutoJs6 文档 > 运行时 (Runtime)](https://supermonster003.github.io/AutoJs6-Documentation/#/runtime), 规则写法见 [keep 规则实用指南](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/docs/keep-rules-guide-zh-Hans.md), 其他信息见 [项目主页](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler).
