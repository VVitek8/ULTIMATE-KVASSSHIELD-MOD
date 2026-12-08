# Emote Mod (NeoForge 1.21.1) — инструкция

## Что делает мод
1. Кнопка **G** (Настройки → Управление → «Emote Mod») выбирает **что-то одно случайно**: звук ИЛИ эмоцию (50/50; если чего-то нет — берётся то, что есть).
2. Игрок с ником `jabarababba` уменьшается: в приседе ему самую малость не хватает высоты, чтобы пролезть в проём в 1 блок (высота в приседе 1.02, стоя ≈ 1.22). Ползком (поза плавания) он пролезет, как и любой игрок.
3. Эмоция прерывается, если игрок пошёл, прыгнул или присел (иначе зацикленные эмоции шли бы вечно).

## Где лежат звуки и эмоции — ВНУТРИ мода
Файлы лежат в исходниках и попадают в jar, поэтому у всех, у кого стоит один и тот же jar, всё совпадает и синхронизируется:

```
src/main/resources/assets/emotemod/
  sounds/   <- сюда *.ogg
  emotes/   <- сюда *.json (формат Emotecraft)
```

- Имена файлов: **только строчные латинские буквы, цифры, `_ - .`** (`jaba_laugh.ogg`, `wave_big.json`). Иначе сборка остановится с понятной ошибкой.
- Больше ничего писать не нужно: при сборке Gradle сам создаёт `sounds.json` и списки файлов, а мод сам регистрирует каждый звук.
- Добавил/удалил файл → пересобери (`./gradlew runClient` или `./gradlew build`) и раздай всем новый jar.
- Звуки: только **.ogg (Vorbis)**, лучше моно. Конвертация: `ffmpeg -i in.mp3 -ac 1 -c:a libvorbis out.ogg` или Audacity → Экспорт → OGG.
- Эмоции: Emotecraft `.json`. Как их делать и где брать готовые — в `ANIMATIONS_GUIDE_RU.md`.
- Запускай и собирай **через Gradle** (не кнопкой Run в IDE напрямую), иначе списки не сгенерируются.

---

## Часть A. Установить готовый мод и играть
1. **Java 21** (Temurin 21: https://adoptium.net).
2. **NeoForge 1.21.1** (https://neoforged.net → 1.21.1 → installer → Install client). Один раз запусти игру с профилем NeoForge и закрой.
3. **PlayerAnimator by KosmX** для 1.21.1 NeoForge (Modrinth/CurseForge, файл вида `player-animation-lib-forge-2.0.x+1.21.1.jar`).  
   ⚠ Это **не** «Player Animation Library» от ZigyTheBird — нужен именно KosmX (mod id `playeranimator`).
4. В `.minecraft/mods/` положи `emotemod-1.2.0.jar` и jar PlayerAnimator. Сам Emotecraft не обязателен (но пригодится для тестирования эмоций).
5. **Мод должен стоять у всех игроков и на сервере/хосте.** PlayerAnimator нужен только клиентам.
6. Зайди в мир, нажми **G**.

## Часть B. Собрать из исходников
1. **JDK 21** и **IntelliJ IDEA Community**.
2. В архиве нет Gradle wrapper. Получи его:
   - **Способ 1:** скачай официальный MDK для 1.21.1 (GitHub: *NeoForgeMDKs/MDK-1.21.1-ModDevGradle* → Code → Download ZIP) и скопируй в проект папку `gradle/` и файлы `gradlew`, `gradlew.bat`.
   - **Способ 2:** если есть Gradle 8.8+: `gradle wrapper --gradle-version 8.10.2` в папке проекта.
3. IntelliJ: File → Open → папка `emotemod` → дождись импорта Gradle (нужен интернет). SDK: JDK 21.
4. Положи свои `.ogg` и `.json` в папки выше.
5. Проверка: `./gradlew runClient`. Клиент стартует с ником **jabarababba** (задано в `build.gradle`), сразу видно уменьшение. В консоли будет строка `emotemod: звуков N, эмоций M`.
6. Сборка: `./gradlew build` → `build/libs/emotemod-1.2.0.jar`.

Если Gradle не находит версию NeoForge/PlayerAnimator — поправь `neo_version` / `player_anim` в `gradle.properties` (актуальные: https://projects.neoforged.net/neoforged/neoforge и https://maven.kosmx.dev/dev/kosmx/player-anim/).

## Если что-то не работает
| Симптом | Причина / решение |
|---|---|
| «playeranimator is not installed» | Нет jar PlayerAnimator (KosmX) в mods. |
| Нажимаю G — над хотбаром сообщение «в моде нет ни звуков, ни эмоций» | Папки пусты или собирал не через Gradle. |
| Сборка падает: «плохое имя файла» | Переименуй файл по правилам выше. |
| Звук не слышно | Не .ogg Vorbis; не пересобрал после добавления; мод не совпадает у слушающего. |
| Эмоция не играет | Файл не Emotecraft-JSON; в `logs/latest.log` ищи `emotemod`. |
| Ошибка компиляции в `AnimBridge.java` | Другая версия PlayerAnimator; весь контакт с его API собран в этом файле. |
| Размер не меняется | Ник должен совпадать точно (регистр важен); мод нужен на сервере. |

## Что НЕ проверено
Я не мог собрать и запустить проект. Самые вероятные места для мелких правок: `client/AnimBridge.java` (API PlayerAnimator) и Gradle-задача `generateEmoteModData` в `build.gradle`. Пришли текст ошибки — поправлю.
