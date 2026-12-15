# LUMORA — instructions for the coding agent

Read this file and the full README before changing code. The folder `reference/screenshots/` contains the user's ClassFlow reference screenshots. Use them as visual references, not as permission to copy ClassFlow branding or assets. The desired LUMORA look is at least as polished: deep navy background, layered blue panels, vivid violet/purple accent, large readable typography, generous spacing, soft rounded corners, and the colorful free-day widget with flowing gradient/wave-like shapes.

## Highest-priority task: finish the Android home-screen widgets
A first real Android AppWidget implementation has been added. Inspect and improve it rather than replacing it with a fake in-app preview. Files:
- `app/src/main/java/com/lumora/app/widget/LumoraWidgetProvider.kt`
- `app/src/main/res/xml/lumora_widget_info.xml`
- `app/src/main/res/layout/widget_2x2.xml`
- `app/src/main/res/layout/widget_4x2.xml`
- `app/src/main/res/layout/widget_2x4.xml`
- `app/src/main/res/layout/widget_4x4.xml`

The widget must support all four requested shapes/sizes: **2×2, 4×2 (wide), 2×4 (tall), and 4×4 (large)**. The provider should select a suitable layout using actual AppWidget size options and respond to resizing. All layouts must open the app when tapped. Keep the colorful ClassFlow-inspired free-day card style: purple-to-blue gradient, rounded corners, clear state label, “Сегодня уроков нет”, a large central dash/ring or equivalent visual, and a short supportive line. The user's favorite reference is the large gradient card on the phone home screen.

Important: the current widget layout texts are starter empty-state content, not live schedule data. Connect widgets to the same persistent schedule repository as the app when it exists. Do not claim that a hard-coded empty state is live data. When lessons exist, show current lesson and countdown; outside lesson time, show next lesson and its start time; when the day has no lessons, show the free-day design. Update after schedule edits and at appropriate time boundaries, respecting Android background limits. Persist widget style/color preferences and apply them to every installed widget. Ensure all four layouts remain readable at their actual minimum sizes.

## Product requirements
- Product name: LUMORA. Use the existing chosen orbit/star logo direction; do not invent a schoolbook logo.
- Modern school planner for a broad audience, no mandatory registration.
- Main areas: Home, Schedule, Tasks, Calendar, More/settings.
- Local schedule editing and persistent storage; subjects, start/end time, room, teacher, weekday; multiple days; add/edit/delete; copy day; clear day.
- OCR/photo/PDF/CSV/XLSX import with a review-and-correct step before saving. Never fabricate recognized data.
- Diary integrations only through genuinely available official/authorized APIs or OAuth. Never ask for diary passwords or pretend a sync succeeded.
- Tasks, notes, calendar events, backpack checklist, and useful study statistics.
- Lumi voice helper uses Android speech recognition and TextToSpeech, only listens after a user action, no API key or mandatory account.
- Configurable notifications for lesson/break/task reminders, respecting Android permissions and background restrictions.
- Themes: light/dark, violet default accent plus blue/green/pink/custom, rounded-corner setting, widget themes and preview. Controls must actually work.
- Offline operation for local schedule, notes and tasks.

## Engineering rules
1. Inspect the existing project and run a build before major refactoring.
2. Use Kotlin, Jetpack Compose, Material 3, Room, DataStore, Coroutines/Flow where appropriate. Keep code modular; do not put the entire app in one file.
3. Keep user data persistent. Do not use transient `remember` state as the only storage for schedule data.
4. Every visible button must work. Mark unfinished integrations honestly; no fake controls or fabricated data.
5. Add tests for schedule calculations and widget layout selection where practical.
6. Build a debug APK with `./gradlew assembleDebug`, fix all compilation/resource errors, and report only verified results.
7. Preserve existing reference screenshots and useful files. Do not delete project files without a reason.
8. Work in small phases and continue implementation after planning; report what is genuinely complete and what remains.


## Новое требование: базовое расписание и виджеты

Прочитай `BASE_SCHEDULE_AND_WIDGETS.md`, `reference/data/base_schedule.json` и изучи `reference/base_schedule.png`. Это подтверждённое пользователем базовое расписание для начального заполнения LUMORA. Используй его как редактируемый стартовый шаблон, сохраняя точные предметы и время. Не придумывай кабинеты/учителей. Название «ИИИИБ» в среду сохранено как на изображении и требует уточнения, не исправляй его самостоятельно.

Реализуй и проверь четыре размера Android AppWidget: 2×2, 2×4, 4×2 и 4×4. Их поведение и дизайн описаны в `BASE_SCHEDULE_AND_WIDGETS.md`. Большой 4×4 должен быть особенно похож по композиции на присланный ClassFlow-виджет: цветной градиент, волны, статус дня, большой таймер и следующий урок. Все размеры должны читать данные из общего хранилища расписания, обновляться при его изменении и корректно показывать состояние «Сегодня уроков нет».
