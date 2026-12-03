<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p><img src="https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="R8 Compiler icon" width="128" /></p>
  <p>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/releases"><img alt="Release" src="https://img.shields.io/github/v/release/SuperMonster003/AutoJs6-Plugin-R8-Compiler?label=Release" /></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/issues"><img alt="Issues" src="https://img.shields.io/github/issues/SuperMonster003/AutoJs6-Plugin-R8-Compiler?label=Issues" /></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/LICENSE"><img alt="License" src="https://img.shields.io/github/license/SuperMonster003/AutoJs6-Plugin-R8-Compiler?label=License" /></a>
  </p>

  <p>AutoJs6 獨立 R8 編譯外掛. 在隔離程序中以完整 release 配置 (shrink + optimize + obfuscate) 將腳本 JAR 編譯為 DEX</p>

  <p><sub>原始碼與安裝包已在 GitHub 公開發布</sub></p>
</div>

******

### 語言

******

目前 README.md 支援以下語言:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/.readme/README-zh-Hant-HK.md)
- 繁體中文 (台灣) [zh-Hant-TW] # 目前
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/.readme/README-en.md)
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/.readme/README-ja.md)
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/.readme/README-ru.md)
- [العربية [ar]](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/.readme/README-ar.md)

******

### 簡介

******

AutoJs6 的腳本可以透過 `runtime.loadJar()` 載入 JAR 並呼叫其中的 Java 類別. 這條預設路徑使用 D8 完成 JAR 到 DEX 的純編譯, 不做壓縮與混淆. 當你希望產物經過完整的 release 處理, 即移除未使用程式碼 (shrinking), 位元組碼最佳化 (optimization) 與識別字混淆 (obfuscation), 就需要 R8.

本外掛是一個獨立安裝的應用程式, 在自己的隔離程序中執行固定版本的 Google R8 編譯器, 為 AutoJs6 提供顯式的完整 release 編譯服務. 腳本透過專門的 `runtime.loadJarWithR8()` 入口發起編譯並必須同時提供 keep 規則; AutoJs6 取回 DEX 與 mapping 等五件產物後逐一核驗, 快取, 並只載入驗證過的 DEX.

與內建編譯路徑最大的不同在於: R8 入口是顯式且無回退的. 編譯失敗時不會悄悄改用 D8/dx, 而是把錯誤如實拋給腳本. 這保證了一條簡單的語義: 只要載入成功, 產物必然經過完整 R8 處理.

適合使用本外掛的情況: 需要縮減 JAR 產物體積或對其混淆; 需要 mapping 檔案用於日後還原混淆堆疊; 或希望編譯語義完全確定 (要麼完整 R8, 要麼明確失敗).

******

### 運作原理

******

啟用外掛後, 一次 `runtime.loadJarWithR8()` 呼叫大致經歷以下步驟:

```text
1. script     calls runtime.loadJarWithR8(program, keepRules[, classpath[, consumerRules, ordinals]])
2. AutoJs6    snapshots program, classpath and rule files into one canonical path-free input bundle
3. plugin     re-verifies the bundle, then runs pinned R8 (full release profile) in its private ":r8" process
4. plugin     streams back one bundle with five artifacts: DEX ZIP, mapping, seeds, usage, retrace metadata
5. AutoJs6    re-validates every artifact, commits an R8-only cache generation, and loads the verified DEX ZIP
*  no fallback: any failure terminates the call as an R8 error; D8/dx is never used silently
```

外掛只負責第 3 和第 4 步, 即 "編譯" 本身; 輸入的快照與固定, 產物的核驗, 快取與最終載入始終由 AutoJs6 完成. 雙方透過 Binder 只傳遞檔案描述元, 線上資料不含任何檔案路徑, 外掛不會讀取腳本目錄. 編譯結果按輸入內容與編譯參數快取在獨立的 R8 快取域中, 相同輸入的重複載入會直接命中快取; 快取資料一旦損壞會被自動清除並重新編譯, 每個從快取開啟的產物都會重新雜湊核驗.

