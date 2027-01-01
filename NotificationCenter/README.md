# Notification Center — คู่มือ

## สถานะการตรวจสอบ (อ่านก่อน)
- ทดสอบแล้วบนคอมพิวเตอร์: การคำนวณเวลา และตรรกะ Engine (กันซ้ำ, เลื่อน, ลบ, กู้คืน) โดยใช้ตัวแทนแทนส่วน Android
- **ยังไม่ได้ทดสอบ**: การคอมไพล์ทั้งแอป, หน้าจอ, Alarm/Notification บนเครื่องจริงหรือ Android 15
- **ยังไม่มีไฟล์ APK** ให้สร้างตามวิธี A หรือ B หาก Build ไม่ผ่าน ส่งข้อความ error สีแดงมาให้แก้ได้

## วิธี A: สร้าง APK ผ่าน GitHub (ไม่ต้องติดตั้งโปรแกรม)
1. แตกไฟล์ zip แล้วสมัคร/เข้าสู่ระบบ github.com
2. กด New repository (เลือก Private ได้) > กดลิงก์ "uploading an existing file"
3. เปิดโฟลเดอร์ NotificationCenter เลือกทุกอย่างข้างใน ลากไปวาง แล้วกด Commit changes
4. โฟลเดอร์ `.github` อาจถูกซ่อน ถ้าแท็บ Actions ไม่มี "Build APK": กด Add file > Create new file
   ตั้งชื่อ `.github/workflows/build.yml` แล้ววางเนื้อหาจากไฟล์เดียวกันในโปรเจกต์
5. แท็บ Actions > รอเครื่องหมายถูกสีเขียว > เปิดงานนั้น > ดาวน์โหลด Artifacts `NotificationCenter-apk`
6. แตก zip จะได้ `app-debug.apk`

## วิธี B: Android Studio
### ติดตั้ง
1. ดาวน์โหลดจาก https://developer.android.com/studio แล้วติดตั้งแบบ Standard (ต้องมีพื้นที่ว่างประมาณ 10 GB ขึ้นไป)
2. Settings > Languages & Frameworks > Android SDK > ติ๊ก Android 15 (API 35) > Apply
### เปิดและ Build
1. File > Open > เลือกโฟลเดอร์ `NotificationCenter` (ที่มี settings.gradle.kts) > Trust Project
2. รอ Gradle Sync จนเสร็จ (ครั้งแรกต้องต่ออินเทอร์เน็ต)
3. ถ้าถูกชวนให้อัปเกรด Gradle Plugin ให้กดข้ามไปก่อน
4. ถ้า Sync แจ้งเรื่อง JDK: Settings > Build Tools > Gradle > Gradle JDK เลือก 17 หรือ 21
5. เมนู Build > Build App Bundle(s) / APK(s) > Build APK(s)
6. ไฟล์อยู่ที่ `app/build/outputs/apk/debug/app-debug.apk`

หรือเปิด Terminal ด้านล่าง: Windows `gradlew.bat assembleDebug` / macOS, Linux `bash gradlew assembleDebug`
รัน unit test: เปลี่ยน `assembleDebug` เป็น `testDebugUnitTest`

## เชื่อมต่อมือถือและติดตั้ง
1. มือถือ: ตั้งค่า > เกี่ยวกับโทรศัพท์ > แตะ "หมายเลขบิลด์" 7 ครั้ง
2. ตั้งค่า > ตัวเลือกสำหรับนักพัฒนา > เปิด "การแก้ไขข้อบกพร่อง USB"
3. ต่อสาย USB กด "อนุญาต" บนมือถือ แล้วกดปุ่ม Run (▶) ใน Android Studio
- หรือคัดลอก `app-debug.apk` ลงมือถือ เปิดจากแอปไฟล์ แล้วอนุญาต "ติดตั้งแอปที่ไม่รู้จัก"
- APK จาก GitHub ในแต่ละรอบใช้กุญแจ debug ต่างกัน หากติดตั้งทับไม่ได้ ให้ถอนแอปเดิมก่อน (ข้อมูลจะหาย)

## เริ่มใช้งาน
กด "อนุญาต" ในการ์ดสีแดงบนหน้าหลักทั้งสองใบ (การแจ้งเตือน และตั้งปลุกตรงเวลา)

