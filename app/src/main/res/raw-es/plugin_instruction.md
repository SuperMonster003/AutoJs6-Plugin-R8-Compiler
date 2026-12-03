R8 Compiler compila archivos JAR para `runtime.loadJarWithR8()` en AutoJs6: usa R8 8.13.17 en un proceso independiente para convertir un JAR en DEX con la configuración release completa (eliminación de código sin usar, optimización y ofuscación). No tiene pantallas y solo sirve a este método; `runtime.loadJar()` no pasa por este plugin.

### Primeros pasos

1. Compruebe que este plugin está activado en el Centro de plugins de AutoJs6.
2. Abra "Opciones del desarrollador" en AutoJs6: están en la categoría "Desarrollador" de la página de configuración, o mantenga pulsado el icono de la aplicación en la página "Sobre la aplicación y el desarrollador".
3. Toque "Provider R8 full-release explícito", elija la entrada de este plugin (que empieza por `io.github.supermonster003.autojs6.plugin.r8compiler`) y confirme.
4. Prepare el JAR y un archivo de reglas keep, y llame a `runtime.loadJarWithR8()` en un script; vea el ejemplo más abajo.

### Funciones principales

- **Compilación release completa**: elimina el código sin usar, optimiza el bytecode y ofusca los nombres, así que el resultado es más pequeño y más difícil de descompilar.
- **Sin repliegue silencioso**: una compilación fallida informa de un error en lugar de pasar a una compilación D8 normal; siempre que la carga tenga éxito, el resultado ha pasado por el procesamiento R8 completo.
- **Exportación de informes**: los informes mapping, seeds, usage y otros se pueden exportar a un directorio para restaurar después las pilas de llamadas ofuscadas.
- **Proceso independiente**: la compilación se ejecuta en el proceso de este plugin, así que los errores no afectan a AutoJs6.
- **Caché de resultados**: los resultados se guardan en caché tras la verificación de AutoJs6, y volver a cargar la misma entrada evita compilar de nuevo.

### Uso en scripts

Las reglas keep son obligatorias e indican a R8 qué clases y miembros conservan su nombre. Tras la carga, importe las clases conservadas por su nombre:

```js
runtime.loadJarWithR8(
    "./libs/example.jar",
    ["./rules/example-keep.pro"],
);

importClass(example.EntryPoint);
console.log(EntryPoint.run());
```

Las reglas keep usan la sintaxis de ProGuard; por ejemplo, esta regla conserva todas las clases públicas y todos los miembros públicos del paquete `example`:

```
-keep public class example.** {
    public *;
}
```

- Para exportar los informes, pase como último argumento un directorio que aún no exista, por ejemplo `runtime.loadJarWithR8(jar, rules, "./r8-report")`; después el directorio contiene `mapping.txt`, `seeds.txt`, `usage.txt` y `retrace-metadata.bin`.
- Cuando el JAR hace referencia a clases que no contiene (por ejemplo, stubs de algunas API), pase un array de classpath de compilación como tercer argumento; esos JAR solo se usan para compilar y no se cargan.
- Los archivos de reglas deben ser texto UTF-8; se rechazan las reglas con `-include`, entrada o salida de archivos u opciones de impresión (como `-printmapping`).
- Solo se ejecuta una compilación a la vez, y una compilación dura como máximo 120 segundos de forma predeterminada.

### Requisitos

- Android 7.0 o posterior y AutoJs6 6.8.0 o posterior.
- AutoJs6 y este plugin deben estar firmados con la misma firma; si las firmas difieren, este plugin no aparece en la lista de selección.
- Este plugin no necesita permisos de red ni de almacenamiento.

### Preguntas frecuentes

**Llamar a `runtime.loadJarWithR8()` falla de inmediato**

Este plugin está inactivo de forma predeterminada: selecciónelo primero en "Provider R8 full-release explícito" de las opciones del desarrollador. Una vez seleccionado, el mensaje de la excepción indica si fallaron las reglas, la compilación o la verificación.

**No se encuentran clases o métodos tras la carga**

Las clases y miembros que ninguna regla keep conserva se eliminan o se renombran. Conserve en las reglas las clases y miembros que usa el script y vuelva a cargar.

**Cómo desactivar este plugin**

En "Provider R8 full-release explícito", elija "Desactivado (runtime.loadJarWithR8 falla de forma cerrada)" y confirme. Después `runtime.loadJarWithR8()` falla de inmediato y los demás scripts no se ven afectados.

**Volver a la compilación normal cuando falla la compilación**

Este plugin nunca recurre a otra compilación por sí solo. Si lo necesita, capture la excepción en el script y luego llame a `runtime.loadJar()`.

Todas las sobrecargas están en [Documentación de AutoJs6 > Runtime](https://supermonster003.github.io/AutoJs6-Documentation/#/runtime), la escritura de reglas en la [guía práctica de reglas keep](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler/blob/master/docs/keep-rules-guide.md); más información en la [página del proyecto](https://github.com/SuperMonster003/AutoJs6-Plugin-R8-Compiler).
