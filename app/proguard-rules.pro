# Wateri release rules (R8 full mode, the AGP 9 default).
#
# Everything else is covered by the consumer rules that ship inside the libraries, checked against
# app/build/outputs/mapping/release/configuration.txt and a release smoke walk on a phone:
# - Hilt / Dagger: generated components and entry points are referenced directly, no reflection.
# - Room: keeps `RoomDatabase` subclasses' no-arg constructors (`WateriDatabase_Impl`).
# - kotlinx-serialization: keeps `Companion.serializer()` of every @Serializable class (backup JSON,
#   DataStore JSON, navigation routes). JSON keys come from the generated descriptors, not from the
#   (renamed) field names, so backups stay readable across builds.
# - WorkManager: keeps worker names and constructors (`WidgetRefreshWorker` is created by HiltWorkerFactory).
# - Activities, receivers, providers and Glance widget receivers are kept through the manifest.
# - Raw sounds are addressed as android.resource://<pkg>/raw/<name>; the resource table keeps their
#   names (only file paths are shortened), and every sound is also referenced through R.raw.
#
# Before adding a rule, decode the crash with mapping.txt (retrace) and keep only what is reached
# by reflection.

# Glance runs `actionRunCallback<T>()` by creating T from its class name with the no-arg constructor
# when the widget broadcast arrives. Glance's own rule keeps the class but not its constructor, so in
# full mode R8 drops `<init>()` and every widget cup button failed with
# NoSuchMethodException: LogCupAction.<init> [].
-keepclassmembers class * implements androidx.glance.appwidget.action.ActionCallback {
    <init>();
}