******

### 功能特性

******

- 完整 release 編譯: shrinking (移除未使用程式碼), optimization (位元組碼最佳化) 與 obfuscation (識別字混淆) 始終全部啟用, 由固定版本 R8 8.13.17 完成.
- 顯式語義, 無靜默回退: 只有 `runtime.loadJarWithR8()` 會使用本外掛; 任何失敗都以 R8 錯誤結束, 絕不悄悄改用 D8/dx. `runtime.loadJar()` 與 `runtime.loadJarWithClasspath()` 的行為完全不變.
- 五件產物一次回傳: DEX ZIP, mapping (混淆映射), seeds (被保留項清單), usage (被移除項清單) 與 retrace 中繼資料, 全部逐項綁定 SHA-256 並由主程式獨立複驗.
- 編譯執行於外掛自己的 `:r8` 獨立程序與私人工作區中, 與 AutoJs6 相互隔離; 輸入在編譯前會被再次完整核驗.
- 支援有序的編譯期 classpath 與歸屬到具體 classpath JAR 的 consumer 規則; keep 規則必須顯式提供, 不從封存檔內部隱式發現規則.
- 內建經位元組核驗的 Android 36 平台庫作為編譯庫, 不依賴裝置 boot classpath 中可能殘缺的 JAR; 編譯參數 minApi 24 至 36 全部經真實 R8 語料驗證.
- 支援 Android 7.0 (API 24) 及以上; 已在 API 25/28/37 的真機與模擬器 (含 16 KiB 頁大小裝置) 上完成 ART 執行, JNI 呼叫與 Retrace 還原驗證.
- 僅與同簽章的 AutoJs6 通訊 (受 `org.autojs.permission.PLUGIN` 權限保護), 不要求網路與儲存權限.

******

### 與 DEX Compiler 外掛的關係

******

AutoJs6 生態中存在兩個獨立的編譯外掛, 二者互補而不重疊, 可以同時安裝:

