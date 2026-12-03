<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p><img src="https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="R8 Compiler icon" width="128" /></p>
  <p>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/releases"><img alt="Release" src="https://img.shields.io/github/v/release/SuperMonster003/AutoJs6-Plugin-R8-Compiler?label=Release" /></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/issues"><img alt="Issues" src="https://img.shields.io/github/issues/SuperMonster003/AutoJs6-Plugin-R8-Compiler?label=Issues" /></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/LICENSE"><img alt="License" src="https://img.shields.io/github/license/SuperMonster003/AutoJs6-Plugin-R8-Compiler?label=License" /></a>
  </p>

  <p>ملحق مترجم R8 مستقل لـ AutoJs6. يترجم ملفات JAR الخاصة بالسكربتات إلى DEX بملف release الكامل (shrink + optimize + obfuscate) داخل عملية معزولة</p>

  <p><sub>الكود المصدري وحزم التثبيت منشورة للعموم على GitHub</sub></p>
</div>

******

### اللغات

******

ملف README.md متوفر حاليًا باللغات التالية:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/.readme/README-zh-Hant-TW.md)
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/.readme/README-en.md)
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/.readme/README-ja.md)
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/.readme/README-ru.md)
- العربية [ar] # الحالي

******

### مقدمة

******

يمكن لسكربتات AutoJs6 تحميل ملف JAR عبر `runtime.loadJar()` واستدعاء أصناف Java الموجودة داخله. هذا المسار الافتراضي يستخدم D8 لترجمة بسيطة من JAR إلى DEX دون تقليص أو تعمية. أما حين تريد أن يمر الناتج بمعالجة release كاملة -- إزالة الكود غير المستخدم (shrinking), وتحسين البايت-كود (optimization), وتعمية المعرّفات (obfuscation) -- فأنت بحاجة إلى R8.

هذا الملحق تطبيق يُثبَّت بشكل منفصل ويشغّل نسخة مثبَّتة من مترجم Google R8 داخل عمليته المعزولة, مقدّمًا لـ AutoJs6 خدمة ترجمة release كاملة صريحة. تبدأ السكربتات الترجمة عبر المدخل المخصص `runtime.loadJarWithR8()` ويجب أن ترفق قواعد keep؛ يستلم AutoJs6 خمس مخرجات (DEX و mapping وغيرها), ويتحقق من كل واحدة, ويخزّنها مؤقتًا, ولا يحمّل إلا DEX المتحقق منه.

الفرق الأكبر عن المسار المدمج: مدخل R8 صريح وبلا تراجع. الترجمة الفاشلة لا تتحول أبدًا بصمت إلى D8/dx؛ بل يُعاد الخطأ إلى السكربت كما هو. هذا يضمن قاعدة بسيطة: إذا نجح التحميل, فالناتج مرّ حتمًا بمعالجة R8 الكاملة.

أسباب وجيهة لتثبيت هذا الملحق: تحتاج إلى تقليص ملف JAR أو تعميته؛ تحتاج إلى ملفات mapping لفك تعمية آثار المكدس لاحقًا؛ أو تريد دلالات ترجمة حتمية تمامًا (إما R8 كامل, وإما فشل واضح).

******

### كيف يعمل

******

مع تفعيل الملحق, يمر استدعاء `runtime.loadJarWithR8()` تقريبًا بالخطوات التالية:

```text
1. script     calls runtime.loadJarWithR8(program, keepRules[, classpath[, consumerRules, ordinals]])
2. AutoJs6    snapshots program, classpath and rule files into one canonical path-free input bundle
3. plugin     re-verifies the bundle, then runs pinned R8 (full release profile) in its private ":r8" process
4. plugin     streams back one bundle with five artifacts: DEX ZIP, mapping, seeds, usage, retrace metadata
5. AutoJs6    re-validates every artifact, commits an R8-only cache generation, and loads the verified DEX ZIP
*  no fallback: any failure terminates the call as an R8 error; D8/dx is never used silently
```

