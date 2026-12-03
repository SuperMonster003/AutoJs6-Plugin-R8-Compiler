R8 Compiler compiles JAR files for `runtime.loadJarWithR8()` in AutoJs6: it uses R8 8.13.17 in a separate process to turn a JAR into DEX with the full release configuration (removing unused code, optimizing and obfuscating). It has no screens and only serves this one method; `runtime.loadJar()` does not go through this plugin.

### Getting started

1. Make sure this plugin is enabled in the AutoJs6 Plugin Center.
2. Open "Developer options" in AutoJs6: it is in the "Developer" category of the settings page, or long-press the app icon on the "About app and developer" page.
3. Tap "Explicit full-release R8 provider", choose the entry of this plugin (starting with `io.github.supermonster003.autojs6.plugin.r8compiler`) and confirm.
4. Prepare the JAR and a keep rule file, then call `runtime.loadJarWithR8()` in a script; see the example below.

### Main features

- **Full release compilation**: removes unused code, optimizes bytecode and obfuscates names, so the output is smaller and harder to reverse-engineer.
- **No silent fallback**: a failed compilation reports an error instead of switching to plain D8 compilation; whenever loading succeeds, the output has gone through full R8 processing.
- **Report export**: mapping, seeds, usage and other reports can be exported to a directory, so obfuscated stack traces can be restored later.
- **Separate process**: compilation runs in this plugin's own process, so errors do not affect AutoJs6.
- **Result cache**: compile results are cached after AutoJs6 verifies them, and loading the same input again skips compilation.

### Using it in scripts

Keep rules are required and tell R8 which classes and members keep their names. After loading, import the kept classes by their names:

```js
runtime.loadJarWithR8(
    "./libs/example.jar",
    ["./rules/example-keep.pro"],
);

importClass(example.EntryPoint);
console.log(EntryPoint.run());
```

Keep rules use the ProGuard syntax; for example, this keeps every public class and public member in the `example` package:

```
-keep public class example.** {
    public *;
}
```

- To export the reports, pass a directory that does not exist yet as the last argument, for example `runtime.loadJarWithR8(jar, rules, "./r8-report")`; afterwards the directory holds `mapping.txt`, `seeds.txt`, `usage.txt` and `retrace-metadata.bin`.
- When the JAR refers to classes it does not contain (stubs of some APIs, for example), pass a compile-time classpath array as the third argument; these JARs are only used for compilation and are not loaded.
- Rule files must be UTF-8 text; rules with `-include`, file input or output, or printing options (such as `-printmapping`) are rejected.
- Only one compilation runs at a time, and a single compilation lasts at most 120 seconds by default.

### Requirements

- Android 7.0 or later and AutoJs6 6.8.0 or later.
- AutoJs6 and this plugin must be signed with the same signature; with different signatures, this plugin does not appear in the selection list.
- This plugin needs neither network nor storage permissions.

### FAQ

**Calling `runtime.loadJarWithR8()` fails at once**

This plugin is off by default; select it under "Explicit full-release R8 provider" in the developer options first. Once it is selected, the exception message tells whether the rules, the compilation or the verification failed.

**Classes or methods cannot be found after loading**

Classes and members that no keep rule keeps are removed or renamed. Keep the classes and members the script uses in the rules, then load again.

**How to turn this plugin off**

Under "Explicit full-release R8 provider", choose "Disabled (runtime.loadJarWithR8 fails closed)" and confirm. After that `runtime.loadJarWithR8()` fails at once, and other scripts are not affected.

**Falling back to plain compilation when compilation fails**

This plugin never falls back on its own. When you need it, catch the exception in the script and then call `runtime.loadJar()`.

See [AutoJs6 documentation > Runtime](https://supermonster003.github.io/AutoJs6-Documentation/#/runtime) for every overload, the [practical keep-rule guide](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/docs/keep-rules-guide.md) for writing rules, and the [project homepage](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler) for more information.
