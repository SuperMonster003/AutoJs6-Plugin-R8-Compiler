R8 Compiler は AutoJs6 の `runtime.loadJarWithR8()` のために JAR をコンパイルします. 独立したプロセスで R8 8.13.17 を使い, 完全な release 構成 (未使用コードの削除, 最適化, 難読化) で JAR を DEX に変換します. 画面はなく, このメソッドだけに対応します. `runtime.loadJar()` は本プラグインを通りません.

### はじめに

1. AutoJs6 のプラグインセンターで本プラグインが有効になっていることを確認します.
2. AutoJs6 で "デベロッパーオプション" を開きます. 設定画面の "開発者" カテゴリにあり, "アプリと開発者について" 画面のアプリアイコンを長押ししても開けます.
3. "明示的 full-release R8 provider" をタップし, 本プラグインの項目 (`io.github.supermonster003.autojs6.plugin.r8compiler` で始まるもの) を選んで確定します.
4. JAR と keep ルールファイルを用意し, スクリプトで `runtime.loadJarWithR8()` を呼び出します. 例は下記を参照してください.

### 主な機能

- **完全な release コンパイル**: 未使用コードの削除, バイトコードの最適化, 名前の難読化を行うため, 出力は小さくなり, リバースエンジニアリングもしにくくなります.
- **黙ってフォールバックしない**: コンパイルに失敗すると通常の D8 コンパイルに切り替えずにエラーを報告します. 読み込みに成功した出力は必ず R8 の完全な処理を経ています.
- **レポートの出力**: mapping, seeds, usage などのレポートをディレクトリに出力でき, 難読化されたスタックトレースを後で復元できます.
- **独立したプロセス**: コンパイルは本プラグインのプロセスで実行されるため, エラーが起きても AutoJs6 に影響しません.
- **結果のキャッシュ**: コンパイル結果は AutoJs6 の検証後にキャッシュされ, 同じ入力を再度読み込むときはコンパイルしません.

### スクリプトでの使い方

keep ルールは必須で, どのクラスとメンバーの名前を残すかを R8 に伝えます. 読み込んだ後は, 残したクラスを元の名前でインポートできます:

```js
runtime.loadJarWithR8(
    "./libs/example.jar",
    ["./rules/example-keep.pro"],
);

importClass(example.EntryPoint);
console.log(EntryPoint.run());
```

keep ルールは ProGuard の構文を使います. たとえば次のルールは `example` パッケージのすべての public クラスと public メンバーを残します:

```
-keep public class example.** {
    public *;
}
```

- レポートを出力するには, 最後の引数にまだ存在しないディレクトリを渡します. たとえば `runtime.loadJarWithR8(jar, rules, "./r8-report")` とすると, 完了後にそのディレクトリに `mapping.txt`, `seeds.txt`, `usage.txt`, `retrace-metadata.bin` ができます.
- JAR が自身に含まれないクラス (一部の API のスタブなど) を参照するときは, 3 番目の引数にコンパイル時の classpath 配列を渡します. これらの JAR はコンパイルにだけ使われ, 読み込まれません.
- ルールファイルは UTF-8 テキストである必要があります. `-include`, ファイルの入出力, 出力系の指定 (`-printmapping` など) を含むルールは拒否されます.
- 同時に実行するコンパイルは 1 つだけで, 1 回のコンパイルは既定で最長 120 秒です.

### 動作要件

- Android 7.0 以降, AutoJs6 6.8.0 以降.
- AutoJs6 と本プラグインは同じ署名である必要があります. 署名が異なると, 選択リストに本プラグインは表示されません.
- 本プラグインはネットワークとストレージの権限を必要としません.

### よくある質問

**`runtime.loadJarWithR8()` の呼び出しがすぐに失敗する**

本プラグインは既定では有効になりません. まずデベロッパーオプションの "明示的 full-release R8 provider" で本プラグインを選んでください. 選択済みの場合は, 例外メッセージでルール, コンパイル, 検証のどれが原因かが分かります.

**読み込んだ後にクラスやメソッドが見つからない**

keep ルールで残していないクラスとメンバーは削除されるか名前が変わります. スクリプトで使うクラスとメンバーをルールで残してから, もう一度読み込んでください.

**本プラグインを無効にする方法**

"明示的 full-release R8 provider" で "無効 (runtime.loadJarWithR8 は安全側に失敗)" を選んで確定します. 以後 `runtime.loadJarWithR8()` はすぐに失敗し, 他のスクリプトには影響しません.

**コンパイルに失敗したときに通常のコンパイルに切り替える**

本プラグインが自動で切り替えることはありません. 必要なときはスクリプトで例外を捕まえ, `runtime.loadJar()` を呼び出してください.

すべてのオーバーロードは [AutoJs6 ドキュメント > Runtime](https://supermonster003.github.io/AutoJs6-Documentation/#/runtime) を, ルールの書き方は [実践 keep ルールガイド](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/docs/keep-rules-guide.md) を, その他の情報は [プロジェクトページ](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler) を参照してください.
