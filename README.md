# DiziHub — تطبيق Android TV

تطبيق تلفاز ذكي أصلي بلغة Kotlin وواجهة Jetpack Compose، بهوية عربية RTL ووضع داكن سينمائي،
وتجربة تنقّل كاملة بالريموت (D-Pad) مع مؤشر تركيز واضح.

- applicationId: `com.mysh.dizihub`
- versionCode: `1`
- versionName: `1.0.0`

## الهوية البصرية
- الخلفية `#0B1120` — البطاقات `#111827` — لون الهوية `#F97316` — النص أبيض.
- خط Cairo العربي داخل `res/font`.
- دعم RTL كامل.

## الشاشات
- الرئيسية: «متابعة المشاهدة» (عند وجود سجل) + «أحدث الحلقات» + «أحدث المسلسلات».
- أحدث الحلقات / المسلسلات: شبكة مع ترقيم صفحات (تحميل المزيد).
- تفاصيل المسلسل: بوستر، قصة، معلومات، مفضلة، قائمة الحلقات.
- المفضلة / متابعة المشاهدة / البحث / الإعدادات.
- المشغّل: Media3 ExoPlayer بتحكم كامل بالريموت (تشغيل/إيقاف، ±10 ثوان، التالي/السابق، السيرفرات).

## البنية
```
app/src/main/java/com/mysh/dizihub/
  MainActivity.kt / DiziHubApp.kt
  data/    Models, DeviceIdentityProvider, Stores, ContentRepository,
           Backend, Reporter, OtaUpdater, AppContainer
  ui/      AppRoot, Navigation, theme/Theme,
           components/, screens/, dialogs/
```

## البناء
المتطلبات: JDK 17/21 و Android SDK (Platform 35، Build-Tools 35).
```
./gradlew :app:assembleDebug
```
الناتج: `app/build/outputs/apk/debug/app-debug.apk`

## ملاحظة حول المحتوى
يعمل التطبيق بمصدر محتوى **تجريبي** داخلي (بيانات وبوسترات تجريبية وروابط بث اختبارية عامة)
دون الاتصال بأي موقع خارجي ودون تحميل صفحات ويب أو إعلانات.

لربط مصدرك الخاص الذي تملك حقوق محتواه: نفّذ الواجهة `ContentRepository` واستبدل
`DemoContentRepository` في `AppContainer`، وفعّل `Backend.fetchStatus()` و`Reporter`
و`OtaUpdater` عند توفّر نقطة نهاية خدمتك.
