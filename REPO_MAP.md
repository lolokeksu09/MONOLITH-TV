# MONOLITH-TV — карта репозитория

Android TV HOME-лаунчер с навигацией с пульта. Карта охватывает основные точки входа ветки `main`.

## Где искать по задаче

| Задача | С чего начать |
|---|---|
| Главный экран и фокус | [LauncherScreen.kt](app/src/main/java/dev/monolith/tv/ui/LauncherScreen.kt) → [DockFocusPolicy.kt](app/src/main/java/dev/monolith/tv/ui/DockFocusPolicy.kt) → [DockFocusPolicyTest.kt](app/src/test/java/dev/monolith/tv/ui/DockFocusPolicyTest.kt) |
| Каталог и порядок приложений | [AppCatalog.kt](app/src/main/java/dev/monolith/tv/catalog/AppCatalog.kt) → [AppOrder.kt](app/src/main/java/dev/monolith/tv/catalog/AppOrder.kt) → [AppOrderTest.kt](app/src/test/java/dev/monolith/tv/catalog/AppOrderTest.kt) |
| Компоновка и проверка на BOXY | [TvLayoutSpec.kt](app/src/main/java/dev/monolith/tv/ui/TvLayoutSpec.kt) → [TvLayoutSpecTest.kt](app/src/test/java/dev/monolith/tv/ui/TvLayoutSpecTest.kt) → [ARCHITECTURE.md](docs/ARCHITECTURE.md) |

## Дерево ключевых файлов

- [.github/workflows/](.github/workflows)
- [app/src/](app/src)
  - [main/java/dev/monolith/tv/](app/src/main/java/dev/monolith/tv)
    - [catalog/](app/src/main/java/dev/monolith/tv/catalog)
      - [AppCatalog.kt](app/src/main/java/dev/monolith/tv/catalog/AppCatalog.kt)
      - [AppOrder.kt](app/src/main/java/dev/monolith/tv/catalog/AppOrder.kt)
      - [CatalogSnapshot.kt](app/src/main/java/dev/monolith/tv/catalog/CatalogSnapshot.kt)
    - [ui/](app/src/main/java/dev/monolith/tv/ui)
      - [DockFocusPolicy.kt](app/src/main/java/dev/monolith/tv/ui/DockFocusPolicy.kt)
      - [LauncherScreen.kt](app/src/main/java/dev/monolith/tv/ui/LauncherScreen.kt)
      - [TvLayoutSpec.kt](app/src/main/java/dev/monolith/tv/ui/TvLayoutSpec.kt)
  - [test/java/dev/monolith/tv/](app/src/test/java/dev/monolith/tv)
    - [catalog/AppOrderTest.kt](app/src/test/java/dev/monolith/tv/catalog/AppOrderTest.kt)
    - [catalog/CatalogSnapshotTest.kt](app/src/test/java/dev/monolith/tv/catalog/CatalogSnapshotTest.kt)
    - [ui/](app/src/test/java/dev/monolith/tv/ui)
      - [DockFocusPolicyTest.kt](app/src/test/java/dev/monolith/tv/ui/DockFocusPolicyTest.kt)
      - [TvLayoutSpecTest.kt](app/src/test/java/dev/monolith/tv/ui/TvLayoutSpecTest.kt)
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)
- [README.md](README.md)

## Как продолжить работу

Чтобы посмотреть остальные отслеживаемые файлы выбранной части проекта, выполните из корня:

```sh
git ls-files -- app/src/main/java/dev/monolith/tv/ui
```

Структура сверена с коммитом `1ce821442b93`. При продолжении в другой ревизии проверьте, какие пути добавились, исчезли или переехали:

```sh
git diff --name-status --diff-filter=ADR -M 1ce821442b93 HEAD
```

При переносе указанного файла или появлении нового основного модуля обновите его маршрут в этой карте вместе с изменением.
