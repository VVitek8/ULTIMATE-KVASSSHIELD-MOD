# Emote Mod (NeoForge 1.21.1) — подробная инструкция

## Что делает мод
1. Кнопка **G** (меняется в Настройки → Управление → «Emote Mod») выбирает **что-то одно случайно**: звук из папки `emotemod/sounds` ИЛИ эмоцию из папки `emotemod/emotes` (50/50; если одна из папок пуста — берётся другая).
2. Игрок с ником `jabarababba` уменьшается до роста 1 блок (модель + хитбокс + камера).

## Где лежат файлы, которые ты правишь
Папка **`emotemod/`** создаётся сама рядом с `mods/` (то есть `.minecraft/emotemod/`):

```
.minecraft/
  mods/            <- сюда jar мода
  emotemod/
    sounds/        <- звуки *.ogg
    emotes/        <- эмоции *.json (формат Emotecraft)
```

**Добавить/убрать звук или эмоцию** = положить/удалить файл. Затем в игре выполни команду `/emotemod reload` (перечитывает эмоции и звуки; экран на пару секунд «подвиснет» — это перезагрузка ресурсов, как F3+T). Перезапускать игру не нужно.

Команда `/emotemod list` показывает путь к папке и что найдено.

### Звуки
- Формат только **.ogg (Vorbis)**. Лучше моно (стерео-звук не будет затухать с расстоянием).
- Конвертация из mp3/wav (нужен ffmpeg): `ffmpeg -i input.mp3 -ac 1 -c:a libvorbis output.ogg`  
  или через Audacity: Файл → Экспорт → OGG Vorbis.
- Имя файла: лучше латиница/цифры/`_`. Заглавные буквы и странные символы мод заменит сам (`Мой Звук.ogg` → `___.ogg`, так что называй понятно: `jaba_laugh.ogg`).

### Эмоции
- Формат **Emotecraft `.json`** (бинарные `.emotecraft` не поддерживаются).
- Где взять: свои — Blockbench + плагин Emotecraft (экспорт в JSON); готовые — сообщество Emotecraft (Discord), любые `.json` эмоции из папки `.minecraft/emotes/`.
- Если в файле несколько анимаций, берётся первая.
- Имя эмоции = имя файла без `.json`.

### Важно про мультиплеер / LAN
- Выбор случайного делает **сервер** (хост). Он смотрит в **свою** папку `emotemod`.
- Звуки/эмоции проигрываются у игрока только если **такой же файл лежит и у него** в `emotemod/…`. Поэтому всем друзьям отправь одну и ту же папку `emotemod`.
- Мод должен стоять и на сервере/хосте, и у всех игроков. PlayerAnimator нужен только клиентам.

---

## Часть A. Запуск готового мода в игре (для игры)
1. Установи **Java 21** (Temurin 21: https://adoptium.net).
2. Установи **NeoForge для Minecraft 1.21.1** (с https://neoforged.net: выбери 1.21.1 → скачай installer → запусти → «Install client»). Запусти игру один раз с профилем NeoForge и закрой.
3. Скачай **PlayerAnimator by KosmX** для 1.21.1 NeoForge (Modrinth/CurseForge, проект «playerAnimator», файл вида `player-animation-lib-forge-2.0.x+1.21.1.jar`).  
   ⚠ Это **не** «Player Animation Library» от ZigyTheBird — у них разные mod id, нам нужен именно KosmX (mod id `playeranimator`).
4. Положи в `.minecraft/mods/`: `emotemod-1.1.0.jar` + jar PlayerAnimator. (Сам Emotecraft не обязателен; ставь, если хочешь просматривать/делать эмоции в его меню.)
5. Запусти игру → зайди в мир → нажми **G**.
6. Положи свои файлы в `.minecraft/emotemod/sounds` и `.../emotes`, выполни `/emotemod reload`.

---

## Часть B. Сборка мода из исходников
1. Установи **JDK 21** и **IntelliJ IDEA Community** (https://www.jetbrains.com/idea/).
2. В архиве нет Gradle wrapper. Получи его одним из способов:
   - **Способ 1 (проще):** скачай официальный шаблон MDK для 1.21.1 (репозиторий *NeoForgeMDKs/MDK-1.21.1-ModDevGradle* на GitHub → Code → Download ZIP) и скопируй из него в папку проекта: папку `gradle/` и файлы `gradlew`, `gradlew.bat`.
   - **Способ 2:** если установлен Gradle (8.8+): в папке проекта выполни `gradle wrapper --gradle-version 8.10.2`.
3. IntelliJ: File → Open → выбери папку `emotemod` → дождись импорта Gradle (первый раз качает много, нужен интернет). В Project Structure → SDK должен быть JDK 21.
4. Проверка в dev-клиенте: Gradle → Tasks → `neoforge` → `runClient` (или в терминале `./gradlew runClient`).  
   Клиент запускается **с ником jabarababba** (задано в `build.gradle`), так что сразу увидишь уменьшение. Папка `emotemod` в dev-режиме создаётся в `run/emotemod/`.
5. Сборка jar: `./gradlew build` → файл `build/libs/emotemod-1.1.0.jar` → в `.minecraft/mods/`.

Если Gradle не находит версию NeoForge — в `gradle.properties` поставь актуальную `neo_version=21.1.xxx` (последние см. https://projects.neoforged.net/neoforged/neoforge). Если не находится PlayerAnimator — проверь `player_anim` в том же файле по https://maven.kosmx.dev/dev/kosmx/player-anim/.

---

## Если что-то не работает
| Симптом | Причина / решение |
|---|---|
| Игра не стартует: «playeranimator is not installed» | Не положил jar PlayerAnimator (KosmX) в mods. |
| Нажимаю G — ничего | Папки пусты (над хотбаром появится сообщение), либо кнопка G занята — смени в управлении. |
| Звук не играет | Файл не .ogg Vorbis; не выполнил `/emotemod reload`; у слушающего нет этого файла. Смотри `logs/latest.log`, ищи `emotemod`. |
| Эмоция не играет | Файл не Emotecraft-JSON; в логе `no emote '...' in local folder` — у игрока нет файла. |
| Ошибка компиляции в `AnimBridge.java` | Версия PlayerAnimator отличается от той, под которую я писал; весь контакт с его API собран в этом одном файле. |
| Размер jabarababba не меняется | Ник должен совпадать точно (регистр важен); мод нужен на сервере. |

## Что НЕ проверено
Я не мог собрать и запустить проект. Самые вероятные места для мелких правок: импорты/вызовы PlayerAnimator в `client/AnimBridge.java` и создание пака в `client/SoundPack.java`. Скопируй ошибку компилятора — поправлю.
