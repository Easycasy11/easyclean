package com.easycasy11.easyclean

import android.content.Context

/** All user-facing text, Arabic and English. */
class Texts(lang: String) {
    val isArabic: Boolean = lang != "en"

    private fun t(ar: String, en: String): String = if (isArabic) ar else en

    // ---------------- app
    val appName get() = t("إيزي كلين", "Easy Clean")
    val tagline get() = t("تنظيف حقيقي لموبايلك — بدون كلام كبير", "Real cleanup for your phone — no big claims")
    val versionLabel get() = t("الإصدار", "Version")

    // ---------------- dashboard
    val cleanTitle get() = t("تنظيف التخزين", "Storage cleanup")
    val cleanDesc get() = t("ملفات مؤقتة، صور مصغّرة، ملفات فاضية، وأكبر الملفات", "Temp files, thumbnails, empty files and your biggest files")
    val dupesTitle get() = t("الملفات المكررة", "Duplicate files")
    val dupesDesc get() = t("بصمة SHA-256 للملفات، ومقارنة قبل أي حذف", "SHA-256 fingerprints, compared before anything is deleted")
    val typesTitle get() = t("تنظيم حسب النوع", "Files by type")
    val typesDesc get() = t("صور، فيديو، صوت، مستندات، أرشيفات، وAPK", "Images, video, audio, documents, archives and APKs")
    val batteryTitle get() = t("استهلاك البطارية", "Battery use")
    val batteryDesc get() = t("أكتر التطبيقات استخدامًا للشاشة في آخر ٢٤ ساعة", "Which apps used the screen most in the last 24 hours")
    val permsTitle get() = t("أذونات التطبيقات", "App permissions")
    val permsDesc get() = t("مين من تطبيقاتك بياخد صلاحيات خطرة", "Which of your apps hold dangerous permissions")
    val securityTitle get() = t("فحص الأمان", "Security check")
    val securityDesc get() = t("تطبيقات متثبتة من برّه المتجر وملفات APK على الجهاز", "Apps installed outside a store and APK files on the phone")
    val aboutTitle get() = t("حول التطبيق", "About")
    val aboutDesc get() = t(
        "بدون إنترنت، بدون إعلانات، وبدون تتبع. التطبيق مش بيبعت أي حاجة عنك لأي مكان. " +
            "ومش بيدّعي إنه مكافح فيروسات — الفحص اللي بيعمله مكتوب بالتفصيل جوه شاشة الأمان.",
        "No internet, no ads, no tracking. Nothing about you leaves the phone. " +
            "It does not claim to be an antivirus — the security screen states exactly what it checks."
    )
    val telegramRow get() = t("قناتنا على تيليجرام", "Our Telegram channel")
    val language get() = t("اللغة", "Language")
    val arabic get() = t("العربي", "Arabic")
    val english get() = t("الإنجليزي", "English")
    val darkMode get() = t("الوضع الليلي", "Dark mode")
    val settings get() = t("الإعدادات", "Settings")

    // ---------------- permissions we ask for
    val filesPermTitle get() = t("الوصول لكل الملفات", "All files access")
    val filesPermDesc get() = t(
        "عشان نلاقي الملفات المؤقتة والمكررة ونمسحها، التطبيق محتاج إذن «الوصول لكل الملفات». " +
            "الإذن ده بيدي التطبيق قراءة ومسح ملفاتك على الذاكرة — وبيتوقف في أي وقت من إعدادات أندرويد.",
        "To find and delete temporary and duplicate files the app needs \"All files access\". " +
            "That lets it read and delete files on your storage — and you can turn it off any time in Android settings."
    )
    val filesPermGranted get() = t("الإذن مفعّل", "Access granted")
    val filesPermMissing get() = t("الإذن مش مفعّل — الفحص محدود", "Not granted — scanning is limited")
    val grant get() = t("منح الإذن", "Grant access")
    val usagePermTitle get() = t("إذن استخدام التطبيقات", "Usage access")
    val usagePermDesc get() = t(
        "أندرويد مش بيسمح لأي تطبيق يعرف استهلاك التطبيقات التانية للبطارية من غير إذن «استخدام التطبيقات». " +
            "بنديك وقت الاستخدام في المقدمة لكل تطبيق، وده أقرب حاجة متاحة من غير روت.",
        "Android does not let any app read other apps' battery use without the \"Usage access\" permission. " +
            "We show each app's foreground time, which is the closest honest measure available without root."
    )
    val usagePermButton get() = t("فتح إعدادات الاستخدام", "Open usage settings")

    // ---------------- scan / actions
    val scan get() = t("فحص", "Scan")
    val scanning get() = t("بيفحص…", "Scanning…")
    val scanAgain get() = t("إعادة الفحص", "Scan again")
    val delete get() = t("حذف", "Delete")
    val deleteSelected get() = t("حذف المحدد", "Delete selected")
    val cancel get() = t("إلغاء", "Cancel")
    val ok get() = t("تمام", "OK")
    val nothingFound get() = t("مفيش حاجة تستاهل التنظيف هنا.", "Nothing worth cleaning here.")
    val total get() = t("الإجمالي", "Total")
    val items get() = t("عنصر", "items")
    val deleteAskTitle get() = t("تأكيد الحذف", "Confirm delete")
    val deleted get() = t("اتمسح", "Deleted")
    val failedCount get() = t("فشل مسح", "could not delete")
    val scanNeedsAccess get() = t("محتاج إذن الوصول للملفات الأول.", "Needs file access first.")

