# AutoJs6-Plugin-R8-Compiler 开发路线图

> 本项目已于 2026-12 停止维护, 以下未勾选的条目没有实施.

更新日期: 2026-08-27

本路线图按 "阶段 (Gate)" 推进: 每个条目都应当可勾选, 可落地, 并给出可核验的完成定义.
G1 至 G8 为已完成的历史阶段, 其详细英文证据边界见 `docs/` 目录与 Git 历史
(旧版 ROADMAP 全文保留在提交 `277ce8a` 之前的历史中); 已冻结的 Gate 报告不会被重写,
后续能力只通过新的 Gate 增量闭环.

******

## 已完成阶段 (G1 ~ G8)

### G1: 独立契约 AAR (2026-08-14)

- [x] 冻结独立命名空间, 发现 action, 引擎标识, wire 格式, AIDL 描述符与 Java 可见 JVM ABI.
- [x] 校验有界规范化输入/产物包, 有序身份与 SHA-256 绑定; 危险规则指令 fail-closed.
- [x] 以 append-only 方式发布不可变的本地 `0.1.0` AAR 分发 (protocol-wire-api 与 r8-compiler-api), 并证明脱离源码工程的独立消费者可以编译通过.

### G2: 提供者实现 (2026-08-24)

- [x] 添加独立标识的应用与隔离的 `R8CompilerService` (进程 `:r8`, 权限 `org.autojs.permission.PLUGIN`).
- [x] 实现有界 R8 执行 (固定 8.13.17, FULL_RELEASE, 无 D8/dx 路径) 与五产物原子发布.
- [x] JVM 层验证 Binder/PFD 所有权, 取消, 超时, 恶意输入与工作区恢复 (6 套件 / 42 测试).

### G3: 宿主集成 (2026-08-25)

- [x] 宿主 (AutoJs6) 添加默认关闭的开发者选项精确组件选择器, 绑定签名与协议 1.0 协商.
- [x] 落地 `runtime.loadJarWithR8(...)` 三重载 (keep 规则必填; 可选有序 classpath 与 consumer 规则); `runtime.loadJar(...)` 等原有入口不受影响.
- [x] 证明调度后任何失败都保持 R8 终态, 绝不回退 D8/dx; R8 缓存域 (`autojs6:r8-compiler:v1`) 与 DEX 语义缓存完全隔离.

### G4: 兼容性语料 (2026-08-24)

- [x] 26 格 Java/Kotlin x minApi 24-36 真实 R8 语料: 反射, 动态类名, JNI 描述符, 序列化, 脚本 API 与移除诱饵逐项验证; 宿主 8 项 Rhino/runtime 路由测试同步通过.

### G5: 本地签名发布 (2026-08-25)

- [x] 建立 append-only 本地发布目录 (`releases/provider/0.1.0-provider-dev/local.N/`), 双离线快照可复现构建, 独立签名字节级一致 (v2/v3, 单一授权证书).
- [x] `local.1` 至 `local.4` 逐代次修复: PowerShell 发布环境依赖, API 24-28 core-library desugaring, Sony procfs 限制 (改用零字节 `Os.read`/`Os.write` 探针).

### G6: 设备验收 (2026-08-25)

- [x] 授权跨 APK Binder/PFD 设备验收: 真机 (API 28 arm64) 与两台 AVD (API 25/28), 快乐路径 + 生命周期 + 进程死亡共 9/9 用例, 9 份结构化回执全部验证.

### G7: ART, JNI 与 Retrace 闭环 (2026-08-25)

- [x] 以字节校验的内置 Android 36 平台库替换设备 boot classpath 作为编译库, 发布 append-only `local.5` 代次.
- [x] 在 API 25/28/37 ART (含 16 KiB 页大小 AVD) 上执行优化产物, 验证 arm64/x86/x86_64 JNI 真实调用.
- [x] 校验 mapping 哈希后, 用字节固定的 R8 8.13.17 Retrace 从混淆堆栈还原原始类, 方法与源码行.

### G8: 隐私规范化的私有远程发布 (2026-08-25)

- [x] 首次推送前将全部提交作者/提交者身份规范化为 GitHub noreply 身份 (消息, 日期, 拓扑与树保持不变).
- [x] 创建并验证 Private 仓库后推送规范化历史与注解标签 `v0.1.0-provider-dev-private.1`.
- [x] 以非草稿 Private prerelease 发布 `local.5` 的 5 项资产 (签名 APK, 两个契约 AAR, 清单, SHA256SUMS), 全部重新下载并逐字节校验; `publicPublished` 保持 `false`.