- [AutoJs6-Plugin-DEX-Compiler](https://github.com/SuperMonster003/AutoJs6-Plugin-DEX-Compiler) 服務於預設路徑 `runtime.loadJar()` / `runtime.loadJarWithClasspath()`: 用較新版本的 D8 做純編譯, 不壓縮不混淆; 外掛失敗時主程式自動回退內建編譯器.
- 本外掛 (R8) 只服務於顯式路徑 `runtime.loadJarWithR8()`: 完整 release 編譯, 必須提供 keep 規則; 失敗即失敗, 沒有回退.

兩者使用彼此獨立的協定 (`dex-compiler-api` 與 `r8-compiler-api`), 服務 action, 開發者選項條目與快取域, 互不依賴也互不感知. DEX 協定中的 `RELEASE` 只是 D8 的 release 編譯模式, 與 R8 無關. 安裝或解除安裝其中任何一個都不影響另一個的功能.

******

### 安裝與使用

******

啟用外掛共三步: 安裝包含 R8 整合的配對 AutoJs6, 安裝本外掛 APK, 然後在 AutoJs6 開發者選項中手動選擇本外掛. 有兩點需要提前了解:

- 外掛預設不生效. 僅安裝不會改變 AutoJs6 的任何行為; 未啟用時呼叫 `runtime.loadJarWithR8()` 會直接失敗 (fail-closed), 而不是改用其他編譯器.
- 隨時可以撤銷. 在開發者選項中停用該入口即可復原, 不必解除安裝任何應用程式.

#### 安裝前提

- 包含 `runtime.loadJarWithR8()` 整合的 AutoJs6 (代表性驗證版本為 AutoJs6 6.8.0 (build 5276)); 舊版主程式沒有該入口與對應的開發者選項條目.
- 主程式與外掛必須來自同一可信來源且簽章一致; 簽章不一致時外掛無法被選中, 請改用成對發布的安裝包或成對自行建置.
- 安裝包可從本儲存庫的 GitHub Releases 頁面取得, 也可以自行建置.
- 自行建置時保持下方固定的套件名稱與服務元件不變.

相關標識如下:

```text
host package: org.autojs.autojs6
plugin package: io.github.supermonster003.autojs6.plugin.r8compiler
paired host: AutoJs6 6.8.0 (build 5276)
exact component: io.github.supermonster003.autojs6.plugin.r8compiler/io.github.supermonster003.autojs6.plugin.r8compiler.R8CompilerService
```

#### 安裝並啟用

1. 安裝或升級至包含 R8 整合的配對 AutoJs6.
2. 安裝本外掛 APK.
3. 開啟 AutoJs6, 進入 設定 > 關於應用程式與開發者, 長按應用程式圖示進入開發者選項.
4. 開啟 R8 compiler > Explicit full-release R8 provider.
5. 選取本外掛的服務元件 (即上方 exact component) 並確認.

再次強調: 僅安裝外掛不會自動啟用, AutoJs6 也不會自動選擇它發現的任何 provider; 未完成選擇時 `runtime.loadJarWithR8()` 始終以失敗結束.

#### 確認已生效

回到開發者選項頁面, 當 Explicit full-release R8 provider 的摘要顯示 `runtime.loadJarWithR8` 使用本外掛元件時, 表示啟用成功; 摘要含 disabled 或 fails closed 字樣時, 表示入口仍處於關閉狀態.

如果清單中找不到本外掛, 請依序檢查: 主程式是否為包含 R8 整合的配對建置; 主程式與外掛的套件名稱是否與上方一致; 外掛應用程式是否被系統停用; 兩者簽章是否一致.

與 DEX 外掛不同, 本入口沒有 "實際由誰編譯" 的歧義: 只要 `runtime.loadJarWithR8()` 成功回傳, 產物必然經過完整 R8 處理 (來自本次編譯或先前已驗證的快取).

R8 Compiler 作為 AutoJs6 外掛執行, 不再提供啟動器入口. 請在 AutoJs6 中選擇並啟用編譯器, 編譯服務與現有應用程式資料繼續保留.

#### 腳本範例

把包含 JVM `.class` 檔案的 JAR 與一份 keep 規則檔案放到腳本目錄, 然後呼叫多載家族中的任意一個入口. keep 規則不可省略: R8 會移除並混淆所有未被規則保留的符號, 沒有規則的編譯幾乎必然產出無法按原名存取的類別.

```javascript
"use strict";

const program = files.path("./lib/example.jar");
const keepRules = files.path("./lib/keep-rules.pro");

// keep-rules.pro (UTF-8), e.g.:
//   -keep class com.example.autojs6.R8PluginExample { public *; }

runtime.loadJarWithR8(program, [keepRules]);

// Replace this with a public class that actually exists in example.jar
// and is kept by your keep rules.
const Example = Packages.com.example.autojs6.R8PluginExample;
console.log("R8 compiler example: " + Example.answer());
```

當 program JAR 引用了不在其內部的編譯期類別 (例如 API stub) 時, 使用三參數多載傳入有序 classpath:

```javascript
runtime.loadJarWithR8(
    files.path("./lib/program.jar"),
    [files.path("./lib/keep-rules.pro")],
    [files.path("./lib/compile-api-stubs.jar")],
);
```

五參數多載額外接受 consumer 規則檔案及其歸屬序號, 每份 consumer 規則透過序號綁定到 classpath 中對應的 JAR:

```javascript
runtime.loadJarWithR8(program, keepRuleFiles, classpathJars, consumerRuleFiles, ownerOrdinals);
```

要點:

- classpath JAR 只在編譯期用於解析引用, 不會進入輸出, 也不會被自動載入; 宣告順序有意義並參與快取標識.
- keep 與 consumer 規則均為嚴格 UTF-8 文字; 含檔案系統存取, include, 輸入/輸出重新導向, 字典等危險指令的規則會被直接拒絕 (fail-closed).
- mapping 等產物由主程式驗證後存入私人快取; 在參數最後加一個匯出目錄 (例如 `runtime.loadJarWithR8(program, keepRuleFiles, exportDir)`), mapping, seeds, usage 與 retrace 中繼資料會在重新校驗雜湊後寫入該目錄, DEX 不會匯出.
- 編譯不等於安全審查, 只載入你信任的 JAR.

#### keep 規則入門

關於 `Packages` 存取、反射、JNI、序列化與公開 API 介面的最小可用配方，請閱讀 [keep 規則實用指南](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/docs/keep-rules-guide.md).

#### 編譯失敗時會發生什麼

本入口的失敗語義非常簡單: 要麼取得完整 R8 產物, 要麼拋出錯誤, 沒有中間態.

- 未選擇提供者, 參數無效, 提供者不可用或忙碌 (BUSY, 同一時刻只允許一個編譯工作階段), 編譯失敗, 逾時 (預設 120 秒, 上限 300 秒), 產物核驗失敗, 快取或載入失敗: 以上情況全部以 R8 錯誤結束腳本呼叫, 絕不改用 D8/dx.
- 你主動取消 (例如停止腳本) 會立即終止本次呼叫, 同樣不產生任何回退.
- 快取命中不改變語義: 命中的產物在寫入時已通過完整驗證, 讀取時還會再次重新雜湊核驗.

如果你希望 "失敗時退回普通編譯", 請在腳本層自行捕捉錯誤並顯式呼叫 `runtime.loadJar()`; 主程式不會替你做這個決定.

#### 排查問題與回報

排查時常見原因依序為: 未在開發者選項中選擇提供者; 規則被拒絕 (含被禁止的指令或非 UTF-8 編碼); 輸入超出資源上限; 類別名稱書寫錯誤或未被 keep 規則保留 (R8 已將未保留的符號混淆或移除). 回報問題時請盡量附上以下資訊:

- AutoJs6 版本與 build, 外掛版本, 以及開發者選項摘要中的完整元件名稱.
- 裝置型號, Android 版本 (API) 與 CPU 架構 (ABI).
- 觸發問題的 program JAR 與全部規則檔案 (或其位元組數與 SHA-256), 完整腳本異常資訊與重現步驟.

如果會使用 ADB, 以下命令可收集相關記錄 (`<serial>` 替換為你的裝置序號; 分享前請刪去記錄中的私人路徑與敏感內容):

```powershell
adb -s <serial> shell dumpsys package org.autojs.autojs6
adb -s <serial> shell dumpsys package io.github.supermonster003.autojs6.plugin.r8compiler
adb -s <serial> logcat -d -v threadtime AndroidClassLoader:D AndroidRuntime:E *:S
```

#### 停用, 復原與解除安裝

- 暫時停用: 在開發者選項的 Explicit full-release R8 provider 中停用該入口並確認. 此後 `runtime.loadJarWithR8()` 回復為直接失敗, 其他腳本行為不受影響; 已保留的元件選擇可隨時重新啟用.
- 解除安裝外掛: 先停用入口, 再停止 AutoJs6 並解除安裝外掛 APK. 解除安裝會清除外掛自己的全部資料與暫存檔案.
- 重新安裝或更新外掛後, 主程式會重新核驗元件身分 (包括 UID 與簽章), 需要在開發者選項中重新確認選擇.

******

### 常見問題

******

**問: 為什麼必須提供 keep 規則?**

答: R8 的 full-release 配置會移除並混淆一切未被顯式保留的符號. 腳本透過 `Packages.xxx` 以反射方式存取類別, R8 無法自動推斷哪些符號必須保留, 因此協定將 keep 規則設為顯式必填, 避免 "編譯成功但類別找不到" 的靜默陷阱.

**問: 它比內建編譯器或 DEX 外掛更快嗎?**

答: 不是, 通常更慢. R8 做全程式分析 (shrink/optimize/obfuscate), 本身就比純 D8 編譯昂貴; 換來的是更小, 更難逆向的產物與 mapping 檔案. 已編譯結果會被快取, 相同輸入的後續載入很快.

**問: 它能取代 DEX Compiler 外掛嗎 (或者反過來)?**

答: 不能. 兩者服務於不同的腳本入口, 協定與快取彼此獨立, 詳見 "與 DEX Compiler 外掛的關係" 章節.

**問: 為什麼失敗不自動回退到 D8?**

答: 這是有意設計. 呼叫 R8 入口即聲明 "我需要完整 release 產物"; 靜默回退會讓你在不知情的情況下取得未混淆產物. 需要回退語義時, 請在腳本層捕捉錯誤後自行呼叫 `runtime.loadJar()`.

**問: 混淆後的異常堆疊如何還原?**

答: 每次編譯都會產出 mapping 與 retrace 中繼資料並被主程式快取. 給 `runtime.loadJarWithR8()` 加一個匯出目錄參數即可取得這兩個檔案, 再用 `runtime.retraceR8Stack(堆疊文字, mapping 路徑, retrace 中繼資料路徑)` 還原堆疊; 也可以用 R8 retrace 工具配合匯出的 mapping 在電腦上還原.

**問: 外掛會連接網路或讀取我的檔案嗎?**

答: 不會. 外掛沒有網路與儲存權限, 只能透過 AutoJs6 遞來的檔案描述元讀取待編譯內容, 線上資料不含檔案路徑, 暫存檔案全部位於自己的私人目錄.

**啟動器入口在哪裡?**

R8 Compiler 作為 AutoJs6 外掛執行, 不再提供啟動器入口. 請在 AutoJs6 中選擇並啟用編譯器, 編譯服務與現有應用程式資料繼續保留.

******

### 能力邊界

******

為避免誤解, 以下事項明確不屬於本外掛的功能範圍:

- 只服務 `runtime.loadJarWithR8()`; 不改變 `runtime.loadJar()` 與 `runtime.loadJarWithClasspath()` 的行為, 也不會被它們隱式選中.
- 沒有 D8 模式, 沒有 debug 編譯, 也沒有可單獨關閉的 shrink/optimize/obfuscate 開關: 編譯配置固定為 FULL_RELEASE.
- 不從 JAR 內部讀取規則 (如 META-INF 中的 proguard 檔案); keep 與 consumer 規則必須顯式隨請求提供.
- 拒絕含檔案系統存取, include, 輸入/輸出重新導向, mapping 匯入, print, 字典與全域 profile 控制指令的規則 (協定 1.0 之外, fail-closed).
- 匯出目錄只接收 mapping, seeds, usage 與 retrace 中繼資料, 不匯出 DEX; `runtime.retraceR8Stack()` 只接受與 retrace 中繼資料相符的 mapping, 不相符時拒絕 (fail-closed).
- 不下載或解析相依性 (沒有 Maven/Gradle 整合), 不進行網路編譯.
- 不處理 `.aar`, 已編譯的 `.dex` 與 `defineClass()` 動態位元組碼, 它們始終走 AutoJs6 內建路徑.

******

### 技術參考

******

以下內容面向需要精確邊界的開發者與整合方; 僅使用外掛時通常不必閱讀.

#### 輸入與輸出

協定 1.0 透過唯讀輸入描述元接收一個規範化輸入包, 透過唯寫輸出描述元回傳一個規範化產物包; 全程無檔案路徑, 輸入整體與每件產物均綁定 SHA-256:

```text
input: 1 program JAR + ordered classpath JARs + explicit keep rules + optional consumer rules
output: DEX_ZIP + MAPPING_TEXT + SEEDS_TEXT + USAGE_TEXT + RETRACE_METADATA
compiler: R8 8.13.17
profile: FULL_RELEASE (shrink + optimize + obfuscate)
```

#### 外掛發現標識

主程式透過以下標識發現並呼叫外掛:

```text
service action: org.autojs.plugin.R8_COMPILER
plugin id: r8-compiler
protocol provider id: autojs6-r8
engine: r8-compiler
variant: r8
protocol: 1.0–1.1
api namespace: org.autojs.plugin.r8compiler.api
distribution: org.autojs.plugin.r8compiler:r8-compiler-api:0.2.0
cache domain: autojs6:r8-compiler:v1
```

外掛聲明 R8 8.13.17, 協定 1.0, 固定 FULL_RELEASE 編譯配置, minApi 24 至 36, multi-dex 輸出與五產物能力集. 編譯庫為內建且經位元組核驗的 Android 36 平台庫; runtime library 指紋仍綁定觀測到的裝置 boot classpath 檔案.

外掛不含 native library, 以一個純 JVM universal APK 覆蓋所有裝置 ABI; 已驗證的 JNI 呼叫針對的是被編譯 JAR 中的 native 方法, 而非外掛自身.

#### 安全模型

外掛不要求網路與儲存權限. 編譯服務受 `org.autojs.permission.PLUGIN` 權限保護並執行於獨立的 `:r8` 程序; 每次呼叫雙向核驗套件名稱, 呼叫方 UID 與雙方簽章, 只接受同簽章的 AutoJs6 主程式. 輸入輸出均透過檔案描述元傳遞, 存取模式異常或輸入/輸出別名同一端點的描述元會被拒絕; 暫存檔案僅位於外掛私人工作區, 陳舊工作區會被自動回收. 主程式側同樣獨立複驗每件產物, 類別載入器只接受再次雜湊核驗後的唯讀 DEX 副本.

#### 資源上限

為防禦惡意或異常輸入, 協定對各環節設置了硬性上限, 超限請求會被直接拒絕:

- program JAR: 最大 128 MiB; classpath: 最多 32 個 JAR, 單個最大 64 MiB, 總量最大 128 MiB.
- 規則檔案: keep 最多 16 個, consumer 最多 32 個; 單檔案最大 256 KiB, 規則總量最大 2 MiB, 單行最大 16 KiB.
- 輸入包整體最大 260 MiB; 封存檔展開: 單 JAR 最多 20000 個 entry, 總計最多 60000 個, 解壓總量最大 512 MiB; class 資料單個最大 8 MiB, 總量最大 256 MiB.
- 輸出包最大 256 MiB: DEX ZIP 最大 192 MiB, mapping 最大 32 MiB, seeds 與 usage 各最大 16 MiB, retrace 中繼資料最大 256 KiB.
- 並行: 同一時刻只處理一個編譯工作階段, 其餘請求收到可重試的 BUSY; 逾時預設 120 秒, 上限 300 秒.
- 診斷資料最多 64 KiB, 且經過路徑脫敏.

#### 注意事項

- minApi 是編譯參數而非裝置執行聲明; 產物無法在低於其 minApi 的裝置上載入.
- R8 版本被固定 (目前 R8 8.13.17); 快取標識包含編譯器與執行時指紋, 升級編譯器不會誤用舊快取.
- 取消會立即阻止結果發布, 但 R8 內部的 CPU 計算可能在隔離程序中繼續至本次編譯返回; 工作階段槽在清理完成前保持 BUSY.
- 同一輸入在同一編譯器版本下可重現 (發布 Gate 驗證過同環境位元組級一致), 但不承諾跨 R8 版本的位元組級一致.
- 主程式建置橫幅中顯示的 AGP 自帶 R8 版本屬於 APK 打包工具鏈, 與本外掛的編譯器版本無關.

******

### 開發路線圖

******

開發按可核驗的階段 (Gate) 推進: G1 契約凍結, G2 提供者實現, G3 主程式整合, G4 相容性語料, G5 本地簽章發布, G6 裝置驗收, G7 ART/JNI/Retrace 閉環, G8 私有遠端發布, G10 retrace 能力開放與 G11 文件與體驗均已完成, 每個階段都留有綁定 SHA-256 的可複核證據; G9 公開發布與 G12 引擎升級維護中未勾選的條目沒有實作. 各條目的完成定義與證據見:

- [查看可勾選的 ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/ROADMAP.md)

******

### 版本歷史

******

# v0.3.1

###### 2026/12/04

* `修復` 外掛外觀與系統深淺色不同時 (例如系統是淺色, 外掛跟隨 AutoJs6 使用深色), 冷啟動時會先按系統的深淺色與語言顯示, 開啟後再跳成外掛的外觀. 現在外掛會記住上次 AutoJs6 的語言, 深淺色與主題色, 冷啟動的第一個畫面就按它顯示; 在 Android 12 以上還會把外觀告訴系統, 從安裝後第二次啟動起, 啟動畫面也直接使用外掛的外觀 (Android 11 以下的啟動畫面仍按系統深淺色)
* `優化` 外掛中心中新增使用說明, 分為開始使用, 主要功能, 在指令碼中使用, 執行需求與常見問題五部分
* `優化` 指向 autojs6.com 的連結改為 GitHub 上的網址 (該網域將於 2027 年 3 月到期)

# v0.3.0

###### 2026/10/04

* `優化` 外掛程式中心圖示採用統一工作台調整後的尺寸, 位置, 明暗圖稿與圓形底色, 保留可重建原稿和參數

# v0.3.0-provider-dev

###### 2026/10/05

* `優化` R8 Compiler 作為 AutoJs6 外掛執行, 不再提供啟動器入口. 請在 AutoJs6 中選擇並啟用編譯器, 編譯服務與現有應用程式資料繼續保留.
* `優化` 外掛中心圖示按統一視覺尺寸標準調整, 外掛中心採用透明背景和黑白或中性灰階圖案
* `優化` Android 系統應用程式資訊圖示與圖示工作台共用圖稿及明暗底色, 保留外掛程式中心透明圖稿與現有啟動器選項

##### 更多版本

* [CHANGELOG-zh-Hant-TW.md](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/app/src/main/assets/doc/CHANGELOG-zh-Hant-TW.md)

******

### 建置

******

```powershell
.\gradlew.bat :app:assembleDebug
```

發布建置:

```powershell
.\gradlew.bat :app:assembleRelease
```

建置要求 JDK 17 或更高 (建議 21) 與 Android SDK Platform 36: 建置腳本會按位元組核驗 `platforms/android-36/android.jar` 並將其內建為編譯庫資產, 核驗失敗即終止建置. 目前 minSdk 為 24, targetSdk 為 37.

協定 ABI 由儲存庫內凍結的 0.1.0 契約 AAR 提供 (位於 `plugin-api/r8-compiler-api/releases/0.1.0/`), 應用程式消費的是這些 AAR 位元組而非其原始碼工程:

```text
protocol-wire-api-0.1.0.aar
r8-compiler-api-0.2.0.aar
```

編譯器透過 Maven 引入固定版本 R8 8.13.17. 正式發布使用 `scripts/` 目錄下的發布與驗證腳本 (append-only 本地發布目錄, 雙快照可重現建置與逐 Gate 核驗); 日常偵錯直接使用上方 Gradle 命令即可.

******

### 授權

******

專案原始碼使用 MPL-2.0. R8 和其他第三方元件繼續適用各自的授權.

******

### 資源配置

******

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/assets/doc/CHANGELOG-*.md
```

`.python/generate_markdown.py` 從 JSON 來源產生全部 10 種語言: README 存放於 `.readme/`, 更新日誌存放於 `app/src/main/assets/doc/`, 根目錄僅保留簡體中文 `README.md`. 修改文件請編輯 JSON 來源並重新產生 Markdown.

如需在不修改工作區的情況下驗證全部已產生 Markdown 與來源檔案一致，請執行:

```powershell
python .python/generate_markdown.py --check
```

******

### 連結

******

- AutoJs6 文件: https://supermonster003.github.io/AutoJs6-Documentation
- R8 專案: https://r8.googlesource.com/r8
- DEX Compiler 外掛 (D8): https://github.com/SuperMonster003/AutoJs6-Plugin-DEX-Compiler
- 發布頁面: https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/releases


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/docs/16kb.md)
