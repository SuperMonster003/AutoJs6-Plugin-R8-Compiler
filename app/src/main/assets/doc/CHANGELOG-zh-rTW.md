******

### 版本歷史

******

# v0.3.1-provider-dev

###### 2026/12/01

* `修復` 外掛外觀與系統深淺色不同時 (例如系統是淺色, 外掛跟隨 AutoJs6 使用深色), 冷啟動時會先按系統的深淺色與語言顯示, 開啟後再跳成外掛的外觀. 現在外掛會記住上次 AutoJs6 的語言, 深淺色與主題色, 冷啟動的第一個畫面就按它顯示; 在 Android 12 以上還會把外觀告訴系統, 從安裝後第二次啟動起, 啟動畫面也直接使用外掛的外觀 (Android 11 以下的啟動畫面仍按系統深淺色)

# v0.3.0

###### 2026/10/04

* `優化` 外掛程式中心圖示採用統一工作台調整後的尺寸, 位置, 明暗圖稿與圓形底色, 保留可重建原稿和參數

# v0.3.0-provider-dev

###### 2026/10/05

* `優化` R8 Compiler 作為 AutoJs6 外掛執行, 不再提供啟動器入口. 請在 AutoJs6 中選擇並啟用編譯器, 編譯服務與現有應用程式資料繼續保留.
* `優化` 外掛中心圖示按統一視覺尺寸標準調整, 外掛中心採用透明背景和黑白或中性灰階圖案
* `優化` Android 系統應用程式資訊圖示與圖示工作台共用圖稿及明暗底色, 保留外掛程式中心透明圖稿與現有啟動器選項

# v0.2.2

###### 2026/09/19

* `修復` AGP 9.1 建置時的 SDK XML v4 解析警告及 JVM 單元測試組裝工作誤觸發 APK 原生程式庫對齊檢查的問題 (共用建置外掛 1.8.3)
* `優化` 將 compileSdk 與 targetSdk 提升到 37 (Android 17), 外掛程式行為不受新目標版本影響

# v0.2.1

###### 2026/09/13

* `優化` 統一多語言資源, 明確外掛啟用契約並驗證發行產物

# v0.2.0

###### 2026/09/13

* `優化` 建置階段阻止意外引入原生相依套件, 並輸出 JSON 校驗報告
* `優化` 統一多語言資源, 明確外掛啟用契約並驗證發行產物

# v0.1.0-provider-dev-private.1 (local.5)

###### 2026/08/25

* `提示` 目前版本. 透過私有 GitHub prerelease 發布 (含簽章 APK, 兩個凍結契約 AAR, 發布清單與 SHA256SUMS 共 5 項資產, 全部經重新下載與逐位元組核驗), 尚未公開發布
* `提示` 安裝後預設不生效, 需在 AutoJs6 開發者選項中手動啟用; 詳細步驟見 README 的 "安裝與使用" 章節
* `新增` 內建經位元組核驗的 Android 36 平台庫作為 R8 編譯庫, 不再依賴裝置 boot classpath; 修復部分裝置上 boot JAR 為資源殼導致的編譯失敗
* `新增` 新增有界且路徑脫敏的 R8 診斷資訊收集, 涵蓋提供者啟動與引擎匯入失敗情況
* `優化` 在 API 25/28/37 (含 16 KiB 頁大小模擬器) 的 ART 上完成最佳化產物執行驗證: 反射, 動態類別名稱, 序列化, 腳本入口, 移除誘餌檢查, arm64/x86/x86_64 JNI 呼叫, 以及 mapping 雜湊核驗後的 R8 Retrace 堆疊還原

# v0.1.0-provider-dev (local.4)

###### 2026/08/25

* `修復` 以零位元組的公開 `Os.read`/`Os.write` 核心探針替換 `/proc/self/fdinfo` 存取模式檢查, 解決部分裝置 (如 Sony API 28) 的 procfs 存取限制; 繼續保留 `Os.fstat` 別名拒絕
* `優化` 在 1 部真機與 2 部模擬器 (API 25/28) 上完成跨 APK Binder/PFD 裝置驗收: 快樂路徑, 生命週期, 惡意輸入與程序死亡共 9/9 案例通過

# v0.1.0-provider-dev (local.3)

###### 2026/08/25

* `修復` 為 API 24 至 28 固定 core-library/NIO desugaring (desugar_jdk_libs_nio 2.1.5), 修復低版本裝置缺失 Java 11 核心庫能力導致的執行失敗

# v0.1.0-provider-dev (local.2)

###### 2026/08/25

* `修復` 移除發布腳本對 PowerShell 模組自動載入雜湊的相依性, 保證與發布環境無關的可重現簽章流程

# v0.1.0-provider-dev (local.1)

###### 2026/08/25

* `提示` 首個本地簽章發布 (bootstrap 代次); 雙離線快照位元組級一致的可重現建置, append-only 本地發布目錄自此建立
* `新增` 作為 AutoJs6 的顯式 R8 編譯外掛: 腳本透過 `runtime.loadJarWithR8()` 請求完整 release 編譯 (shrinking + optimization + obfuscation)
* `新增` 一次編譯回傳五件產物: DEX ZIP, mapping, seeds, usage 與 retrace 中繼資料, 逐項綁定 SHA-256 並由主程式獨立複驗
* `新增` 無回退語義: 任何失敗都以 R8 錯誤結束, 絕不靜默改用 D8/dx; 主程式側使用獨立的 R8 快取域 `autojs6:r8-compiler:v1`
* `新增` 編譯執行於外掛獨立 `:r8` 程序的私人沙箱中, 僅接受同簽章 AutoJs6 呼叫 (受 `org.autojs.permission.PLUGIN` 權限保護), 無網路與儲存權限
* `新增` 嚴格核驗輸入: 規範化無路徑輸入包, 規則嚴格 UTF-8 且危險指令 fail-closed, 封存檔/類別資料/輸出各環節均有硬性上限
* `新增` 編譯參數 minApi 24 至 36 全涵蓋: 26 格 Java/Kotlin 真實 R8 相容語料, 含反射, 動態類別名稱, JNI, 序列化與移除誘餌驗證
* `新增` 純 JVM 實作, 單個 universal APK 涵蓋所有裝置架構
* `相依性` 內建 Google R8 8.13.17 (Maven `com.android.tools:r8`)

# v0.1.0 (contract)

###### 2026/08/14

* `提示` 協定契約凍結, 不含應用程式與執行時行為; 本條目記錄介面邊界的建立
* `新增` 凍結獨立 R8 編譯協定 1.0: API 命名空間 `org.autojs.plugin.r8compiler.api`, 發現 action `org.autojs.plugin.R8_COMPILER`, 引擎標識 `r8-compiler`
* `新增` 凍結規範化輸入/產物串流包格式, 三份 AIDL 描述元與 Java 可見 JVM ABI; 以 append-only 方式發布 0.1.0 契約 AAR (protocol-wire-api 與 r8-compiler-api)