### 历史证据锚点

| Gate | 最终 invocation | Gate 报告 SHA-256 |
|---|---|---|
| G2 v2 | `e8d210c8-0022-47be-9846-4a17b11c6e52` | `c7913af510bc24ab2a24c989886722f351e4d72f307f7fc0bff4aba6e296bfae` |
| G3 v4 | `49f8c6cb-e547-4fea-9bc1-c53be48fff75` | `b4c8e257e31c151fd069cac26a3d33470ec8f4dfacc6d7760b163b542f57b53a` |
| G4 v1 | `0c7b701f-918d-4b45-9da4-e731b27cfe63` | `879d4682bdf485e71bd883308d5a59eebaeb393b93973f131cbd14cbdf9214f1` |
| G5 v1 | `a85ba7ca-0177-4575-8f20-c6d35d58e1ea` | `994a9ba471e94aef78423a4bb313dea2be84a4a77c7b731665e1cfd28ab0826f` |
| G6 v1 | `1d978a79-4d08-41d8-a443-0115fb91cb59` | `24fc3e2b09182859e4405ab1d125efd2fefdced843f0f89bc106c70e60e32970` |
| G7 发布 | `2efce169-b337-47e5-8814-b2aa152232a4` | `fe3df1fdce2b6ff675b41cad8d2da4720a6554da86230f11d1440f1d5f66953d` |
| G7 运行时 | `36e7e2ff-b734-4034-96ab-cce5a0a037f5` | `263a80a840b93d73de31e727ce9a76a824e44f326f3ae99b22a6f64850a466ff` |
| G8 v1 | `ab010b7d-800f-43d9-acc9-27efb087efa2` | `ead4d551ae7eb13e319bc5ffed3639edc1ab96c6a85b9088ed7ca070f0a3e000` |
| G10 设备 Retrace | `4079ecc3-6039-44be-ae46-4abbc76bb801` | `ad2b94493dfaa091ccd4476caa3a1832b436d78eafb4fb5e8012a8d189bdba31` |

G1 的不可变报告为 `CONTRACT_AAR_ONLY` (隐私规范化后对应提交 `2ce4d296a69fc78ff373a39630a1b3796bae9fe7`);
两个契约 AAR 的 SHA-256 分别为 `1d97a5b44b2c20e85aa12b263fca604a32d6d89275d47a19076861cd20c29a36` (protocol-wire-api)
与 `e9df49b7e49992615a15bc0af2372a4525f02b4a2a915a560ddab3128bb2f066` (r8-compiler-api).
各阶段完整边界描述见 `docs/contract-boundary.md`, `docs/r8-compatibility-corpus-v1.md`,
`docs/local-release-v1.md`, `docs/device-acceptance-v1.md`, `docs/art-jni-retrace-acceptance-v1.md`
与 `docs/private-remote-release-v1.md`.

******

## G9: 公开发布

目标: 将当前 Private 仓库与 prerelease 转为可公开获取的正式发布. G8 明确约定可见性转换是独立的未来 Gate, 转换前必须完成完整复审.

- [ ] 公开前复审: 重新审计完整 Git 对象库, 默认分支, 全部标签, Release 资产, Actions 历史/日志, 跟踪路径与密钥/隐私扫描结果; 复审报告存入 `docs/` 并绑定被审计的提交与资产哈希.
  - 基线只读审计已完成并记录于 `docs/public-readiness-audit-v1.md` (2026-08-27): 未发现可行动 secret/隐私泄露, 但本地领先远端 2 个提交且 Release `prerelease` 元数据与冻结声明漂移, 因此 `readyForVisibilityChange=false`; G10 完成并形成最终远端候选后必须全量重跑, 本项暂不勾选.
- [ ] 仓库可见性 Private 到 Public 切换, 切换后独立验证 API 返回的可见性状态, 并同步更新 `docs/identity-reservation.json` 中 `publication` 与 `claims` 字段.
  - 2026-12-03: 仓库已是公开状态 (GitHub API `visibility` 为 `PUBLIC`); `docs/identity-reservation.json` 没有同步, 本项保持未勾选.