الملحق مسؤول فقط عن الخطوتين 3 و 4 -- أي الترجمة نفسها؛ أما التقاط المدخلات وتثبيتها, والتحقق من المخرجات, والتخزين المؤقت, وتحميل الأصناف النهائي فيقوم بها AutoJs6 دائمًا. يتبادل الطرفان واصفات الملفات فقط عبر Binder, ولا يعبر أي مسار ملف القناة إطلاقًا, ولا يستطيع الملحق قراءة مجلد سكربتاتك. تُخزَّن النتائج مؤقتًا حسب محتوى المدخلات ومعاملات الترجمة في نطاق تخزين R8 مخصص؛ التحميلات المتكررة لنفس المدخلات تصيب التخزين المؤقت مباشرة, وبيانات التخزين التالفة تُطرد ويُعاد ترجمتها تلقائيًا, وكل مخرج يُفتح من التخزين المؤقت يُعاد حساب تجزئته أولًا.

******

### الميزات

******

- ترجمة release كاملة: shrinking (إزالة الكود غير المستخدم) و optimization (التحسين) و obfuscation (التعمية) مفعّلة كلها دائمًا, وينفذها R8 8.13.17 المثبَّت.
- دلالات صريحة دون تراجع صامت: `runtime.loadJarWithR8()` وحده يستخدم هذا الملحق؛ كل فشل ينتهي بخطأ R8 ولا يتحول أبدًا بصمت إلى D8/dx. يبقى `runtime.loadJar()` و `runtime.loadJarWithClasspath()` دون أي تغيير.
- خمس مخرجات في جولة واحدة: DEX ZIP و mapping (خريطة التعمية) و seeds (العناصر المحفوظة) و usage (العناصر المحذوفة) وبيانات retrace الوصفية, كل منها مرتبط بـ SHA-256 ويعيد المضيف التحقق منه بشكل مستقل.
- تجري الترجمة في عملية `:r8` الخاصة بالملحق وفي مساحة عمل خاصة, بمعزل عن AutoJs6؛ ويُعاد التحقق من المدخلات بالكامل قبل تشغيل R8.
- يدعم ملفات classpath مرتّبة وقت الترجمة وقواعد consumer مرتبطة بملف classpath JAR المالك؛ يجب تقديم قواعد keep صراحة, ولا تُكتشف القواعد ضمنيًا داخل الأرشيفات أبدًا.
- يضمّ مكتبة منصة Android 36 متحقَّقًا منها بايتًا ببايت كمكتبة للمترجم بدلًا من الاعتماد على ملفات boot classpath للجهاز التي قد تكون منقوصة؛ و minApi للمترجم من 24 إلى 36 مغطى بالكامل بمجموعة اختبارات R8 حقيقية.
- يدعم Android 7.0 (API 24) فما فوق؛ تم التحقق على أجهزة فعلية ومحاكيات API 25/28/37 (بما فيها جهاز بصفحات 16 KiB) مع تنفيذ ART حقيقي واستدعاءات JNI واستعادة عبر Retrace.
- يتواصل فقط مع AutoJs6 بنفس التوقيع (محمي بإذن `org.autojs.permission.PLUGIN`) ولا يطلب أي إذن شبكة أو تخزين.

******

### العلاقة مع ملحق DEX Compiler

******

توجد في منظومة AutoJs6 إضافتا مترجم مستقلتان. تكمّل إحداهما الأخرى ولا تتداخلان ويمكن تثبيتهما معًا:

