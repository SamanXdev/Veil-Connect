package com.example.ui.theme

import com.example.data.local.AppLanguage

object AppStrings {
    // App title is ALWAYS written in English "Veil Connect" in both languages
    fun appTitle(lang: AppLanguage) = "Veil Connect"
    fun tagline(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "آزادی برای همه 🕊️" else "Freedom for Everyone 🕊️"
    fun developer(lang: AppLanguage) = "SamanX Dev"
    fun version(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "نسخه 1.0.0" else "Version 1.0.0"

    // Navigation Drawer (clean & concise, technical terms remain in English)
    fun navHome(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "داشبورد" else "Home"
    fun navTelegramProxies(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "پروکسی‌های تلگرام" else "Telegram Proxies"
    fun navV2RayConfigs(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "کانفیگ‌های V2Ray" else "V2Ray Configurations"
    fun navDailyConfigs(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "کانفیگ‌های روزانه" else "Daily New Configurations"
    fun navSettings(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "تنظیمات" else "Settings"
    fun navAbout(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "درباره برنامه" else "About"

    // Dashboard metrics
    fun totalProxies(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "کل پروکسی‌ها" else "Total Proxies"
    fun availableProxies(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "پروکسی‌های فعال" else "Working Proxies"
    fun totalV2Ray(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "کل کانفیگ‌های V2Ray" else "Total V2Ray"
    fun workingV2Ray(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "کانفیگ‌های فعال" else "Working Configs"
    fun newToday(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "کشف‌شده امروز" else "New Today"
    fun lastUpdate(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "آخرین بروزرسانی" else "Last Update"
    fun neverUpdated(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "هنوز نه" else "Not yet"

    // Network Activity States
    fun stateIdle(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "سیستم آماده است" else "System Idle"
    fun stateFetching(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "در حال دریافت سورس‌ها..." else "Fetching sources..."
    fun stateTesting(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "در حال تست Ping و تاخیر..." else "Testing connection latency..."
    fun stateCompleted(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "بروزرسانی کامل شد" else "Update Completed"
    fun stateError(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "خطا در اتصال به سورس‌ها" else "Connection Error"

    // Common Actions (compact so they never overflow buttons)
    fun fetchAll(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "دریافت سورس‌ها" else "Fetch All"
    fun testAll(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "تست همه" else "Test All"
    fun cancelTests(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "لغو تست" else "Cancel"
    fun searchPlaceholder(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "جستجوی سرور، پورت یا نام..." else "Search server, port, name..."
    fun connectTelegram(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "اتصال" else "Connect"
    fun copy(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "کپی" else "Copy"
    fun copyConfig(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "کپی کانفیگ" else "Copy Config"
    fun pingTest(lang: AppLanguage) = "Ping"
    fun share(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "اشتراک" else "Share"
    fun delete(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "حذف" else "Delete"
    fun rename(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "تغییر نام" else "Rename"
    fun favorite(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "نشان" else "Favorite"

    // Daily Configs
    fun dailyBatchTitle(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "کانفیگ‌های تازه امروز" else "Today's Fresh Configs"
    fun copyTodays(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "کپی کانفیگ‌های امروز" else "Copy Today's Configs"
    fun testTodays(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "تست کانفیگ‌های امروز" else "Test Today's Configs"
    fun selectBatchSize(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "تعداد بسته:" else "Batch size:"
    fun configsCopiedCount(lang: AppLanguage, count: Int) = if (lang == AppLanguage.PERSIAN) "$count کانفیگ کپی شد" else "$count configurations copied"
    fun copiedToday(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "کپی شده امروز" else "Copied Today"
    fun remainingToday(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "باقی‌مانده تازه" else "Remaining Fresh"
    fun resetCopiedStats(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "ریست آمار کپی" else "Reset Copied Counter"

    // Test Statuses
    fun statusExcellent(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "عالی" else "Excellent"
    fun statusGood(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "خوب" else "Good"
    fun statusSlow(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "ضعیف" else "Slow"
    fun statusTimeout(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "Timeout" else "Timeout"
    fun statusFailed(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "قطع" else "Unavailable"
    fun statusNotTested(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "تست‌نشده" else "Not Tested"
    fun statusTesting(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "تست..." else "Testing..."

    // Testing method disclaimer
    fun testingMethodLabel(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "روش تست: سنجش مستقیم TCP Handshake (تاخیر واقعی Edge)"
    else
        "Test Method: Direct TCP Socket Handshake (True Edge Latency)"

    // Settings
    fun settingsTheme(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "حالت نمایش" else "Theme"
    fun themeDark(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "تاریک (Dark)" else "Dark Mode"
    fun themeLight(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "روشن (Light)" else "Light Mode"
    fun themeSystem(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "سیستم (System)" else "System Default"
    fun settingsLanguage(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "زبان (Language)" else "Interface Language"
    fun langPersian(lang: AppLanguage) = "فارسی (Persian)"
    fun langEnglish(lang: AppLanguage) = "English (Default)"

    fun sourceManagerTitle(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "مدیریت سورس‌ها" else "Source Repository Manager"
    fun addCustomSource(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "افزودن سورس" else "Add Custom Source"
    fun sourceUrl(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "آدرس لینک (URL)" else "Source URL (HTTPS Raw)"
    fun sourceName(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "نام سورس" else "Source Name"
    // Built-in sources never reveal their real name or URL; only user-added sources show a name.
    fun defaultSourceName() = "Default Source"
    fun clearCache(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "پاکسازی تاریخچه و داده‌ها" else "Clear Local Cache & History"
    fun cacheCleared(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "داده‌های ذخیره پاکسازی شدند" else "Local cache cleared"

    // Filters & Sorting
    fun filterAll(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "همه" else "All"
    fun filterWorkingOnly(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "فقط فعال" else "Working Only"
    fun filterFavorites(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "نشان شده" else "Favorites"
    fun sortByLatency(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "کمترین تاخیر" else "Lowest Latency"
    fun removeUnavailable(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "حذف قطع‌شده‌ها" else "Remove Unavailable"

    // Freshness & Refresh Status
    fun statusFresh(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "بروز" else "Up to date"
    fun statusUpdateRecommended(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "بروزرسانی توصیه می‌شود" else "Update recommended"
    fun statusUpdateNeeded(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "نیاز به بروزرسانی" else "Update needed"
    fun dataStatusTitle(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "وضعیت داده‌ها" else "Data Status"

    // Section Specific Fetch Buttons
    fun fetchProxies(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "دریافت پروکسی‌ها" else "Fetch Proxies"
    fun fetchConfigs(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "دریافت کانفیگ‌ها" else "Fetch Configs"

    // Cleanup Confirmation Dialog
    fun confirmCleanupTitle(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "پاکسازی موارد غیرفعال" else "Remove Failed Items"
    fun confirmCleanupMessage(lang: AppLanguage, count: Int) = if (lang == AppLanguage.PERSIAN)
        "آیا از حذف $count مورد قطع‌شده و غیرقابل اتصال اطمینان دارید؟\n\nتوجه: کانفیگ‌های فعال و موارد تست‌نشده هرگز حذف نخواهند شد."
    else
        "Are you sure you want to remove $count failed / unreachable item(s)?\n\nNotice: Tested working configurations and untested configurations will NOT be deleted."
    fun noFailedItemsMessage(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "موردی برای پاکسازی یافت نشد" else "No failed items to remove"
    fun confirmAction(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "حذف" else "Delete"
    fun cancelAction(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "انصراف" else "Cancel"

    // Language Selection Screen (First Step)
    fun chooseLanguageTitle() = "Choose Interface Language"
    fun chooseLanguageTitlePersian() = "انتخاب زبان برنامه"
    fun chooseLanguageSubtitle() = "Please choose your preferred language to get started with Veil Connect.\nلطفاً برای شروع کار با نرم‌افزار، زبان مورد نظر خود را انتخاب کنید."
    fun langEnglishLabel() = "English"
    fun langPersianLabel() = "فارسی (Persian)"
    fun continueButton(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "ادامه و شروع راهنما" else "Continue to Guide"

    // Onboarding & Interactive In-App Tour
    fun navTutorial(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "راهنمای استفاده" else "How to Use"
    fun welcomeTitle(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "به Veil Connect خوش آمدید" else "Welcome to Veil Connect"
    fun welcomeSubtitle(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "ابزار مدرن کشف، تست پینگ واقعی، سازماندهی و اتصال پروکسی‌های عمومی تلگرام و کانفیگ‌های V2Ray"
    else
        "Your modern on-device suite for discovering, testing, organizing, and using public Telegram proxies and V2Ray configurations"
    fun getStarted(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "شروع به کار" else "Get Started"
    fun startTour(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "مشاهده آموزش تعاملی" else "Take Interactive Guide"
    fun tutorialNext(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "بعدی" else "Next"
    fun tutorialBack(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "قبلی" else "Back"
    fun tutorialSkip(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "رد کردن آموزش" else "Skip Tutorial"
    fun tutorialFinish(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "پایان آموزش" else "Finish Guide"
    fun tutorialStepCounter(lang: AppLanguage, current: Int, total: Int) = if (lang == AppLanguage.PERSIAN)
        "مرحله $current از $total"
    else
        "Step $current of $total"
    fun tutorialNetworkError(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "خطا در ارتباط با شبکه رخ داد. می‌توانید دوباره تلاش کنید یا این مرحله را رد نمایید."
    else
        "Network connection error. You can retry or skip this step."
    fun tutorialRetry(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "تلاش مجدد" else "Retry"

    // Interactive Step Details
    fun tourStep1Title(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "۱. داشبورد و دریافت سورس‌ها" else "1. Dashboard & Fetch All"
    fun tourStep1Desc(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "روی دکمه مشخص‌شده «دریافت سورس‌ها» بزنید تا جدیدترین پروکسی‌های تلگرام و کانفیگ‌های V2Ray همزمان دریافت شوند."
    else
        "Tap the highlighted 'Fetch All' button to retrieve both Telegram proxies and V2Ray configurations simultaneously."
    fun tourStep1Waiting(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "در حال دریافت آنلاین سورس‌ها..."
    else
        "Fetching sources online..."

    fun tourStep2Title(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "۲. بخش‌های تخصصی: پروکسی‌های تلگرام و کانفیگ‌های V2Ray" else "2. Dedicated Sections: Telegram Proxies & V2Ray Configs"
    fun tourStep2Desc(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "برنامه دارای دو بخش اختصاصی و مجزا برای نیازهای شماست:\n\n• پروکسی‌های تلگرام: سورس‌های عمومی MTProto و SOCKS5 را دریافت می‌کند که می‌توانید پینگ بگیرید و با یک ضربه مستقیماً به تلگرام اضافه کنید.\n\n• کانفیگ‌های V2Ray: پروتکل‌های مختلف (VLESS, VMess, Trojan, Shadowsocks) را دریافت می‌کند که می‌توانید تاخیر آنها را بسنجید و برای کلاینت‌های V2Ray کپی نمایید."
    else
        "Veil Connect provides two dedicated sections:\n\n• Telegram Proxies: Retrieves MTProto & SOCKS5 proxies that you can test for latency and add directly into Telegram.\n\n• V2Ray Configurations: Retrieves VLESS, VMess, Trojan & Shadowsocks configs that you can test and copy into compatible V2Ray clients."

    fun tourStep3Title(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "۳. دریافت سورس‌های پروکسی تلگرام" else "3. Fetch Telegram Proxy Sources"
    fun tourStep3Desc(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "روی دکمه مشخص‌شده «دریافت پروکسی‌ها» بزنید تا تنها سورس‌های پروکسی تلگرام به صورت مستقل و بدون تداخل دریافت و ذخیره شوند."
    else
        "Tap the highlighted 'Fetch Proxies' button to retrieve only Telegram proxy sources independently."

    fun tourStep4Title(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "۴. دریافت سورس‌های کانفیگ V2Ray" else "4. Fetch V2Ray Configuration Sources"
    fun tourStep4Desc(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "روی دکمه مشخص‌شده «دریافت کانفیگ‌ها» بزنید تا تنها سورس‌های کانفیگ V2Ray (مانند VLESS, VMess, Trojan) به صورت مستقل دریافت و ذخیره شوند."
    else
        "Tap the highlighted 'Fetch Configs' button to retrieve only V2Ray configuration sources independently."

    // Custom Ping Testing
    fun fullTest(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "تست کامل" else "Full Test"
    fun customTest(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "تست سفارشی" else "Custom Test"
    fun customPingTestTitle(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "تست پینگ سفارشی" else "Custom Ping Test"
    fun customPingTestDesc(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "تعداد مواردی که می‌خواهید تست شوند را انتخاب کنید."
    else
        "Choose how many configurations you want to test."
    fun customAmount(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "تعداد دلخواه" else "Custom amount"
    fun startTesting(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "شروع تست" else "Start Testing"
    fun availableToTest(lang: AppLanguage, count: Int) = if (lang == AppLanguage.PERSIAN) "موجود برای تست: $count مورد" else "Available to test: $count items"
    fun enterValidNumber(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "یک عدد معتبر وارد کنید" else "Enter a valid number"
    fun verifiedWorkingAvailable(lang: AppLanguage, count: Int) = if (lang == AppLanguage.PERSIAN) "$count کانفیگ سالم و تست‌شده" else "$count verified working"
    fun noTestedConfigsTip(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "هنوز هیچ کانفیگی تست نشده است. برای دریافت کانفیگ‌های سالم، ابتدا دکمه «تست کانفیگ‌های امروز» را بزنید."
    else
        "No configs tested yet. Tap 'Test Today's' to verify working connections before copying."

    fun tourStep5Title(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "۵. تست پینگ و تاخیر واقعی" else "5. True TCP Ping Testing"
    fun tourStep5Desc(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "روی دکمه «تست همه» بزنید تا اتصال واقعی TCP به سرورها برقرار شود. تاخیر بر حسب میلی‌ثانیه (ms) است و مقدار کمتر نشانه سرعت بهتر است."
    else
        "Tap 'Test All' to perform real TCP socket latency tests in milliseconds (ms). Lower numbers mean faster responses."

    fun tourStep6Title(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "۶. فیلتر فقط فعال‌ها" else "6. Working Only Filter"
    fun tourStep6Desc(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "روی دکمه «فقط فعال» بزنید تا سرورهای سالم تفکیک شده و موارد قطع پنهان شوند. سرورهای تست‌نشده همواره ایمن باقی می‌مانند."
    else
        "Tap the 'Working Only' filter to isolate verified active connections. Untested configurations are kept safe and never removed."

    fun tourStep7ATitle(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "۷. انتخاب چندتایی و کپی گروهی" else "7. Multi-Selection & Bulk Copy"
    fun tourStep7ADesc(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "روی آیکون انتخاب در بالای لیست بزنید تا حالت انتخاب چندتایی فعال شود."
    else
        "Tap the selection icon at the top right to activate batch selection mode."

    fun tourStep7BTitle(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "۷. انتخاب کانفیگ‌ها" else "7. Select Configurations"
    fun tourStep7BDesc(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "چند کانفیگ را با زدن تیک کنار آنها انتخاب کن. می‌توانی چند مورد یا همه کانفیگ‌ها را با زدن «All» انتخاب کنی."
    else
        "Select multiple configurations by tapping their checkboxes, or tap 'All' to select all of them."

    fun tourStep7CTitle(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "۷. کپی کانفیگ‌های انتخاب‌شده" else "7. Copy Selected Configurations"
    fun tourStep7CDesc(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "حالا روی دکمه «کپی» بزنید تا کانفیگ‌های انتخاب‌شده در کلیپ‌بورد کپی شوند."
    else
        "Now tap 'Copy' to copy all your chosen configurations to the clipboard."

    fun tourStep7DTitle(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "۷. کانفیگ‌ها کپی شدند!" else "7. Configurations Copied!"
    fun tourStep7DDesc(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "کانفیگ‌ها با موفقیت در کلیپ‌بورد ذخیره شدند و آماده استفاده در کلاینت‌های V2Ray (مانند v2rayNG) هستند."
    else
        "Configurations copied successfully! They are now ready to be pasted into your V2Ray client."

    fun tourStep8Title(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "۸. پاکسازی ایمن (سطل زباله قرمز)" else "8. Safe Cleanup (Red Trash)"
    fun tourStep8Desc(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "آیکون سطل زباله قرمز، موارد قطع را پس از نمایش تعداد و تایید شما پاکسازی می‌کند. کانفیگ‌های سالم یا تست‌نشده هرگز حذف نخواهند شد."
    else
        "The red trash icon cleans up failed servers only after showing the count and asking for confirmation. Working and untested items are NEVER deleted."

    fun tourStep9Title(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "۹. کپی تکی و مستقل" else "9. Individual Copy & Actions"
    fun tourStep9Desc(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "همچنین با دکمه «کپی کانفیگ» روی هر آیتم، می‌توانید آن را به صورت تکی و مستقل کپی نمایید."
    else
        "You can also tap 'Copy Config' on any single item to copy it individually without entering multi-selection mode."

    fun tourStep10Title(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "۱۰. تنظیمات و پایان آموزش" else "10. Settings & Tour Complete"
    fun tourStep10Desc(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "آموزش تعاملی به پایان رسید! در منوی تنظیمات می‌توانید پوسته، زبان و سورس‌ها را مدیریت کنید. این راهنما همیشه از «راهنمای استفاده» در دسترس است."
    else
        "Tour complete! You're ready to use Veil Connect. Customize themes, language, and sources in Settings, or reopen this guide from 'How to Use'."

    fun tutorialStep1Title(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "۱. صفحه اصلی و دریافت اطلاعات" else "1. Dashboard & Fetch All"
    fun tutorialStep1Desc(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "داشبورد اصلی به شما امکان می‌دهد وضعیت به‌روزرسانی و سلامت سرورها را مشاهده کنید و با زدن دکمه «دریافت همه منابع»، همزمان پروکسی‌های تلگرام و کانفیگ‌های V2Ray را دریافت و ذخیره نمایید."
    else
        "The dashboard displays live server health and freshness status. Tap 'Fetch All' to pull fresh Telegram proxies and V2Ray configs simultaneously."

    fun tutorialStep2Title(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "۲. پروکسی‌های تلگرام" else "2. Telegram MTProto Proxies"
    fun tutorialStep2Desc(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "پروکسی‌های عمومی تلگرام را مشاهده کنید. با زدن دکمه «Ping» تاخیر اتصال را بسنجید، با دکمه «اتصال» مستقیماً آن را به تلگرام اضافه کنید، یا اطلاعات پروکسی را کپی کنید."
    else
        "Explore public MTProto proxies. Tap 'Ping' to test live response, tap 'Connect' to open directly in Telegram, or copy proxy credentials with one tap."

    fun tutorialStep3Title(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "۳. کانفیگ‌های V2Ray" else "3. V2Ray Configurations"
    fun tutorialStep3Desc(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "کانفیگ‌های VLESS, VMess, Trojan و Shadowsocks را جستجو، فیلتر و تست کنید. لینک‌های استاندارد را به سادگی کپی کرده و در کلاینت‌های محبوب خود استفاده نمایید."
    else
        "Access VLESS, VMess, Trojan, and Shadowsocks configs. Filter by protocol, run latency tests, and copy raw standard links directly into your favorite V2Ray client."

    fun tutorialStep4Title(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "۴. تست پینگ و تاخیر واقعی" else "4. True TCP Ping Testing"
    fun tutorialStep4Desc(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "تست پینگ به جای اعداد ساختگی، دست‌دهی واقعی TCP با سرور را اندازه می‌گیرد. تاخیر بر حسب میلی‌ثانیه (ms) بوده و هرچه کمتر باشد، سرعت پاسخگویی بهتر است."
    else
        "Tests perform real TCP socket handshakes directly on your device. Latency is measured in milliseconds (ms); lower numbers mean faster response times."

    fun tutorialStep5Title(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "۵. فیلتر فقط فعال‌ها" else "5. Working Only Filter"
    fun tutorialStep5Desc(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "پس از اتمام تست پینگ، دکمه فیلتر «فقط فعال» با جلوه انیمیشنی چشمک‌زن برجسته می‌شود تا بتوانید با یک ضربه سرورهای سالم را فیلتر کنید."
    else
        "After ping testing completes, the 'Working Only' filter chip glows and pulses to highlight verified servers. Tap it to immediately hide broken connections."

    fun tutorialStep6Title(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "۶. پاکسازی امن موارد قطع" else "6. Safe Cleanup (Red Trash)"
    fun tutorialStep6Desc(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "آیکون سطل زباله قرمز، موارد قطع یا با خطای Timeout را پس از تایید شما حذف می‌کند. سرورهای سالم و موارد تست‌نشده همواره محافظت شده و حذف نخواهند شد."
    else
        "The red trash icon prompts you before removing failed or timed-out items. Untested and working configurations are always kept completely safe."

    fun tutorialStep7Title(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "۷. کپی تکی و بسته‌ای" else "7. Single & Batch Copying"
    fun tutorialStep7Desc(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "هر کانفیگ را به صورت تکی کپی کنید، یا در بخش «کانفیگ‌های روزانه» تا ۵۰ کانفیگ تازه را در قالب یک بسته منسجم در کلیپ‌بورد کپی نمایید."
    else
        "Copy individual configs with one tap, or use the 'Daily New Configurations' section to copy batches of 10 to 50 verified fresh configs in one click."

    fun tutorialStep8Title(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "۸. تنظیمات و سورس‌های دلخواه" else "8. Settings & Custom Sources"
    fun tutorialStep8Desc(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "پوسته تاریک یا روشن، زبان برنامه (انگلیسی / فارسی)، مهلت زمانی اتصال و سورس‌های سفارشی خود را به راحتی از منوی تنظیمات مدیریت کنید."
    else
        "Switch between Dark and Light themes, toggle English or Persian, customize socket timeout thresholds, and add your own raw subscription URLs."

    // Developer GitHub Profile (About Section)
    fun developerGithubTitle(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "پروفایل گیت‌هاب توسعه‌دهنده" else "GitHub Profile"
    fun developerGithubSubtitle(lang: AppLanguage) = "https://github.com/SamanXdev"
    fun developerGithubAction(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN) "مشاهده در گیت‌هاب" else "View on GitHub"

    // About
    fun aboutDescription(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "برنامه Veil Connect یک ابزار سریع، مدرن و مستقل برای کشف، اعتبارسنجی، تست پینگ واقعی، سازماندهی و کپی پروکسی‌های عمومی تلگرام و کانفیگ‌های V2Ray (شامل VLESS, VMess, Trojan, Shadowsocks) است.\n\nکلیه عملیات مستقیماً روی دستگاه انجام می‌شود."
    else
        "Veil Connect is a modern, high-performance tool for discovering, testing, organizing, and copying Telegram MTProto proxies and V2Ray configurations (VLESS, VMess, Trojan, Shadowsocks).\n\nAll parsing and testing runs 100% on-device with zero telemetry or data collection."

    fun aboutScopeNotice(lang: AppLanguage) = if (lang == AppLanguage.PERSIAN)
        "توجه: نسخه 1.0.0 بر روی کشف، تست پینگ واقعی TCP و کپی سریع کانفیگ‌ها و اتصال مستقیم پروکسی تلگرام متمرکز است و هیچ اتصال VPN ساختگی ندارد."
    else
        "Notice: Version 1.0.0 focuses on discovery, true TCP latency testing, proxy deep-linking, and bulk copying. No simulated or fake VPN connection is shown."
}
