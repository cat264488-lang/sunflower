# Українська пшениця (modid: `fermebos`) - Minecraft 1.20.4, NeoForge 20.4.253

Мод на основі шаблону `fermebos-template-1_20_4`. Java 17+, ModDevGradle, Parchment-мапінги (Mojang names).

> ВАЖЛИВО: проєкт написано без доступу до Minecraft/NeoForge (у середовищі розробки немає мережі), тому
> **жодного разу не збирався й не запускався**. Перевірено лише: усі JSON валідні, PNG/NBT згенеровані й
> розпарсені, увесь Java-код проходить синтаксичний розбір (javac). Перша збірка на вашому ПК може показати
> кілька невідповідностей API - див. розділ «Де найімовірніші помилки».

## 1. Структура
```
build.gradle, gradle.properties, settings.gradle, gradlew*   - збірка (з шаблону; mod_name змінено)
src/main/templates/META-INF/mods.toml                         - опис мода
src/main/java/com/example/examplemod/
  fermebos.java            головний клас, підключення реєстрів
  Config.java              конфіг (перезарядка/шкода особливої атаки коси)
  registry/                ModItems, ModBlocks, ModBlockEntities, ModEntities, ModEffects, ModFeatures,
                           ModBiomeSources, ModArmorMaterials, ModCreativeTabs
  item/                    FieldScytheItem (2 форми, широкий удар), WheatHoeItem (3x3), PoisonBreadItem,
                           FieldGuardianHatItem, GlintItem
  block/                   WheatStatueBlock (статуя 2 блоки) + BlockEntity
  entity/                  FieldGuardian (бос), HayMinion, HayBale (сніп), PoisonZone, SummonRitual
  effect/                  WheatBlightEffect («шкода з часом»)
  world/                   WheatOverlayBiomeSource (біом), WheatFieldFeature (пшениця), ModBiomes
  event/CommonEvents       ефекти броні, нічне бачення, відбиття снарядів матигою
  command/ModCommands      /fermebos toggle_scythe, /fermebos spawn_boss
  client/                  рендерери, моделі, смуга здоров'я боса, клавіша Shift+R
src/main/resources/assets/fermebos/   lang (uk_ua, en_us), models, blockstates, textures (28 PNG)
src/main/resources/data/fermebos/     рецепти, loot-таблиці, біом, структура комори (.nbt), теги
src/main/resources/data/minecraft/    світові пресети, loot пшениці (10% отруйна), теги біомів
tools/                    Python-скрипти, що згенерували текстури/моделі/комору (можна змінювати й запускати)
```

## 2. Відкрити в IntelliJ IDEA
1. Встановіть JDK 17 або новіший (Temurin 17/21).
2. IntelliJ: File -> Open -> виберіть папку проєкту (ту, де лежить `build.gradle`) -> "Trust Project".
3. Дочекайтеся імпорту Gradle (потрібен інтернет: завантажаться Minecraft, NeoForge, Parchment).
4. Запуск для тесту: у вікні Gradle -> Tasks -> neoForge -> `runClient`
   (або готова конфігурація "runClient" праворуч угорі).

## 3. Зібрати .jar
Термінал у папці проєкту: `gradlew build` (Windows) або `./gradlew build` (Linux/macOS).
Готовий файл: `build/libs/fermebos-1.0.0.jar`.

## 4. Запустити в Minecraft
1. Встановіть NeoForge 20.4.253 для Minecraft 1.20.4 (інсталятор з neoforged.net).
2. Покладіть `fermebos-1.0.0.jar` у `.minecraft/mods` (Windows: Win+R -> `%appdata%\.minecraft\mods`).
3. Запустіть профіль NeoForge. **Створіть НОВИЙ світ** (тип «За замовчуванням») - біом додається лише
   під час створення світу. Знайти біом: `/locate biome fermebos:wheat_fields`, комору: `/locate structure fermebos:wheat_barn`.

## 5. Як це працює
- **Біом «Пшеничні поля»**: обгортка над ванільним Overworld підміняє рівнини/ліси за шумом -> межі органічні,
  рельєф той самий (плавні переходи). Поля 10x10 з рядами пшениці; біля межі пшениця рідшає.
- **Комора** (80x80 блоків ≈ 5x5 чанків): комора 31x41 з горищем, силос, двір, 4 ділянки, криниця.
  У центрі - скриня з «Українською пшеницею», поруч статуя; у кутку стійл - скриня з матигою.
- **Виклик**: ПКМ по статуї предметом «Українська пшениця» (предмет не витрачається) -> 4 частини розлітаються,
  злітаються, туман із пшениці, бос формується (~5,5 с). Після перемоги статуя лишається п'єдесталом.
- **Бос**: 200 HP, 2 фази (перехід на 100 HP: капелюх підлітає й крутиться, візерунки, нова текстура),
  5 с «вікна» після кожної атаки, смуга здоров'я з обличчям (у 2 фазі - отруйна пшениця).
- **Трофеї**: рівно 3 злитки пшеніту, Коса Охоронця, Капелюх Охоронця (loot-таблиця entities/field_guardian.json).
- **Коса**: Shift+R перемикає форму (5 / 7+отруєння 3 с). Утримуйте ПКМ 2 с і відпустіть: широкий удар
  (вперед 3, ширина 5).
- **Матига**: 3x3 обробка землі; тримаючи її в руці, відбиваєте снопи боса, що летять.
- **Отруйна пшениця**: 10% шанс при зборі стиглого колоска (перевизначено loot ванільної пшениці).

## 6. Прийняті припущення (у ТЗ не було точних чисел)
- Шкода особливої атаки коси: 9 (отруйна форма 11 + отруєння 3 с); перезарядка 8 с (діапазон 5-10 с у `config/fermebos-common.toml`).
- Нагрудник/штани/чоботи пшеніту: 7/5/3 броні, міцність 1.0 (між залізом 6/5/2 і алмазом 8/6/3).
- Рецепт чобіт: `H H` / `HWH` (W - злиток пшеніту), нагрудник `H H`/`HWH`/`HHH`, штани `HHH`/`HWH`/`H H`.
- Отруйна зона: радіус 0.5 блока (≈1 блок завширшки), 2 с, ефект «Отруйна пшениця» (1 шкоди/с) на 5 с.
- Лікування від незламаного снопа: +8 HP за сніп, стеля - 50% максимуму (100 HP). Сніп, що промахнувся, лежить
  2,5 с (можна зламати) і летить до боса.
- Коса боса «завжди на спині»: під час удару вона перекидається через плече й повертається на спину.
- Shift+R реалізовано клієнтською командою `/fermebos toggle_scythe` (без власних мережевих пакетів).

## 7. Де найімовірніші помилки при першій збірці
1. `FoodProperties`/`Item.Properties`/`ArmorItem` - імена API 1.20.4: якщо компілятор скаржиться, пришліть текст помилки.
2. `WheatOverlayBiomeSource` (методи `codec()`, `collectPossibleBiomes()`, `getNoiseBiome`) - залежить від точної сигнатури BiomeSource у 1.20.4.
3. `data/fermebos/worldgen/biome/wheat_fields.json`: якщо гра пише «unknown feature id», видаліть цей id зі списку features.
4. Світ не створюється / «Feature order cycle»: у `wheat_fields.json` змініть порядок features у кроці 9 на ванільний.
5. Клавіша Shift+R: конструктор `KeyMapping` із модифікатором (NeoForge) - за потреби замініть на звичайну `R`.
