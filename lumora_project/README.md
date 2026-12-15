# LUMORA — Android school planner starter

LUMORA is an independent Android school-organizer project. The visual direction is inspired by the supplied ClassFlow screenshots: midnight/navy surfaces, violet accent, soft rounded cards, large readable time/status and a colorful gradient free-day widget. LUMORA must keep its own identity and orbit/star logo direction.

## Open and build
1. Extract the ZIP archive.
2. Open the extracted `lumora_project` folder in Android Studio (`File → Open`).
3. Let Android Studio sync Gradle. Use JDK 17 and install the Android SDK requested by the project if prompted.
4. Run the app on an Android device/emulator, or build with `./gradlew assembleDebug`.
5. The debug APK is normally created at `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions is configured in `.github/workflows/build-apk.yml`. Upload the extracted project files to a GitHub repository; do not upload only the ZIP as a single file. After pushing to the default branch, open the repository's Actions tab, open the latest successful workflow run, and download the `LUMORA-debug-apk` artifact.

## Android home-screen widgets
A native Android AppWidget provider is included with four responsive layouts:
- 2×2 compact;
- 4×2 wide;
- 2×4 tall;
- 4×4 large.

Add a widget by long-pressing an empty area of the Android home screen, opening Widgets, finding LUMORA, and dragging the desired size to the home screen. Resize it if the launcher allows. Tapping the widget opens LUMORA.

The included widget layouts currently show a designed free-day/empty-state sample. They are a real AppWidget implementation, but they are not yet connected to a persistent timetable. The coding agent must connect them to the app's shared schedule data and implement current/next lesson countdown states before calling them fully data-driven.

## Reference materials
`reference/screenshots/` contains the user's supplied ClassFlow screenshots. `PROJECT_NOTES_FOR_AGENT.md` contains detailed product requirements and explicit widget implementation instructions. If the original `classflow.apk` is available, place it at `reference/classflow.apk` for inspection. Do not claim complete APK source recovery: an APK is a compiled package, not the original source project.

## Current status
This is a starter project, not a finished production app. Verify the Gradle build and complete the remaining app features, persistence, real timetable calculations, widget data binding, OCR, tests and release preparation.


## Базовое расписание и виджеты

См. `BASE_SCHEDULE_AND_WIDGETS.md`. Изображение и структурированные данные базового расписания находятся в `reference/base_schedule.png` и `reference/data/base_schedule.json`. Подробности четырёх размеров виджетов: 2×2, 2×4, 4×2 и 4×4 — в том же документе.


## Анимации и заставка (v3)
- `ui/Splash.kt` — заставка при входе в стиле моушн-графики (Alight Motion): косые цветные «шторки», прорисовка кольца и орбиты логотипа, звезда с перелётом, вспышка, искры, буквы LUMORA выпрыгивают по очереди, блик, выход круглой «диафрагмой». Тап по экрану — пропуск. Если в системе выключены анимации, заставка не показывается.
- `ui/Motion.kt` — общие эффекты: `staggerIn` (каскадное появление блоков), `bouncyClick` (упругое нажатие), `AuroraBackground` (плывущие туманности), `WaveLayer` (волны в карточке «свободный день»), `OrbitRing` (вращающееся кольцо).
- Плавные переходы между вкладками, перетекание цветов при смене темы/акцента, прыгающие иконки меню, живые часы с «перекатывающимися» цифрами.
- На экране «Оформление» переключатель «Анимации» реально включает и выключает эффекты.
- Предпросмотр виджета теперь действительно меняется при выборе стиля.
- Расписание и данные виджетов по-прежнему стартовые (не подключены к хранилищу) — анимации этого не меняют.
