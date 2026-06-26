# 💊 دارویاد (DarooYad) — اپ یادآوری دارو برای سالمندان

یک اپلیکیشن یادآوری مصرف دارو با رابط کاربری ساده و بزرگ، تقویم شمسی، و یادآورهای اعلانی — طراحی شده‌ی ویژه برای کاربران سالمند.

> **A medicine reminder app for elderly users with a simple, large-text UI, Shamsi (Jalali) calendar, and notification reminders.**

---

## ✨ ویژگی‌ها (Features)

### 🏠 صفحه خانه (Home)
- نمایش تاریخ شمسی کامل (مثلاً «پنج‌شنبه ۴ تیر ۱۴۰۵»)
- نمایش وضعیت روز با نوار پیشرفت دایره‌ای
- تایم‌لاین داروهای امروز دسته‌بندی‌شده بر اساس زمان روز:
  - 🌅 صبح | ☀️ ظهر | 🌆 عصر | 🌙 شب
- هر دارو با کارت رنگی و دکمه بزرگ «مصرف شد»
- رنگ‌بندی وضعیت: سبز (مصرف شد)، نارنجی (در انتظار)، قرمز (فراموش شد)

### 💊 مدیریت داروها (Medications)
- لیست همه داروها با آیکن رنگی
- افزودن/ویرایش دارو با فرم چندمرحله‌ای ساده:
  - نام و مقدار مصرف
  - انتخاب رنگ برای تشخیص آسان
  - فرکانس: روزانه / روزهای خاص / در صورت نیاز
  - انتخاب ساعت‌های مصرف از بین گزینه‌های از پیش آماده
- حذف با کشیدن به طرف چپ (Swipe-to-delete) با تأیید

### 📅 تقویم شمسی (Shamsi Calendar)
- تقویم گریدی کامل با ماه‌ها و روزهای فارسی
- ناوبری ماه قبل/بعد با فلش
- روزها بر اساس وضعیت مصرف رنگ‌بندی می‌شوند (نقطه‌ی وضعیت)
- با انتخاب هر روز، جزئیات داروهای آن روز نمایش داده می‌شود
- امروز با رنگ متمایز مشخص می‌شود

### ⚙️ تنظیمات (Settings)
- تنظیم اندازه فونت: کوچک / متوسط / بزرگ / خیلی بزرگ
- فعال/غیرفعال‌سازی اعلان‌ها
- تنظیم لرزش
- یادآوری مداوم (هر ۵ دقیقه تا تأیید)

### 🔔 سیستم اعلان (Notifications)
- یادآوری دقیق در زمان مقرر با AlarmManager
- اعلان بزرگ (BigTextStyle) با جزئیات کامل دارو
- دکمه‌های اقدام مستقیم روی اعلان: «مصرف شد» و «تعویق ۱۵ دقیقه»
- لرزش قوی برای کاربران سالمند
- بازسازی یادآورها بعد از ریبوت دستگاه

---

## 🎨 طراحی مناسب سالمندان (Elderly-Friendly Design)

| ویژگی | مقدار |
|---|---|
| اندازه فونت بدنه | ۱۸-۲۰ sp (قابل تنظیم تا خیلی بزرگ) |
| اندازه فونت تیترها | ۲۴-۳۲ sp |
| حداقل اندازه دکمه‌ها | ۵۲-۶۰ dp |
| کنتراست بالا | رنگ‌های پررنگ و واضح |
| ناوبری ساده | ۴ تب پایین با آیکن و متن |
| اعداد فارسی | همه اعداد به فارسی نمایش داده می‌شوند |
| چیدمان RTL | کامل راست‌چین فارسی |

### پالت رنگ
- آبی آرامش‌بخش `#1565C0` (اصلی)
- سبز سلامت `#43A047` (مصرف شد)
- نارنجی هشدار `#FB8C00` (در انتظار)
- قرمز فوری `#E53935` (فراموش شد)

