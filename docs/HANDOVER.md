# Handover — Azkar

The source ZIP was `Azkar-main.zip` from the user's Library.

This development pass introduces the first actual UI layer:
- `MainActivity.kt`: Arabic home, sample dhikr cards, target/progress, appearance sheet, settings dialog.
- `AzkarWidget.kt` and `AzkarWidgetReceiver.kt`: initial Glance widget.
- `res/xml/azkar_widget_info.xml`: launcher widget metadata.
- `res/values/strings.xml`: app/widget strings.

Important: this is a development package, not a verified release. Run the Android Build workflow first. If it fails, use the exact compiler output to fix the code before installation.

Device targets: Samsung S25 Ultra and Android tablet. HarmonyOS native widget implementation remains a separate ArkTS/ArkUI task.
