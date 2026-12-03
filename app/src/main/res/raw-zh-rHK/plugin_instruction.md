R8 Compiler 為 AutoJs6 的 `runtime.loadJarWithR8()` 編譯 JAR: 在獨立進程中使用 R8 8.13.17, 以完整的 release 配置 (移除未使用的代碼, 優化與混淆) 把 JAR 編譯為 DEX. 本插件沒有界面, 只服務這一個方法; `runtime.loadJar()` 不經過本插件.

### 開始使用

1. 確認 AutoJs6 插件中心裏本插件已啟用.
2. 在 AutoJs6 中打開 "開發者選項": 位於設置頁的 "開發者" 分類, 也可以長按 "關於應用與開發者" 頁面的應用圖標進入.
3. 點按 "明確 full-release R8 provider", 選擇本插件對應的一項 (以 `io.github.supermonster003.autojs6.plugin.r8compiler` 開頭) 並確認.
4. 準備好 JAR 與 keep 規則文件, 在腳本中調用 `runtime.loadJarWithR8()`, 示例見下文.

### 主要功能

- **完整 release 編譯**: 移除未使用的代碼, 優化字節碼並混淆名稱, 產物更小, 也更難逆向.
- **不會靜默回退**: 編譯失敗時直接報錯, 不會改用普通的 D8 編譯; 只要加載成功, 產物就一定經過完整的 R8 處理.
- **報告導出**: 可以把 mapping, seeds, usage 等報告導出到指定目錄, 用於日後還原混淆後的異常堆疊.
- **獨立進程**: 編譯在本插件自己的進程中運行, 出錯不影響 AutoJs6.
- **結果緩存**: 編譯結果經 AutoJs6 校驗後緩存, 再次加載相同的輸入時不再編譯.

### 在腳本中使用

調用時必須提供 keep 規則, 指明哪些類與成員保留原名. 加載後即可按原名導入被保留的類:

```js
runtime.loadJarWithR8(
    "./libs/example.jar",
    ["./rules/example-keep.pro"],
);

importClass(example.EntryPoint);
console.log(EntryPoint.run());
```

keep 規則使用 ProGuard 語法, 例如保留 `example` 套件中所有公開類與公開成員:

```
-keep public class example.** {
    public *;
}
```

- 需要導出報告時, 在最後一個參數傳入一個尚不存在的目錄, 例如 `runtime.loadJarWithR8(jar, rules, "./r8-report")`; 完成後該目錄中有 `mapping.txt`, `seeds.txt`, `usage.txt` 與 `retrace-metadata.bin`.
- JAR 引用了不在其中的類 (例如某些 API 的存根) 時, 用第三個參數傳入編譯期 classpath 數組; 這些 JAR 只用於編譯, 不會被加載.
- 規則文件須為 UTF-8 文本; 含 `-include`, 文件輸入輸出或打印類指令 (例如 `-printmapping`) 的規則會被拒絕.
- 同一時間只進行一個編譯, 單次編譯預設最長 120 秒.

### 運行要求

- Android 7.0 或更高版本, AutoJs6 6.8.0 或更高版本.
- AutoJs6 與本插件須使用相同的簽名; 簽名不同時, 選擇列表中不會出現本插件.
- 本插件不需要網絡與存儲權限.

### 常見問題

**調用 `runtime.loadJarWithR8()` 直接失敗**

本插件預設不生效, 需要先在開發者選項的 "明確 full-release R8 provider" 中選擇本插件. 已選擇時, 異常信息會說明是規則, 編譯還是校驗出了問題.

**加載後找不到類或方法**

沒有被 keep 規則保留的類與成員會被移除或改名. 請在規則中保留腳本要使用的類與成員, 然後重新加載.

**停用本插件的方法**

在 "明確 full-release R8 provider" 中選擇 "關閉 (runtime.loadJarWithR8 將直接失敗)" 並確認. 此後 `runtime.loadJarWithR8()` 直接失敗, 其他腳本不受影響.

**編譯失敗時改用普通編譯**

本插件不會自動回退. 需要時在腳本中捕獲異常, 再調用 `runtime.loadJar()`.

各個重載的完整說明見 [AutoJs6 文檔 > 運行時 (Runtime)](https://supermonster003.github.io/AutoJs6-Documentation/#/runtime), 規則寫法見 [keep 規則實用指南](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/docs/keep-rules-guide.md), 其他信息見 [項目主頁](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler).