---

## 🛠️ تکنولوژی‌ها (Tech Stack)

- **زبان**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **دیتابیس**: Room (SQLite)
- **ناوبری**: Navigation Compose
- **اعلان**: AlarmManager + NotificationCompat
- **تقویم شمسی**: الگوریتم تبدیل بومی (بدون وابستگی خارجی)
- **Min SDK**: 26 (Android 8.0)
- **Target SDK**: 35

---

## 📂 ساختار پروژه

```
app/src/main/java/com/darooyad/
├── DarooYadApp.kt              # کلاس Application
├── MainActivity.kt             # اکتیویتی اصلی + Navigation
├── data/
│   ├── model/                  # Medicine, DoseLog
│   ├── database/               # Room DB, DAOs, Converters
│   └── repository/             # MedicineRepository
├── ui/
│   ├── theme/                  # Color, Type, Theme
│   ├── components/             # BottomNavBar, DoseCard, etc.
│   ├── home/                   # HomeScreen
│   ├── medications/            # MedicineListScreen, AddMedicineScreen
│   ├── calendar/               # CalendarScreen
│   └── settings/               # SettingsScreen
├── receiver/                   # AlarmReceiver, BootReceiver
├── service/                    # NotificationHelper
└── util/                       # JalaliConverter, JalaliCalendar, TimeUtil
```

---

## 🚀 نحوه اجرا (How to Run)

### پیش‌نیازها
این موارد باید روی سیستم نصب باشند:
1. **Android Studio** (شامل Android SDK و Gradle)
2. **JDK 17**
3. یک **Emulator** یا **دستگاه فیزیکی** Android 8.0+

### مراحل

1. **نصب Android Studio** از [developer.android.com/studio](https://developer.android.com/studio)

2. **باز کردن پروژه**: Android Studio → Open → پوشه‌ی `app android`

3. **تنظیم SDK**: فایل `local.properties` بسازید (اگر خودکار ساخته نشد):
   ```properties
   sdk.dir=C:\\Users\\YOUR_USERNAME\\AppData\\Local\\Android\\Sdk
   ```

4. **Sync Gradle**: Android Studio به صورت خودکار Gradle را sync می‌کند.

5. **اجرای برنامه**:
   - یک Emulator بسازید (Tools → Device Manager → Create Device)
   - دکمه‌ی Run ▶️ را بزنید

### اجرا از خط فرمان (با Gradle)

```bash
# ساخت APK
./gradlew assembleDebug

# نصب و اجرا روی دستگاه متصل
./gradlew installDebug
```

---

## 🔔 دسترسی‌ها (Permissions)

- `POST_NOTIFICATIONS` — نمایش یادآوری دارو
- `SCHEDULE_EXACT_ALARM` / `USE_EXACT_ALARM` — یادآوری دقیق‌درزمان
- `VIBRATE` — لرزش هنگام یادآوری
- `RECEIVE_BOOT_COMPLETED` — بازسازی یادآورها بعد از ریبوت

> ⚠️ در Android 13+ کاربر باید دستیار اعلان‌ها را تأیید کند.

---

## 📱 الهام گرفته شده از ترندهای ۲۰۲۵-۲۰۲۶

این اپ از الگوهای UI/UX اپ‌های محبوب یادآوری دارو الهام گرفته است:
- **تایم‌لاین داشبورد روزانه** (مانند Medisafe, MyTherapy)
- **کارت‌های داروی رنگی** با دکمه‌ی تأیید بزرگ
- **فرم چندمرحله‌ای** برای افزودن دارو (به جای فرم طولانی)
- **تقویم با رنگ‌بندی وضعیت** برای پیگیری adherence
- **طراحی اولویت‌دهی به دسترس‌پذیری** (WCAG 2.2, Material 3 Accessibility)

---

## 📄 لایسنس

این پروژه برای استفاده‌ی آموزشی و شخصی آزاد است.
