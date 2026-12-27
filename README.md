# RestyVisuals для Minecraft 1.21.11 (этап 1)

## Сборка на Windows
1. Установи JDK 21: https://adoptium.net (Temurin 21).
2. Распакуй проект в папку без русских букв в пути, например C:\dev\RestyVisuals.
3. Запусти build.bat. Первый раз идёт долго: скачивается Minecraft и инструменты.
4. Готовый мод: build\libs\RestyVisuals-2.0.0.jar (не файл с -sources).

Если ошибка, пришли build-log.txt.

## Сборка без установки (GitHub)
Загрузи содержимое папки в репозиторий (вместе с папкой .github). Во вкладке Actions
появится сборка, готовый jar лежит в её Artifacts.

## Установка
Fabric Loader 0.20.1 и Fabric API для 1.21.11, затем jar в папку mods.
Меню: правый Shift. ЛКМ - включить, ПКМ - настройки, колёсико (нажатие) - назначить клавишу.

## Уже перенесено (переписано заново)
Меню, редактор позиций HUD, сохранение настроек, Watermark, Armor HUD, Inventory HUD,
Potions, Target HUD, Crosshair, Full Bright, Sprint, Zoom.

## Пока не перенесено
Частицы, следы, круги прыжка, China Hat, Target ESP, цвет удара и звуки, свои руки и анимации,
шрифты и шейдеры старого меню, метки, друзья и остальные утилиты.
