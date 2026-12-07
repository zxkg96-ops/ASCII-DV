# Быстрый фикс сборки ASCII DV

Ошибка сборки:

    MainActivity.kt:8:29 Unresolved reference 'AsciiDVGlassTheme'
    MainActivity.kt:16:17 Unresolved reference 'GlassAppShell'

Импорты в `MainActivity.kt` есть, а самих файлов с этими объявлениями в
скомпилируемом source set нет. Поэтому файлы материала нужно положить в
`app/src/main/java/com/asciidv/`.

## Что сделать

1. Распакуйте этот пакет в корень репозитория (рядом с `app/`):

   ```
   ASCII-DV/
   ├── app/
   ├── ascii-dv-fix/      ← сюда
   └── ...
   ```

2. Запустите:

   ```bash
   bash ascii-dv-fix/install-glass.sh
   ```

   Скрипт скопирует `glass/` и `ui/` в `app/src/main/java/com/asciidv/`,
   удалит остатки демо-версии (`com/example/liquidglass/`), если они туда
   попали, проверит результат и сделает коммит.

3. Запушьте:

   ```bash
   git push
   ```

   Или одной командой: `bash ascii-dv-fix/install-glass.sh` с переменной
   `PUSH=1` — тогда скрипт запушит сам.

4. Проверьте локально перед пушем:

   ```bash
   ./gradlew :app:compileDebugKotlin
   ```

## Если файлы уже лежали, но в другом месте

Обычная ошибка — распаковать архив целиком, и тогда появляется путь
`app/src/main/java/com/asciidv/app/src/main/java/com/asciidv/`. Gradle такой
каталог не компилирует. Проверьте:

```bash
find . -name GlassTheme.kt
```

Должно быть ровно одно совпадение:
`app/src/main/java/com/asciidv/ui/theme/GlassTheme.kt`.