- [ ] 发布首个公开版本 (非 prerelease): 包含签名 APK, 两个契约 AAR, 发布清单与 SHA256SUMS; 发布后从公网独立重新下载并校验全部资产字节与哈希.
- [ ] 确认包含 `runtime.loadJarWithR8()` 集成的 AutoJs6 公开版本可用, 并在 README (`paired_host_build`) 中记录经验证的最低宿主 build.
- [x] README 头部追加 GitHub 徽章 (Release / Issues / License), 并在 AutoJs6-Official-Plugins-Index 注册本插件条目. (2026-12-03 补记: 徽章在 `.readme/template_readme.md` 头部; 官方索引 `official-repositories.json` 已收录 `AutoJs6-Plugin-R8-Compiler`, 当前登记版本 0.3.0-provider-dev, versionCode 51.)

## G10: Retrace 能力开放

目标: 把当前仅作溯源的 `RETRACE_METADATA` 与缓存 mapping 变成用户可用的堆栈还原能力. 协议 1.0 有意不含 retrace RPC, 本阶段以协议 1.1 增量扩展实现.

- [x] 契约设计: 在 `docs/` 起草协议 1.1 retrace 契约 (请求/响应 wire 格式, mapping 溯源绑定, 预算上限与错误码), 保持无路径与 fail-closed 语义; 契约通过评审后按 G1 同等标准冻结.
  - 2026-08-27: `docs/retrace-protocol-v1.1.md` 与 0.2.0 分发清单已冻结协议 1.1 的 append-only Binder 事务 4/5、typed wire、预算和错误码；冻结 AAR SHA-256 为 `ea1416913db1a93328c2fc8017f36a790e9e2ca04b8ad1c234d763da2d367424`，Java-visible ABI SHA-256 为 `474a3c71d44b6203f4a84c8dad840923d49c8074f356036653bf1dd6e8b60ada`，双 clean build、ABI/golden 与 detached Java 17 consumer 验证通过 (`160511c`).
- [x] 提供者实现 retrace RPC: 接收混淆堆栈文本与 mapping 标识, 校验 mapping 哈希后调用内置 R8 retrace 还原, 输出还原堆栈; 新增对应 JVM 测试套件.
  - 2026-08-27: 提供者已实现真实 R8 Retrace、mapping SHA-256 绑定、进程级 compile/retrace 互斥、空白与预算校验及 typed failure；API 24/25 使用不依赖命名正则组的兼容解析器并继续调用 R8 通用 Retrace 引擎，API 26+ 保留 `RetraceCommand`；`testDebugUnitTest` 共 56 项通过，API 25 直接设备测试、`lintDebug`、Debug/Release 构建通过 (`160511c`, `09027ee`).
- [x] 宿主脚本入口 (例如 `runtime.retraceR8Stack(...)`): 未选择提供者时 fail-closed; 联动文档站, TypeScript 声明与 Offline Docs 同步.
  - 2026-08-27: AutoJs6 已提供 `runtime.retraceR8Stack(...)`、协商/传输/清理与 fail-closed 路由 (`dafddc732`, `f18c2748d`)；DTS (`58ec3fc`)、Ace LSP (`aabd683`)、在线文档 (`3a61ea5`) 与 Offline Docs (`bfa4489`) 已同步并分别通过生成器、类型、语义诊断、lint/构建或离线 APK 验证.
- [x] 产物导出: 为 `loadJarWithR8` 提供可选的 mapping/seeds/usage 导出能力 (导出目录参数或专用 API), 落盘前重新哈希校验, 不破坏现有缓存语义.
  - 2026-08-27: `loadJarWithR8` 已增加可选导出目录重载，仅导出 mapping/seeds/usage/retrace-metadata，不导出 DEX；所有文件在暂存后重新哈希，API 26+ 以同父目录原子 NIO 改名提交，API 24/25 以检查结果的同父目录 `File.renameTo` 提交；干净 worktree 中宿主完整 R8 JVM 测试集 68/68 通过，冻结源码哈希在校验前规范化 CRLF/CR 为 LF，冻结 AAR 仍按原始字节校验 (`dafddc732`, `f18c2748d`, `86101b2e0`, `ea37eef8c`).