## ทดสอบ 8 ข้อ
| # | ทำอย่างไร | ผลที่ควรได้ |
|---|---|---|
| 1 | กด "ทดลองแจ้งเตือนทันที" | มี Notification และมีในประวัติ |
| 2 | สร้างรายการ ครั้งเดียว อีก 2 นาที | ดังตามเวลา แล้วสวิตช์ปิดเอง |
| 3 | สร้างรายการ ทุกวัน อีก 2 นาที | หลังดัง "ครั้งถัดไป" เป็นวันพรุ่งนี้ |
| 4 | ตั้งอีก 3 นาที แล้วปัดแอปออกจาก Recent (ห้าม Force Stop) | ยังดัง |
| 5 | ตั้งอีก 5 นาที รีสตาร์ตเครื่องแล้วปลดล็อก | ยังดัง ถ้าเลยเวลาแล้วจะแจ้งย้อนหลังหนึ่งครั้ง |
| 6 | ตั้งอีก 2 นาที แล้วลบ | ไม่ดัง |
| 7 | ปิดสิทธิ์แจ้งเตือนในตั้งค่าเครื่อง แล้วกดทดลอง | มีข้อความว่าถูกบล็อก และมีการ์ดเตือน |
| 8 | ทำข้อ 1–7 บน Android 15 (มือถือจริง หรือ Device Manager > Pixel > API 35) | ผลเหมือนกัน |

ตรวจ Alarm ที่ค้างอยู่: `adb shell dumpsys alarm | grep notificationcenter` (Windows ใช้ `findstr` แทน `grep`)

## ข้อจำกัด
- Force Stop: Android ยกเลิก Alarm ทั้งหมด ต้องเปิดแอปอีกครั้ง
- บางยี่ห้อ (เช่น Xiaomi, OPPO, vivo, Huawei) จำกัดเบื้องหลัง ให้เปิด Autostart และตั้งแบตเตอรี่เป็นไม่จำกัด
- ไม่อนุญาตปลุกตรงเวลา: ใช้ Alarm แบบไม่ตรงเป๊ะ อาจช้า
- เครื่องรีสตาร์ต: กู้คืนหลังปลดล็อกครั้งแรก
- เสียงและการสั่นขึ้นกับโหมดเงียบ/ห้ามรบกวน และการตั้งค่า Channel ของเครื่อง
- หากจะขึ้น Play Store ให้เปลี่ยน applicationId จาก com.example และตรวจนโยบาย Exact Alarm

## จะแก้อะไร แก้ที่ไหน (ใต้ app/src/main/)
`java/com/example/notificationcenter/` แทนด้วย `…/`
- สี: `…/ui/theme/Theme.kt`
- ชื่อแอป: `res/values/strings.xml`
- ไอคอน: `res/drawable/ic_launcher.xml`
- เวลาเลื่อนในรายการ (5/10/30/60): `…/ui/home/HomeScreen.kt`
- ปุ่มเลื่อนบน Notification (10 นาที): `…/notification/NotificationReceiver.kt` และข้อความใน `NotificationHelper.kt`

## นำ Notification Engine ไปใช้ในโปรเจกต์อื่น (minSdk 26+)
1. คัดลอกโฟลเดอร์ `notification/` แล้วแก้บรรทัด `package` และ `import ...R` ใน NotificationHelper.kt
2. คัดลอก `res/drawable/ic_notification.xml`
3. Dependency: `androidx.core:core-ktx` และ `org.jetbrains.kotlinx:kotlinx-coroutines-android`
4. คัดลอก permission 4 ตัว และ `<receiver>` 2 ตัวจาก AndroidManifest.xml (แก้ path ของ receiver ให้ตรง)
5. implement `ReminderStore` ด้วยฐานข้อมูลของคุณ (ตัวอย่าง: `data/repository/ReminderRepository.kt`)
6. ให้ Application implement host และประกาศ `android:name` ใน manifest:

```kotlin
class MyApp : Application(), NotificationEngineHost {
    override val notificationEngine by lazy { NotificationEngine(this, MyStore(this)) }
}
```

7. เรียกใช้จาก coroutine:

```kotlin
val engine = (application as NotificationEngineHost).notificationEngine
engine.save(Reminder(title = "ประชุม", hour = 9, minute = 0,
    startDay = LocalDate.now().toEpochDay(), repeat = RepeatType.DAILY))
engine.delete(id)
engine.rescheduleAll() // เรียกตอนเปิดแอป
```
Engine ไม่ขอสิทธิ์เอง หน้าจอของคุณต้องขอ POST_NOTIFICATIONS และ Exact Alarm (ดู `ui/Common.kt`)
