# راهنمای فارسی و غیررسمی GTA 6

راهنمای حالت داستانی است، نه بازی GTA 6 و نه ابزار تغییر بازی. `index.html` را همراه پوشهٔ `media/` باز کنید. متن، تصاویر و چک‌لیست به اینترنت نیاز ندارند؛ لینک‌های منبع و نقشه در مرورگر باز می‌شوند. بستهٔ اندروید مجوز اینترنت ندارد.

### ساخت APK آزمایشی در GitHub

محتویات ZIP را استخراج کنید و **همهٔ فایل‌ها، شامل `.github/`** را در ریشهٔ یک مخزن خصوصی فرستاده و روی `main` کامیت کنید. خود ZIP را به‌عنوان تنها فایل مخزن بارگذاری نکنید. برای اجرای دوباره: **Actions → Build GTA6 Guide APK → Run workflow**. پس از موفقیت، در همان اجرا آرشیو `GTA6-Guide-Test` را از بخش Artifacts دانلود و فایل `GTA6-Guide-Test.apk` را استخراج کنید.

ساخت محلی: JDK 17، Python 3، SDK Platform 35 و Build Tools 35.0.0 لازم است. با `ANDROID_HOME` درست، `bash build-apk.sh` اجرا شود. کلید تست محلی خارج از پروژه نگهداری می‌شود. اجرای GitHub در runner تازه کلید تست تازه می‌سازد؛ بسته‌های دارای امضای متفاوت روی هم نصب نمی‌شوند. برای انتشار و به‌روزرسانی پایدار یک امضای انتشارِ جدا لازم است. این APK آزمایشی برای انتشار در فروشگاه نیست.

### عکس‌ها

- `media/cover.webp` — *Jason and Lucia 01* (بدون لوگو)، از [گالری پوستر Rockstar](https://www.rockstargames.com/VI/media/artwork-wallpapers).
- `media/keys.webp` — *Leonida Keys 01*؛ `media/gellhorn.webp` — *Port Gellhorn 01*؛ `media/neon.webp` — *Vice City 22*؛ `media/marina.webp` — *Vice City 15*، از [گالری اسکرین‌شات Rockstar](https://www.rockstargames.com/VI/media/screenshots).

© Rockstar Games / Take-Two Interactive. این تصاویر برای پیش‌نمایش و استفادهٔ غیررسمی در بسته آمده‌اند؛ داشتن فایل یا درج منبع، مجوز بازنشر یا استفادهٔ تجاری نیست. پیش از عمومی‌کردن مخزن یا انتشار APK شرایط استفاده را بررسی کنید و در صورت نیاز مجوز بگیرید یا تصاویر را جایگزین کنید.
