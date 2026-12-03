R8 Compiler 為 AutoJs6 的 `runtime.loadJarWithR8()` 編譯 JAR: 在獨立行程中使用 R8 8.13.17, 以完整的 release 設定 (移除未使用的程式碼, 最佳化與混淆) 把 JAR 編譯為 DEX. 本外掛沒有介面, 只服務這一個方法; `runtime.loadJar()` 不經過本外掛.

### 開始使用

1. 確認 AutoJs6 外掛中心裡本外掛已啟用.
2. 在 AutoJs6 中開啟 "開發者選項": 位於設定頁的 "開發者" 分類, 也可以長按 "關於應用與開發者" 頁面的應用程式圖示進入.
3. 點按 "明確 full-release R8 provider", 選擇本外掛對應的一項 (以 `io.github.supermonster003.autojs6.plugin.r8compiler` 開頭) 並確認.
4. 準備好 JAR 與 keep 規則檔案, 在指令碼中呼叫 `runtime.loadJarWithR8()`, 範例見下文.

### 主要功能

- **完整 release 編譯**: 移除未使用的程式碼, 最佳化位元組碼並混淆名稱, 產物更小, 也更難逆向.
- **不會靜默退回**: 編譯失敗時直接報錯, 不會改用一般的 D8 編譯; 只要載入成功, 產物就一定經過完整的 R8 處理.
- **報告匯出**: 可以把 mapping, seeds, usage 等報告匯出到指定目錄, 用於日後還原混淆後的例外堆疊.
- **獨立行程**: 編譯在本外掛自己的行程中執行, 出錯不影響 AutoJs6.
- **結果快取**: 編譯結果經 AutoJs6 驗證後快取, 再次載入相同的輸入時不再編譯.

### 在指令碼中使用

呼叫時必須提供 keep 規則, 指明哪些類別與成員保留原名. 載入後即可按原名匯入被保留的類別:

```js
runtime.loadJarWithR8(
    "./libs/example.jar",
    ["./rules/example-keep.pro"],
);

importClass(example.EntryPoint);
console.log(EntryPoint.run());
```

keep 規則使用 ProGuard 語法, 例如保留 `example` 套件中所有公開類別與公開成員:

```
-keep public class example.** {
    public *;
}
```

- 需要匯出報告時, 在最後一個參數傳入一個尚不存在的目錄, 例如 `runtime.loadJarWithR8(jar, rules, "./r8-report")`; 完成後該目錄中有 `mapping.txt`, `seeds.txt`, `usage.txt` 與 `retrace-metadata.bin`.
- JAR 引用了不在其中的類別 (例如某些 API 的虛設常式) 時, 用第三個參數傳入編譯期 classpath 陣列; 這些 JAR 只用於編譯, 不會被載入.
- 規則檔案須為 UTF-8 文字; 含 `-include`, 檔案輸入輸出或列印類指令 (例如 `-printmapping`) 的規則會被拒絕.
- 同一時間只進行一個編譯, 單次編譯預設最長 120 秒.

### 執行需求

- Android 7.0 或更高版本, AutoJs6 6.8.0 或更高版本.
- AutoJs6 與本外掛須使用相同的簽章; 簽章不同時, 選擇清單中不會出現本外掛.
- 本外掛不需要網路與儲存權限.

### 常見問題

**呼叫 `runtime.loadJarWithR8()` 直接失敗**

本外掛預設不生效, 需要先在開發者選項的 "明確 full-release R8 provider" 中選擇本外掛. 已選擇時, 例外訊息會說明是規則, 編譯還是驗證出了問題.

**載入後找不到類別或方法**

沒有被 keep 規則保留的類別與成員會被移除或改名. 請在規則中保留指令碼要使用的類別與成員, 然後重新載入.

**停用本外掛的方法**

在 "明確 full-release R8 provider" 中選擇 "關閉 (runtime.loadJarWithR8 將直接失敗)" 並確認. 此後 `runtime.loadJarWithR8()` 直接失敗, 其他指令碼不受影響.

**編譯失敗時改用一般編譯**

本外掛不會自動退回. 需要時在指令碼中捕捉例外, 再呼叫 `runtime.loadJar()`.

各個多載的完整說明見 [AutoJs6 文件 > 執行階段 (Runtime)](https://supermonster003.github.io/AutoJs6-Documentation/#/runtime), 規則寫法見 [keep 規則實用指南](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/docs/keep-rules-guide.md), 其他資訊見 [專案首頁](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler).
