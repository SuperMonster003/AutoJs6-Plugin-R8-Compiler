R8 Compiler compile les fichiers JAR pour `runtime.loadJarWithR8()` dans AutoJs6: il utilise R8 8.13.17 dans un processus séparé pour transformer un JAR en DEX avec la configuration release complète (suppression du code inutilisé, optimisation et obfuscation). Il n'a pas d'écran et ne sert que cette méthode; `runtime.loadJar()` ne passe pas par ce plugin.

### Prise en main

1. Vérifiez que ce plugin est activé dans le Centre des plugins d'AutoJs6.
2. Ouvrez "Les options du développeur" dans AutoJs6: elles se trouvent dans la catégorie "Développeur" de la page des réglages, ou appuyez longuement sur l'icône de l'application dans la page "A propos de l'application et du développeur".
3. Touchez "Provider R8 full-release explicite", choisissez l'entrée de ce plugin (qui commence par `io.github.supermonster003.autojs6.plugin.r8compiler`) et confirmez.
4. Préparez le JAR et un fichier de règles keep, puis appelez `runtime.loadJarWithR8()` dans un script; voir l'exemple ci-dessous.

### Fonctionnalités principales

- **Compilation release complète**: supprime le code inutilisé, optimise le bytecode et obfusque les noms; le résultat est plus petit et plus difficile à rétroconcevoir.
- **Aucun repli silencieux**: une compilation qui échoue signale une erreur au lieu de passer à une simple compilation D8; dès que le chargement réussit, le résultat est passé par le traitement R8 complet.
- **Export des rapports**: les rapports mapping, seeds, usage et autres peuvent être exportés dans un répertoire, pour restaurer plus tard les piles d'appels obfusquées.
- **Processus séparé**: la compilation s'exécute dans le processus de ce plugin; les erreurs n'affectent pas AutoJs6.
- **Cache des résultats**: les résultats sont mis en cache après vérification par AutoJs6, et recharger la même entrée évite une nouvelle compilation.

### Utilisation dans les scripts

Les règles keep sont obligatoires et indiquent à R8 quelles classes et quels membres gardent leur nom. Après le chargement, importez les classes conservées par leur nom:

```js
runtime.loadJarWithR8(
    "./libs/example.jar",
    ["./rules/example-keep.pro"],
);

importClass(example.EntryPoint);
console.log(EntryPoint.run());
```

Les règles keep utilisent la syntaxe ProGuard; par exemple, cette règle conserve toutes les classes publiques et tous les membres publics du package `example`:

```
-keep public class example.** {
    public *;
}
```

- Pour exporter les rapports, passez en dernier argument un répertoire qui n'existe pas encore, par exemple `runtime.loadJarWithR8(jar, rules, "./r8-report")`; le répertoire contient ensuite `mapping.txt`, `seeds.txt`, `usage.txt` et `retrace-metadata.bin`.
- Quand le JAR fait référence à des classes qu'il ne contient pas (par exemple les stubs de certaines API), passez un tableau de classpath de compilation en troisième argument; ces JAR ne servent qu'à la compilation et ne sont pas chargés.
- Les fichiers de règles doivent être du texte UTF-8; les règles contenant `-include`, des entrées ou sorties de fichiers ou des options d'impression (comme `-printmapping`) sont refusées.
- Une seule compilation s'exécute à la fois, et une compilation dure au plus 120 secondes par défaut.

### Prérequis

- Android 7.0 ou version ultérieure et AutoJs6 6.8.0 ou version ultérieure.
- AutoJs6 et ce plugin doivent être signés avec la même signature; sinon, ce plugin n'apparaît pas dans la liste de sélection.
- Ce plugin n'a besoin d'aucune autorisation réseau ni de stockage.

### Questions fréquentes

**L'appel de `runtime.loadJarWithR8()` échoue immédiatement**

Ce plugin est inactif par défaut: sélectionnez-le d'abord sous "Provider R8 full-release explicite" dans les options du développeur. Une fois sélectionné, le message de l'exception indique si l'échec vient des règles, de la compilation ou de la vérification.

**Des classes ou des méthodes sont introuvables après le chargement**

Les classes et membres qu'aucune règle keep ne conserve sont supprimés ou renommés. Conservez dans les règles les classes et membres utilisés par le script, puis rechargez.

**Désactiver ce plugin**

Sous "Provider R8 full-release explicite", choisissez "Désactivé (runtime.loadJarWithR8 échoue sans repli)" et confirmez. Ensuite `runtime.loadJarWithR8()` échoue immédiatement, sans effet sur les autres scripts.

**Revenir à une compilation simple en cas d'échec**

Ce plugin ne se replie jamais de lui-même. Si nécessaire, interceptez l'exception dans le script, puis appelez `runtime.loadJar()`.

Toutes les surcharges sont décrites dans [Documentation d'AutoJs6 > Runtime](https://supermonster003.github.io/AutoJs6-Documentation/#/runtime), l'écriture des règles dans le [guide pratique des règles keep](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/docs/keep-rules-guide.md); pour plus d'informations, voir la [page du projet](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler).