- [AutoJs6-Plugin-DEX-Compiler](https://github.com/SuperMonster003/AutoJs6-Plugin-DEX-Compiler) يخدم المسار الافتراضي `runtime.loadJar()` / `runtime.loadJarWithClasspath()`: ترجمة بسيطة بإصدار D8 أحدث, دون تقليص أو تعمية؛ وعند فشل الملحق يتراجع المضيف تلقائيًا إلى مترجمه المدمج.
- هذا الملحق (R8) يخدم فقط المسار الصريح `runtime.loadJarWithR8()`: ترجمة release كاملة بقواعد keep إلزامية؛ الفشل يبقى فشلًا, بلا تراجع.

يستخدم الاثنان بروتوكولين مستقلين تمامًا (`dex-compiler-api` مقابل `r8-compiler-api`), وإجراءات خدمة وعناصر خيارات مطور ونطاقات تخزين مؤقت منفصلة؛ لا يعتمد أحدهما على الآخر ولا يعرفه. وضع `RELEASE` في بروتوكول DEX هو مجرد وضع ترجمة release في D8 ولا علاقة له بـ R8. تثبيت أو إزالة أي منهما لا يؤثر على الآخر أبدًا.

******

### التثبيت والاستخدام

******

تفعيل الملحق يتم في ثلاث خطوات: تثبيت نسخة AutoJs6 مقترنة تتضمن تكامل R8, وتثبيت ملف APK لهذا الملحق, ثم اختيار الملحق يدويًا في خيارات المطور في AutoJs6. أمران يجب معرفتهما مسبقًا:

- الملحق خامل افتراضيًا. تثبيته وحده لا يغيّر شيئًا في AutoJs6؛ وما دام غير مفعّل, يفشل `runtime.loadJarWithR8()` ببساطة بشكل آمن (fail-closed) بدلًا من استخدام مترجم آخر.
- يمكن التراجع دائمًا. عطّل المدخل في خيارات المطور لاستعادة الحالة السابقة؛ لا حاجة لإزالة أي شيء.

#### المتطلبات المسبقة

- نسخة AutoJs6 تتضمن تكامل `runtime.loadJarWithR8()` (البنية الممثِّلة المتحقق منها: AutoJs6 6.8.0 (build 5276))؛ المضيفون الأقدم لا يملكون المدخل ولا عنصر خيارات المطور المقابل.
- يجب أن يأتي المضيف والملحق من نفس المصدر الموثوق وبنفس التوقيع؛ عند اختلاف التوقيعين لا يمكن اختيار الملحق -- استخدم حزم تثبيت صادرة (أو مبنية) كزوج.
- حزم التثبيت متاحة في صفحة GitHub Releases لهذا المستودع, ويمكنك أيضًا بناؤها بنفسك.
- عند البناء بنفسك, أبقِ اسم الحزمة ومكوّن الخدمة الثابتين أدناه دون تغيير.

المعرّفات ذات الصلة هي:

```text
host package: org.autojs.autojs6
plugin package: io.github.supermonster003.autojs6.plugin.r8compiler
paired host: AutoJs6 6.8.0 (build 5276)
exact component: io.github.supermonster003.autojs6.plugin.r8compiler/io.github.supermonster003.autojs6.plugin.r8compiler.R8CompilerService
```

#### التثبيت والتفعيل

1. ثبّت أو رقِّ إلى نسخة AutoJs6 مقترنة تتضمن تكامل R8.
2. ثبّت ملف APK الخاص بهذا الملحق.
3. افتح AutoJs6, وانتقل إلى الإعدادات > حول التطبيق والمطور, ثم اضغط مطولًا على أيقونة التطبيق للدخول إلى خيارات المطور.
4. انتقل إلى R8 compiler > Explicit full-release R8 provider.
5. اختر مكوّن خدمة هذا الملحق (المكوّن exact component المذكور أعلاه) وأكِّد.

للتأكيد مرة أخرى: التثبيت وحده لا يفعّل الملحق أبدًا, و AutoJs6 لا يختار تلقائيًا أي provider يكتشفه؛ وإلى أن يتم الاختيار, ينتهي `runtime.loadJarWithR8()` دائمًا بالفشل.

#### تأكيد التفعيل

بالعودة إلى صفحة خيارات المطور, يكون الإعداد قد نجح عندما يذكر ملخص Explicit full-release R8 provider أن `runtime.loadJarWithR8` يستخدم مكوّن هذا الملحق؛ أما الملخص الذي يحتوي على disabled أو fails closed فيعني أن المدخل ما يزال معطلًا.

إذا لم يظهر الملحق في القائمة, فتحقق بالترتيب: أن المضيف بنية مقترنة تتضمن تكامل R8؛ وأن اسمي حزمة المضيف والملحق يطابقان المعرّفات أعلاه؛ وأن تطبيق الملحق غير معطّل من النظام؛ وأن التوقيعين متطابقان.

بخلاف ملحق DEX, لا يحمل هذا المدخل أي غموض حول "من قام بالترجمة فعلًا": متى ما عاد `runtime.loadJarWithR8()` بنجاح, فإن الناتج مرّ حتمًا بمعالجة R8 الكاملة (في هذا الاستدعاء أو في جيل تخزين مؤقت متحقق منه سابقًا).

يعمل R8 Compiler كإضافة AutoJs6 دون مدخل في المشغل. اختر المترجم وفعله من AutoJs6. تبقى خدمة الترجمة وبيانات التطبيق الحالية محفوظة.

#### مثال سكربت

ضع ملف JAR يحتوي ملفات `.class` لـ JVM وملف قواعد keep في مجلد السكربتات, ثم استدعِ أي تحميل زائد من عائلة المدخل. قواعد keep ليست اختيارية: يحذف R8 ويعمّي كل رمز لا تحفظه قاعدة, لذا فإن الترجمة دون قواعد تنتج شبه حتمًا أصنافًا لا يمكن الوصول إليها بأسمائها الأصلية.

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

عندما يشير JAR البرنامج إلى أصناف وقت ترجمة غير موجودة داخله (مثل API stubs), استخدم التحميل الزائد بثلاث وسائط مع classpath مرتّب:

```javascript
runtime.loadJarWithR8(
    files.path("./lib/program.jar"),
    [files.path("./lib/keep-rules.pro")],
    [files.path("./lib/compile-api-stubs.jar")],
);
```

التحميل الزائد بخمس وسائط يقبل إضافة ملفات قواعد consumer وأرقامها الترتيبية المالكة؛ يُربط كل ملف قواعد consumer برقمه الترتيبي إلى ملف classpath JAR المقابل:

```javascript
runtime.loadJarWithR8(program, keepRuleFiles, classpathJars, consumerRuleFiles, ownerOrdinals);
```

نقاط أساسية:

- تُستخدم ملفات classpath JAR فقط لحل المراجع وقت الترجمة؛ فهي لا تُضمَّن في الناتج ولا تُحمَّل تلقائيًا. ترتيبها مهم وهو جزء من هوية التخزين المؤقت.
- يجب أن تكون قواعد keep و consumer نصًا UTF-8 صارمًا؛ والقواعد التي تحتوي وصولًا لنظام الملفات أو include أو إعادة توجيه الإدخال/الإخراج أو القواميس وما شابهها من التوجيهات الخطرة تُرفض فورًا (fail-closed).
- يجري التحقق من mapping وبقية المخرجات وتخزينها في التخزين المؤقت الخاص بالمضيف; أضف مجلد تصدير كآخر وسيط (مثل `runtime.loadJarWithR8(program, keepRuleFiles, exportDir)`) لتُكتب فيه ملفات mapping و seeds و usage وبيانات retrace الوصفية بعد إعادة التحقق من تجزئاتها. لا يُصدَّر DEX.
- الترجمة ليست مراجعة أمنية؛ لا تحمّل إلا ملفات JAR التي تثق بها.

#### دليل قواعد keep

للحصول على وصفات تبدأ من الحد الأدنى لتعامل `Packages` والانعكاس و JNI والتسلسل وسطح API العام، راجع [الدليل العملي لقواعد keep](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/docs/keep-rules-guide.md).

#### ماذا يحدث عند الفشل

دلالات الفشل لهذا المدخل بسيطة عمدًا: إما أن تحصل على مخرجات R8 الكاملة وإما على خطأ -- لا شيء بينهما.

- عدم اختيار provider, أو وسائط غير صالحة, أو provider غير متاح أو مشغول (BUSY؛ جلسة ترجمة واحدة فقط في كل مرة), أو فشل الترجمة, أو انتهاء المهلة (120 ثانية افتراضيًا و 300 ثانية كحد أقصى), أو فشل التحقق من المخرجات, أو فشل التخزين المؤقت أو التحميل -- كلها تنهي استدعاء السكربت بخطأ R8, ولا تتحول أبدًا إلى D8/dx.
- إلغاؤك بنفسك (إيقاف السكربت مثلًا) ينهي الاستدعاء فورًا ولا يسبب أي تراجع كذلك.
- إصابة التخزين المؤقت لا تغيّر الدلالات: المخرجات المخزنة تم التحقق منها بالكامل عند الكتابة ويُعاد حساب تجزئتها عند كل قراءة.

إن كنت تريد فعلًا "التراجع إلى ترجمة عادية عند الفشل", فالتقط الخطأ في سكربتك واستدعِ `runtime.loadJar()` صراحة؛ لن يتخذ المضيف هذا القرار نيابة عنك.

#### استكشاف الأخطاء والإبلاغ

الأسباب الأكثر شيوعًا بالترتيب: عدم اختيار provider في خيارات المطور؛ رفض القواعد (توجيهات محظورة أو ترميز غير UTF-8)؛ مدخلات تتجاوز حدًا من حدود الموارد؛ اسم صنف مكتوب خطأ أو غير مشمول بقواعد keep (فقد عمّى R8 الرموز غير المحفوظة أو حذفها). عند الإبلاغ عن مشكلة, أرفق قدر الإمكان ما يلي:

- إصدار AutoJs6 ورقم بنيته, وإصدار الملحق, والاسم الكامل للمكوّن من ملخص خيارات المطور.
- طراز الجهاز وإصدار Android (API) ومعمارية المعالج (ABI).
- ملف JAR البرنامج المسبب وجميع ملفات القواعد (أو أحجامها بالبايت وبصمات SHA-256), والاستثناء الكامل للسكربت وخطوات إعادة الإنتاج.

إذا كنت تجيد استخدام ADB, تجمع الأوامر التالية السجلات ذات الصلة (استبدل `<serial>` بالرقم التسلسلي لجهازك؛ واحذف المسارات الخاصة والمحتوى الحساس قبل المشاركة):

```powershell
adb -s <serial> shell dumpsys package org.autojs.autojs6
adb -s <serial> shell dumpsys package io.github.supermonster003.autojs6.plugin.r8compiler
adb -s <serial> logcat -d -v threadtime AndroidClassLoader:D AndroidRuntime:E *:S
```

#### التعطيل والتراجع والإزالة

- تعطيل مؤقت: أوقف المدخل ضمن Explicit full-release R8 provider في خيارات المطور وأكِّد. يعود `runtime.loadJarWithR8()` إلى الفشل الآمن, ولا يتغير شيء آخر, ويمكن إعادة تفعيل اختيار المكوّن المحفوظ في أي وقت.
- إزالة الملحق: عطّل المدخل أولًا, ثم أوقف AutoJs6 وأزل ملف APK الخاص بالملحق. تحذف الإزالة كل بيانات الملحق وملفاته المؤقتة.
- بعد إعادة التثبيت أو التحديث, يعيد المضيف التحقق من هوية المكوّن (بما فيها UID والتوقيع), لذا يجب تأكيد الاختيار مجددًا في خيارات المطور.

******

### الأسئلة الشائعة

******

**س: لماذا قواعد keep إلزامية؟**

ج: ملف full-release في R8 يحذف ويعمّي كل رمز غير محفوظ صراحة. تصل السكربتات إلى الأصناف انعكاسيًا عبر `Packages.xxx`, فلا يستطيع R8 استنتاج أي الرموز يجب أن تبقى؛ لذلك يجعل البروتوكول قواعد keep إلزامية صراحة, متجنبًا الفخ الصامت "نجحت الترجمة لكن الصنف غير موجود".

**س: هل هو أسرع من المترجم المدمج أو ملحق DEX؟**

ج: لا -- بل أبطأ عادة. يجري R8 تحليلًا للبرنامج كاملًا (shrink/optimize/obfuscate), وهو أعلى كلفة بطبيعته من ترجمة D8 البسيطة؛ وما تحصل عليه في المقابل ناتج أصغر وأصعب في الهندسة العكسية مع ملف mapping. تُخزَّن النتائج مؤقتًا, لذا فإن التحميلات اللاحقة لنفس المدخلات سريعة.

**س: هل يمكنه أن يحل محل ملحق DEX Compiler (أو العكس)؟**

ج: لا. يخدم كل منهما مداخل سكربت مختلفة ببروتوكولات وتخزين مؤقت مستقلين؛ انظر "العلاقة مع ملحق DEX Compiler".

**س: لماذا لا يوجد تراجع تلقائي إلى D8 عند الفشل؟**

ج: هذا تصميم مقصود. استدعاء مدخل R8 إعلان بأنك "تحتاج ناتج release كاملًا"؛ والتراجع الصامت سيسلمك ناتجًا غير معمّى دون علمك. إن أردت دلالات تراجع, فالتقط الخطأ في سكربتك واستدعِ `runtime.loadJar()` بنفسك.

**س: كيف أفك تعمية أثر المكدس؟**

ج: تنتج كل ترجمة mapping وبيانات retrace وصفية يتحقق منها المضيف ويخزنها. مرّر مجلد تصدير إلى `runtime.loadJarWithR8()` للحصول على الملفين, ثم استدعِ `runtime.retraceR8Stack(stackText, mappingPath, retraceMetadataPath)` لاستعادة المكدس; ويمكنك أيضًا استعادته على الحاسوب باستخدام أداة retrace من R8 مع ملف mapping المُصدَّر.

**س: هل يصل الملحق إلى الشبكة أو يقرأ ملفاتي؟**

ج: لا. لا يملك إذن شبكة أو تخزين, ويقرأ مدخلات الترجمة فقط من واصفات الملفات التي يسلّمها AutoJs6, ولا يرى مسارات ملفات على القناة أبدًا, ويبقي ملفاته المؤقتة حصريًا داخل مجلده الخاص.

**أين مدخل المشغل?**

يعمل R8 Compiler كإضافة AutoJs6 دون مدخل في المشغل. اختر المترجم وفعله من AutoJs6. تبقى خدمة الترجمة وبيانات التطبيق الحالية محفوظة.

******

### حدود النطاق

******

تجنبًا لسوء الفهم, ما يلي يقع صراحة خارج نطاق هذا الملحق:

- يخدم `runtime.loadJarWithR8()` فقط؛ لا يغيّر أبدًا `runtime.loadJar()` أو `runtime.loadJarWithClasspath()`, ولا يمكن لتلك المداخل اختياره ضمنيًا.
- لا وضع D8, ولا ترجمة debug, ولا مفاتيح منفصلة لـ shrink/optimize/obfuscate: الملف مثبَّت على FULL_RELEASE.
- لا اكتشاف ضمنيًا للقواعد داخل ملفات JAR (مثل ملفات proguard تحت META-INF)؛ يجب تقديم قواعد keep و consumer صراحة مع الطلب.
- تُرفض القواعد التي تحتوي وصولًا لنظام الملفات أو include أو إعادة توجيه الإدخال/الإخراج أو استيراد mapping أو print أو القواميس أو توجيهات التحكم الشامل بالملف الشخصي (خارج البروتوكول 1.0, fail-closed).
- لا يستقبل مجلد التصدير سوى mapping و seeds و usage وبيانات retrace الوصفية, ولا يُصدَّر DEX; ولا يقبل `runtime.retraceR8Stack()` إلا ملف mapping المطابق لبيانات retrace الوصفية ويرفض ما عداه (fail-closed).
- لا تنزيل أو حل للتبعيات (لا تكامل مع Maven/Gradle), ولا ترجمة عبر الشبكة.
- لا معالجة لملفات `.aar` أو `.dex` المترجمة مسبقًا أو بايت-كود `defineClass()` الديناميكي؛ فهذه تسلك دائمًا مسارات AutoJs6 المدمجة.

******

### مرجع تقني

******

ما يلي موجه للمطورين وجهات التكامل الذين يحتاجون حدودًا دقيقة؛ ويمكن لمستخدمي الملحق العاديين تجاوزه عادة.

#### الإدخال والإخراج

يستقبل البروتوكول 1.0 حزمة إدخال قانونية واحدة عبر واصف للقراءة فقط ويعيد حزمة مخرجات قانونية واحدة عبر واصف للكتابة فقط؛ لا يعبر أي مسار ملف القناة إطلاقًا, وترتبط المدخلات كاملة وكل مخرج بـ SHA-256:

```text
input: 1 program JAR + ordered classpath JARs + explicit keep rules + optional consumer rules
output: DEX_ZIP + MAPPING_TEXT + SEEDS_TEXT + USAGE_TEXT + RETRACE_METADATA
compiler: R8 8.13.17
profile: FULL_RELEASE (shrink + optimize + obfuscate)
```

#### معرّفات اكتشاف الملحق

يكتشف المضيف الملحق ويستدعيه عبر المعرّفات التالية:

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

يعلن الملحق R8 8.13.17, والبروتوكول 1.0, والملف الثابت FULL_RELEASE, و minApi من 24 إلى 36, وإخراج multi-dex, ومجموعة قدرات المخرجات الخمسة. مكتبة المترجم هي مكتبة منصة Android 36 مضمّنة متحقَّق منها بايتًا ببايت؛ وتبقى بصمة runtime library مرتبطة بملفات boot classpath المرصودة على الجهاز.

لا يحتوي الملحق على أي مكتبة native ويغطي جميع معماريات الأجهزة (ABI) بملف APK عالمي واحد خالص لـ JVM؛ استدعاءات JNI المتحقق منها تستهدف الدوال native داخل ملفات JAR المترجمة, لا الملحق نفسه.

#### نموذج الأمان

لا يطلب الملحق إذن شبكة أو تخزين. خدمة الترجمة محمية بإذن `org.autojs.permission.PLUGIN` وتعمل في العملية المخصصة `:r8`؛ يتحقق كل استدعاء من اسم الحزمة و UID المستدعي والتوقيعين في الاتجاهين, ولا يقبل إلا مضيف AutoJs6 بنفس التوقيع. تنتقل المدخلات والمخرجات حصريًا كواصفات ملفات؛ وتُرفض الواصفات ذات أوضاع الوصول الخاطئة أو التي يشير فيها الإدخال/الإخراج إلى نفس نقطة النهاية. تبقى الملفات المؤقتة داخل مساحة العمل الخاصة بالملحق, وتُستعاد مساحات العمل القديمة تلقائيًا. كما يعيد المضيف التحقق من كل مخرج بشكل مستقل, ولا يقبل محمّل الأصناف إلا نسخة DEX للقراءة فقط أعيد حساب تجزئتها.

#### حدود الموارد

للدفاع ضد المدخلات الخبيثة أو الشاذة, يضع البروتوكول حدودًا صارمة على كل مرحلة؛ وتُرفض الطلبات المتجاوزة فورًا:

- JAR البرنامج: حتى 128 MiB؛ classpath: حتى 32 ملف JAR, بحد 64 MiB لكل منها و 128 MiB إجمالًا.
- ملفات القواعد: حتى 16 ملف keep و 32 ملف consumer؛ بحد 256 KiB للملف, و 2 MiB لمجموع القواعد, و 16 KiB للسطر.
- حزمة الإدخال كاملة حتى 260 MiB؛ توسيع الأرشيف: حتى 20000 مدخل لكل JAR و 60000 إجمالًا, و 512 MiB بعد فك الضغط؛ بيانات الأصناف حتى 8 MiB للصنف و 256 MiB إجمالًا.
- حزمة الإخراج حتى 256 MiB: ملف DEX ZIP حتى 192 MiB, و mapping حتى 32 MiB, و seeds و usage حتى 16 MiB لكل منهما, وبيانات retrace الوصفية حتى 256 KiB.
- التزامن: جلسة ترجمة واحدة بالضبط في كل مرة؛ وتتلقى الطلبات الأخرى BUSY قابلًا لإعادة المحاولة. المهلة 120 ثانية افتراضيًا بسقف 300 ثانية.
- التشخيصات محدودة بـ 64 KiB مع حجب المسارات.

#### تنبيهات

- minApi معامل ترجمة وليس إعلان تنفيذ على الجهاز؛ لا يمكن تحميل الناتج على أجهزة أدنى من minApi الخاص به.
- إصدار R8 مثبَّت (حاليًا R8 8.13.17)؛ وتتضمن هوية التخزين المؤقت بصمتي المترجم وبيئة التشغيل, فترقية المترجم لا تعيد استخدام نتائج قديمة أبدًا.
- يمنع الإلغاء نشر النتيجة فورًا, لكن عمل R8 الداخلي على المعالج قد يستمر داخل العملية المعزولة حتى عودة الترجمة؛ وتبقى فتحة الجلسة BUSY حتى اكتمال التنظيف.
- المدخلات نفسها تعيد إنتاج نفس البايتات تحت نفس إصدار المترجم (تحققت بوابات الإصدار من قابلية إعادة الإنتاج في نفس البيئة), لكن التطابق البايتي عبر إصدارات R8 غير مضمون.
- إصدار R8 المرفق مع AGP الظاهر في شعار بناء المضيف يخص سلسلة أدوات تغليف APK ولا علاقة له بإصدار مترجم هذا الملحق.

******

### خارطة طريق التطوير

******

تقدّم التطوير عبر بوابات قابلة للتحقق: G1 تجميد العقد, G2 تنفيذ provider, G3 تكامل المضيف, G4 مجموعة التوافق, G5 الإصدار المحلي الموقّع, G6 قبول الأجهزة, G7 إغلاق ART/JNI/Retrace, G8 الإصدار البعيد الخاص, G10 إتاحة retrace و G11 الوثائق وتجربة الاستخدام -- كلها مكتملة, ولكل منها أدلة قابلة للمراجعة مرتبطة بـ SHA-256; أما البنود غير المؤشرة في G9 (النشر العام) و G12 (صيانة ترقيات المحرك) فلم تُنفذ. تعريف الإنجاز والأدلة لكل بند موجودة في:

- [فتح ROADMAP.md ذي قائمة التحقق](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/ROADMAP.md)

******

### سجل الإصدارات

******

# v0.3.1

###### 2026/12/03

* `إصلاح` عندما يختلف مظهر الإضافة عن مظهر النظام (مثل نظام فاتح والإضافة تتبع AutoJs6 الداكن) كان التشغيل البارد يعرض أولا وضع النظام ولغته ثم ينتقل إلى مظهر الإضافة. الآن تتذكر الإضافة آخر لغة ووضع ولون سمة في AutoJs6, فتستخدمها الشاشة الأولى للتشغيل البارد مباشرة; وفي Android 12 والإصدارات الأحدث تخبر النظام أيضا بمظهرها, لذا تستخدمه شاشة البدء مباشرة بدءا من التشغيل الثاني بعد التثبيت (في Android 11 والإصدارات الأقدم تبقى شاشة البدء تتبع النظام)
* `تحسين` إضافة تعليمات الاستخدام إلى مركز الإضافات في خمسة أقسام: البدء, والميزات الرئيسية, والاستخدام في السكربتات, والمتطلبات, والأسئلة الشائعة
* `تحسين` استبدال الروابط التي تشير إلى autojs6.com بعناوينها على GitHub (ينتهي النطاق في مارس 2027)

# v0.3.0

###### 2026/10/04

* `تحسين` تستخدم أيقونات مركز الملحقات الأحجام والمواضع والصور الفاتحة والداكنة والخلفيات الدائرية المعدلة في Icon Studio مع الاحتفاظ بالمصادر والمعلمات لإعادة إنتاجها

# v0.3.0-provider-dev

###### 2026/10/05

* `تحسين` يعمل R8 Compiler كإضافة AutoJs6 دون مدخل في المشغل. اختر المترجم وفعله من AutoJs6. تبقى خدمة الترجمة وبيانات التطبيق الحالية محفوظة.
* `تحسين` توحيد الحجم البصري لأيقونات مركز الإضافات مع خلفيات شفافة ورسومات بالأبيض والأسود أو بتدرجات رمادية محايدة
* `تحسين` تستخدم أيقونات معلومات التطبيق في Android صور Icon Studio وخلفياته الفاتحة والداكنة مع الحفاظ على الصور الشفافة في مركز الملحقات وخيارات المشغل الحالية

##### إصدارات أخرى

* [CHANGELOG-ar.md](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/app/src/main/assets/doc/CHANGELOG-ar.md)

******

### البناء

******

```powershell
.\gradlew.bat :app:assembleDebug
```

بناء الإصدار:

```powershell
.\gradlew.bat :app:assembleRelease
```

يتطلب البناء JDK 17 أو أحدث (يُنصح بـ 21) و Android SDK Platform 36: يتحقق سكربت البناء بايتًا ببايت من `platforms/android-36/android.jar` ويضمّنه كأصل مكتبة المترجم, ويتوقف عند أي اختلاف. minSdk الحالي 24 و targetSdk هو 37.

يأتي ABI البروتوكول من ملفات AAR العقدية المجمّدة 0.1.0 داخل المستودع (تحت `plugin-api/r8-compiler-api/releases/0.1.0/`)؛ يستهلك التطبيق بايتات هذه الملفات لا مشاريعها المصدرية:

```text
protocol-wire-api-0.1.0.aar
r8-compiler-api-0.2.0.aar
```

يُجلب المترجم من Maven بوصفه R8 8.13.17 مثبَّتًا. تستخدم الإصدارات الرسمية سكربتات النشر والتحقق تحت `scripts/` (مجلد إصدارات محلي append-only, وبناءات قابلة لإعادة الإنتاج بلقطتين, وتحقق لكل بوابة)؛ أما للتصحيح اليومي فتكفي أوامر Gradle أعلاه.

******

### الترخيص

******

الكود المصدري للمشروع مرخّص بموجب MPL-2.0. يبقى R8 وسائر مكونات الأطراف الثالثة خاضعة لتراخيصها الخاصة.

******

### تخطيط الموارد

******

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/assets/doc/CHANGELOG-*.md
```

يولد `.python/generate_markdown.py` الوثائق بعشر لغات من JSON: ملفات README في `.readme/` وسجلات التغييرات في `app/src/main/assets/doc/`, ويبقى `README.md` بالصينية المبسطة وحده في الجذر. عدل مصادر JSON ثم أعد توليد Markdown.

للتحقق من أن كل ملفات Markdown المولّدة تطابق مصادرها دون تعديل مساحة العمل، شغّل:

```powershell
python .python/generate_markdown.py --check
```

******

### الروابط

******

- توثيق AutoJs6: https://supermonster003.github.io/AutoJs6-Documentation
- مشروع R8: https://r8.googlesource.com/r8
- ملحق DEX Compiler (D8): https://github.com/SuperMonster003/AutoJs6-Plugin-DEX-Compiler
- صفحة الإصدارات: https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/releases


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/docs/16kb.md)