    // ---------------- clean screen
    val junkTemp get() = t("ملفات مؤقتة", "Temporary files")
    val junkThumbs get() = t("صور مصغّرة", "Thumbnails")
    val junkEmpty get() = t("ملفات فاضية", "Empty files")
    val junkEmptyDirs get() = t("مجلدات فاضية", "Empty folders")
    val junkOldApk get() = t("ملفات APK قديمة", "Old APK files")
    val largestFiles get() = t("أكبر ٢٠ ملف", "Biggest 20 files")
    val appCaches get() = t("كاش التطبيقات", "App caches")
    val appCachesNote get() = t(
        "أندرويد مش بيسمح لأي تطبيق يمسح كاش تطبيق تاني من غير روت. الأرقام دي حقيقية من النظام، " +
            "و«افتح» بيوديك لشاشة التطبيق اللي فيها زرار «مسح الكاش».",
        "Android does not let an app clear another app's cache without root. These numbers come from the system; " +
            "\"Open\" takes you to that app's screen where you can tap Clear cache."
    )
    val open get() = t("افتح", "Open")
    val cleanSafeNote get() = t(
        "بندور على الملفات المؤقتة والصور المصغّرة والملفات الفاضية والمجلدات الفاضية. مفيش أي حذف من غير ما توافق.",
        "We look for temporary files, thumbnails, empty files and empty folders. Nothing is deleted without your OK."
    )

    // ---------------- duplicates
    val dupesNote get() = t(
        "بنقارن الملفات بالحجم الأول، وبعدين ببصمة SHA-256. الملفات اللي بتتطابق بالكامل بس هي اللي بتظهر.",
        "Files are compared by size first, then by SHA-256 fingerprint. Only exact matches are shown."
    )
    val dupesGroups get() = t("مجموعة مكررة", "duplicate groups")
    val keepOne get() = t("سيب نسخة واحدة واحذف الباقي", "Keep one copy, delete the rest")
    val wasted get() = t("مساحة مهدورة", "wasted space")

    // ---------------- battery
    val batteryNote get() = t(
        "وقت الاستخدام ده من نظام أندرويد (UsageStats) لآخر ٢٤ ساعة. مش قراءة ملي-أمبير — ده مش متاح لأي تطبيق عادي.",
        "This is Android's own usage time (UsageStats) for the last 24 hours. It is not a milliamp reading — that is not available to normal apps."
    )
    val usageAccessNeeded get() = t("محتاج إذن «استخدام التطبيقات» عشان تشوف الأرقام.", "Needs \"Usage access\" to show numbers.")
    val foregroundTime get() = t("وقت في المقدمة", "Foreground time")
    val batteryLevel get() = t("نسبة البطارية", "Battery level")
    val batteryTemp get() = t("حرارة البطارية", "Battery temperature")
    val charging get() = t("بيتشحن", "Charging")

    // ---------------- permissions
    val permsNote get() = t(
        "دي الصلاحيات الخطرة اللي كل تطبيق طالبها فعليًا من النظام. مفيش تخمين — الأسماء جاية من أندرويد نفسه.",
        "These are the dangerous permissions each app actually holds, read from Android itself. Nothing is guessed."
    )
    val dangerousPerms get() = t("صلاحيات خطرة", "dangerous permissions")
    val noDangerous get() = t("مفيش صلاحيات خطرة", "No dangerous permissions")

    // ---------------- security
    val securityWhat get() = t("الفحص ده بيعمل ٣ حاجات بس:", "This check does three things only:")
    val securityList get() = t(
        "١) بيجيب التطبيقات اللي اتثبتت من برّه Google Play أو متجر معروف.\n" +
            "٢) بيدور على ملفات APK على الذاكرة ويقولك منها اللي متثبت عندك واللي مش متثبت.\n" +
            "٣) بيجمع التطبيقات اللي شايلة صلاحيات خطرة كتير.",
        "1) Lists apps installed from outside Google Play or a known store.\n" +
            "2) Finds APK files on storage and says which are installed and which are not.\n" +
            "3) Collects apps holding a large number of dangerous permissions."
    )
    val securityNot get() = t(
        "الفحص ده مش مكافح فيروسات: مفيش قاعدة توقيعات فيروسات، ومش بيفحص كود التطبيقات، ومش بيعرف يقول إن تطبيق «فيروس». " +
            "اللي بيقولك عليه هو مؤشرات، وانت اللي تقرر.",
        "This is not an antivirus: there is no virus signature database, it does not inspect app code, and it cannot call an app a virus. " +
            "It shows you signals and you decide."
    )
    val sideloaded get() = t("متثبت من برّه المتجر", "Installed outside a store")
    val apkFiles get() = t("ملفات APK على الجهاز", "APK files on the phone")
    val installed get() = t("متثبت", "installed")
    val notInstalled get() = t("مش متثبت", "not installed")
    val manyPerms get() = t("صلاحيات خطرة كتير", "many dangerous permissions")
    val noIssues get() = t("مفيش حاجة لفتت النظر.", "Nothing stood out.")

    // ---------------- misc
    val noPhysicalButtons get() = t(
        "كل حاجة في التطبيق بتتعمل باللمس — مش محتاج أي زر في الجهاز.",
        "Everything works by touch — no hardware button needed."
    )

    fun typeImage(): String = t("صور", "Images")
    fun typeVideo(): String = t("فيديو", "Video")
    fun typeAudio(): String = t("صوت", "Audio")
    fun typeDoc(): String = t("مستندات", "Documents")
    fun typeArchive(): String = t("أرشيفات", "Archives")
    fun typeApk(): String = t("ملفات APK", "APK files")
    fun typeOther(): String = t("أنواع تانية", "Other")

    val unknown get() = t("غير معروف", "Unknown")
    val back get() = t("رجوع", "Back")
    val selectAll get() = t("تحديد الكل", "Select all")
    val clearSelection get() = t("إلغاء التحديد", "Clear selection")
}

fun textsOf(context: Context): Texts = Texts(Prefs.lang(context))