- [x] 端到端验证: 复用 G7 的堆栈样本与设备矩阵 (API 25/28/37), 通过脚本入口完成一次真实混淆崩溃的还原并留存回执.
  - 2026-08-27: 经明确设备授权，三台 AVD (API 25 x86、API 28 x86_64、API 37 x86_64 16 KiB) 以同一新 invocation 完成跨 APK 新编译、ART 真实崩溃、生产 Rhino `runtime.retraceR8Stack(...)`、原始类/方法/源码行恢复、四报告导出及篡改 mapping fail-closed 拒绝，3/3 正向与 3/3 负向均通过且无 fallback/DEX 导出；固定报告为 `build/reports/r42-g10/device-retrace-gate.json`，invocation `4079ecc3-6039-44be-ae46-4abbc76bb801`，SHA-256 `ad2b94493dfaa091ccd4476caa3a1832b436d78eafb4fb5e8012a8d189bdba31` (`0f979615b`, `86101b2e0`, `09027ee`). 设备矩阵同时暴露并固化修复了 mapping 格式版本 `2.2`、API 24/25 导出及 R8 命名正则组 API 26 边界；提供者 56 项 JVM 测试、API 25 直接设备回归、lint 与 Debug/Release 构建均通过. G9 可见性转换仍保持未执行.

## G11: 文档与用户体验

目标: 让普通用户无需阅读协议文档即可理解, 安装与使用插件.

- [x] 参照 DEX Compiler 插件建立 Python 多语言文档管线: `.readme/` 与 `.changelog/` JSON 源 + `.python/generate_markdown.py`, 生成 10 种语言的 README 与 CHANGELOG (含仓库根目录 README.md / CHANGELOG.md). (2026-08-27)
- [x] 重写面向用户的 README (简介, 工作原理, 与 DEX 插件的关系, 安装指南, FAQ, 能力边界, 技术参考) 与按发布代次组织的 CHANGELOG. (2026-08-27)
- [x] 文档一致性自检: `python .python/generate_markdown.py --check` 以只读方式按 UTF-8 字节核对全部 26 个生成文件, 缺失或漂移即非零退出; 已完成正向与临时漂移负向验证. (2026-08-27)
- [x] keep 规则入门指南: 新增英文与简体中文实用指南, 覆盖 `Packages`/反射访问, JNI 方法与描述符类型, Java 序列化, 公共 API 面, 协议 1.0 白名单及排障收窄流程, 并从 10 种语言 README 链接. (2026-08-27)
- [x] 应用内说明: 新增只读启动器界面, 展示插件/R8 版本、服务组件可用状态与内置本地化更新日志; 完成英语、简繁中文、法语、西班牙语、日语、韩语、俄语与阿拉伯语共 10 种界面语言, 且明确 provider 仍须在 AutoJs6 开发者选项中启用. (2026-08-27)

## G12: 引擎升级与兼容性维护

> 本项目已于 2026-12 停止维护, 以下内容没有实施.

目标: 在不破坏已冻结契约与缓存语义的前提下, 持续跟进编译器与 Android 平台演进.

- [ ] R8 升级 Gate: 评估并升级固定 R8 版本 (当前 8.13.17); 升级必须重跑全部 JVM 套件与 26 格兼容语料, 产出新的 Gate 报告与新的发布代次后方可发布.
- [ ] 平台演进评估: 跟踪协议 capability 的 minApi/编译库上限 (当前 24-36 与 Android 36 平台库), 评估 API 37+ 支持与新版内置平台库的字节固定方案.
- [ ] 性能基准: 参照 DEX 插件 R5.2 基准方案, 建立大/中/小语料的冷/热编译耗时与峰值内存基线, 明确数字化晋级门槛并记录在 `docs/`.
- [ ] 并行度与内存调优: 在基准之上评估 R8 工作线程与内存上限配置, 要求输出产物与缓存语义保持不变.
- [ ] 依赖 pin 巡检: 定期核对 `desugar_jdk_libs_nio` (当前 2.1.5) 与 Android 平台库 pin 的可用更新; 任何升级都需重跑 API 24-28 低版本设备验收.

******

## 维护原则

- `releases/` 目录保持 append-only: 任何代次只能新增, 不得覆盖或删除; 已冻结的 Gate 报告与历史证据不重写.
- 协议兼容性: 1.x 内只做增量扩展 (如 G10 的 retrace); 破坏性变更需要新的主版本与新的冻结契约分发.
- 文档唯一可编辑源为 `.readme/` 与 `.changelog/` 下的 JSON 与模板; 生成的 Markdown 不手改.
- 每个新 Gate 沿用既有模式: 失效优先 (fail-closed), 报告绑定 invocation 与 SHA-256, 先负向验证再正向闭环.
