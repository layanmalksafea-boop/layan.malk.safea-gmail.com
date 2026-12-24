# Pixo GI (بكسو جي) — الإصدار 1.0

تطبيق أندرويد أصلي (Kotlin + Jetpack Compose) بواجهة عربية احترافية (RTL) لإنتاج الفيديو وتعديل الصور بالذكاء الاصطناعي مع خصوصية محلية كاملة وتشفير **AES-256-GCM**.

- **معرّف الحزمة:** `com.aistudio.aivideocreator.vdxqtr`
- **ملف التثبيت المباشر (بعد أول إصدار):**  
  https://github.com/layanmalksafea-boop/Pixo.gi/releases/latest/download/Pixo_GI.apk
- **الحد الأدنى لنظام أندرويد:** Android 7.0 (`minSdk 24`)
- **التخزين والخصوصية:** محلي فقط (Room + DataStore، `allowBackup="false"`، Android Keystore)
- **الذكاء الاصطناعي:** Firebase AI Logic محمي بـ App Check

## إصدار `Pixo_GI.apk` تلقائياً عبر GitHub Actions

المستودع يحتوي على ملف `.github/workflows/build-apk.yml` لبناء وتوقيع `Pixo_GI.apk` وحساب بصمة `SHA-256` ونشره تلقائياً في **GitHub Releases**.

### 1. إنشاء مفتاح التوقيع (مرة واحدة)
يجب أن يكون اسم المفتاح المستعار (`-alias`) هو **`upload`**:

```bash
keytool -genkeypair -v -keystore my-upload-key.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000
base64 -w 0 my-upload-key.jks > my-upload-key.base64.txt
```

### 2. إضافة الأسرار في GitHub
اذهب إلى **Settings → Secrets and variables → Actions → New repository secret** وأضف:

| الاسم | القيمة |
| --- | --- |
| `RELEASE_KEYSTORE_BASE64` | محتوى الملف `my-upload-key.base64.txt` |
| `KEYSTORE_PASSWORD` | كلمة مرور ملف Keystore |
| `KEY_PASSWORD` | كلمة مرور المفتاح (`upload`) |
| `GOOGLE_SERVICES_JSON` | *(اختياري)* محتوى `app/google-services.json` |

### 3. نشر أول إصدار وتفعيل رابط التحميل المباشر
أنشئ وسماً يبدأ بـ `v` (مثلاً `v1.0.0`) من صفحة **Releases** أو عبر Git:

```bash
git tag v1.0.0
git push origin v1.0.0
```

عند اكتمال Workflow، سيظهر الملفان `Pixo_GI.apk` و`Pixo_GI.apk.sha256` في الإصدار، وسيعمل رابط التحميل المباشر الدائم تلقائياً.
