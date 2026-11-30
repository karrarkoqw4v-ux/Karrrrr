# karii Voi — مشروع Android أصلي

هذا مشروع Android بلغة Kotlin وواجهات Jetpack Compose. لا يستخدم HTML أو CSS أو JavaScript.

## تحديث مطابقة التصميم

تمت إعادة كتابة واجهات Discover وSearch وProfile لتقترب من الصورة المرجعية التي أرسلها المستخدم، مع موارد صور محلية مقتطعة من الصورة المرجعية لبطاقات المحتوى والقصص والصور الشخصية. راجع `DESIGN-REFERENCE-AR.md`.

## التقنية
- Kotlin
- Jetpack Compose / Material 3
- Android SDK compileSdk 35, minSdk 24
- Room لتخزين بيانات الحساب محلياً
- وحدة Ktor أولية منفصلة في `server/`

## فتح المشروع
1. فك ضغط الأرشيف.
2. افتح مجلد `karii-voi` في Android Studio.
3. ثبّت Android SDK 35 وJDK 17.
4. اسمح بمزامنة Gradle ثم اختر `Build > Build Bundle(s) / APK(s) > Build APK(s)`.

## حدود النسخة الحالية
هذه حزمة مصدر محدثة وليست APK جاهزة. لم يتم بناء التطبيق أو تشغيله على محاكي في بيئة الإنشاء الحالية لعدم توفر Gradle Wrapper executable/Android SDK هنا. واجهات المراسلة ورفع الوسائط والاتصالات الحقيقية تحتاج إلى استكمال الخادم وربطه واختباره. لا تعتبر الأرقام أو المحتوى الظاهر في الصورة بيانات مستخدمين حقيقية.
