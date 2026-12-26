package com.example.data

import com.example.util.GregorianDate
import com.example.util.HijriCalendar
import com.example.util.HijriDate
import com.example.util.JalaliCalendar
import com.example.util.JalaliDate

enum class OccasionCalendarType(val label: String) {
    ALL("همه مناسبت‌ها"),
    SHAMSI("مناسبت‌های شمسی"),
    QAMARI("مناسبت‌های قمری"),
    MILADI("مناسبت‌های میلادی")
}

data class CalendarOccasion(
    val type: OccasionCalendarType,
    val month: Int,
    val day: Int,
    val title: String,
    val isHoliday: Boolean = false
)

data class DayOccasionsEntry(
    val jalaliDate: JalaliDate,
    val hijriDate: HijriDate,
    val gregorianDate: GregorianDate,
    val occasions: List<CalendarOccasion>,
    val isOfficialHoliday: Boolean
)

/**
 * Comprehensive database of Solar Hijri (Shamsi), Lunar Hijri (Qamari),
 * and Gregorian / International (Miladi) occasions for Iran.
 */
object IranianOccasions {

    private val SHAMSI_OCCASIONS = listOf(
        CalendarOccasion(OccasionCalendarType.SHAMSI, 1, 1, "آغاز نوروز و جشن سال نو", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 1, 2, "عید نوروز", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 1, 3, "عید نوروز", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 1, 4, "عید نوروز", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 1, 6, "روز امید و شادباش‌نویسی"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 1, 10, "جشن آبانگاه بهاری"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 1, 12, "روز جمهوری اسلامی ایران", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 1, 13, "جشن سیزده‌به‌در (روز طبیعت)", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 1, 20, "روز ملی فناوری هسته‌ای"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 1, 25, "روز بزرگداشت عطار نیشابوری"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 1, 29, "روز ارتش جمهوری اسلامی"),

        CalendarOccasion(OccasionCalendarType.SHAMSI, 2, 1, "روز بزرگداشت سعدی"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 2, 3, "روز بزرگداشت شیخ بهایی و معماری"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 2, 10, "روز ملی خلیج فارس"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 2, 12, "روز معلم"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 2, 15, "روز بزرگداشت شیخ صدوق"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 2, 25, "روز بزرگداشت فردوسی"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 2, 28, "روز بزرگداشت حکیم عمر خیام"),

        CalendarOccasion(OccasionCalendarType.SHAMSI, 3, 1, "روز بزرگداشت ملاصدرا"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 3, 3, "سالروز آزادسازی خرمشهر"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 3, 14, "سالروز رحلت امام خمینی", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 3, 15, "قیام ۱۵ خرداد", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 3, 20, "روز ملی صنایع دستی"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 3, 25, "روز ملی گل و گیاه"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 3, 29, "درگذشت دکتر علی شریعتی"),

        CalendarOccasion(OccasionCalendarType.SHAMSI, 4, 1, "روز اصناف"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 4, 7, "روز قوه قضائیه"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 4, 10, "روز صنعت و معدن"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 4, 13, "جشن تیرگان"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 4, 14, "روز قلم"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 4, 25, "روز بهزیستی و تأمین اجتماعی"),

        CalendarOccasion(OccasionCalendarType.SHAMSI, 5, 7, "جشن امردادگان"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 5, 14, "صدور فرمان مشروطیت"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 5, 17, "روز خبرنگار"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 5, 22, "روز تشکل‌ها و مشارکت اجتماعی"),

        CalendarOccasion(OccasionCalendarType.SHAMSI, 6, 1, "روز پزشک و بزرگداشت ابوعلی سینا"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 6, 5, "روز داروساز و بزرگداشت رازی"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 6, 11, "روز ملی صنعت چاپ"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 6, 13, "روز بزرگداشت ابوریحان بیرونی"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 6, 17, "قیام ۱۷ شهریور"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 6, 21, "روز سینما"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 6, 27, "روز شعر و ادب پارسی (شهریار)"),

        CalendarOccasion(OccasionCalendarType.SHAMSI, 7, 1, "آغاز سال تحصیلی و پاییز"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 7, 7, "روز آتش‌نشانی و ایمنی"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 7, 8, "روز بزرگداشت مولوی"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 7, 13, "روز نیروی انتظامی"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 7, 16, "جشن مهرگان و روز ملی کودک"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 7, 20, "روز بزرگداشت حافظ"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 7, 26, "روز تربیت بدنی و ورزش"),

        CalendarOccasion(OccasionCalendarType.SHAMSI, 8, 7, "روز بزرگداشت کوروش بزرگ"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 8, 8, "روز نوجوان"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 8, 13, "روز دانش‌آموز"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 8, 14, "روز فرهنگ عمومی"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 8, 24, "روز کتاب و کتاب‌خوانی"),

        CalendarOccasion(OccasionCalendarType.SHAMSI, 9, 1, "آذر جشن"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 9, 7, "روز نیروی دریایی"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 9, 10, "روز مجلس"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 9, 16, "روز دانشجو"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 9, 25, "روز پژوهش"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 9, 26, "روز حمل‌ونقل و رانندگان"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 9, 30, "شب یلدا (جشن چله)"),

        CalendarOccasion(OccasionCalendarType.SHAMSI, 10, 1, "آغاز زمستان"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 10, 5, "روز ایمنی در برابر زلزله"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 10, 20, "سالروز شهادت امیرکبیر"),

        CalendarOccasion(OccasionCalendarType.SHAMSI, 11, 10, "جشن سده"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 11, 12, "آغاز دهه فجر"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 11, 19, "روز نیروی هوایی"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 11, 22, "پیروزی انقلاب اسلامی", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 11, 29, "قیام مردم تبریز"),

        CalendarOccasion(OccasionCalendarType.SHAMSI, 12, 5, "روز مهندس و بزرگداشت خواجه نصیر"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 12, 14, "روز احسان و نیکوکاری"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 12, 15, "روز درختکاری"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 12, 25, "پایان سرایش شاهنامه فردوسی"),
        CalendarOccasion(OccasionCalendarType.SHAMSI, 12, 29, "روز ملی شدن صنعت نفت", isHoliday = true),
    )

    private val QAMARI_OCCASIONS = listOf(
        CalendarOccasion(OccasionCalendarType.QAMARI, 1, 1, "آغاز سال هجری قمری"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 1, 9, "تاسوعای حسینی", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.QAMARI, 1, 10, "عاشورای حسینی", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.QAMARI, 1, 12, "شهادت امام زین‌العابدین (ع)"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 2, 20, "اربعین حسینی", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.QAMARI, 2, 28, "رحلت پیامبر اکرم (ص) و شهادت امام حسن (ع)", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.QAMARI, 2, 30, "شهادت امام رضا (ع)", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.QAMARI, 3, 8, "شهادت امام حسن عسکری (ع)", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.QAMARI, 3, 12, "میلاد پیامبر اکرم (ص) به روایت اهل سنت"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 3, 17, "میلاد پیامبر اکرم (ص) و امام صادق (ع)", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.QAMARI, 4, 8, "ولادت امام حسن عسکری (ع)"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 5, 5, "ولادت حضرت زینب (س) و روز پرستار"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 6, 3, "شهادت حضرت فاطمه زهرا (س)", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.QAMARI, 6, 20, "ولادت حضرت فاطمه زهرا (س) و روز مادر"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 7, 1, "ولادت امام محمد باقر (ع)"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 7, 3, "شهادت امام علی النقی (ع)"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 7, 10, "ولادت امام محمد تقی (ع)"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 7, 13, "ولادت امام علی (ع) و روز پدر", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.QAMARI, 7, 15, "وفات حضرت زینب (س)"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 7, 25, "شهادت امام موسی کاظم (ع)"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 7, 27, "مبعث حضرت رسول اکرم (ص)", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.QAMARI, 8, 3, "ولادت امام حسین (ع) و روز پاسدار"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 8, 4, "ولادت حضرت ابوالفضل (ع) و روز جانباز"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 8, 5, "ولادت امام سجاد (ع)"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 8, 11, "ولادت حضرت علی‌اکبر (ع) و روز جوان"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 8, 15, "ولادت حضرت مهدی (عج) — نیمه شعبان", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.QAMARI, 9, 1, "آغاز ماه مبارک رمضان"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 9, 15, "ولادت امام حسن مجتبی (ع)"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 9, 19, "ضربت خوردن امام علی (ع)"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 9, 21, "شهادت امام علی (ع)", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.QAMARI, 9, 23, "شب قدر"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 10, 1, "عید سعید فطر", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.QAMARI, 10, 2, "تعطیل به مناسبت عید سعید فطر", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.QAMARI, 10, 25, "شهادت امام جعفر صادق (ع)", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.QAMARI, 11, 1, "ولادت حضرت معصومه (س) و روز دختر"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 11, 11, "ولادت امام رضا (ع)"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 12, 1, "سالروز ازدواج امام علی (ع) و حضرت فاطمه (س)"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 12, 7, "شهادت امام محمد باقر (ع)"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 12, 9, "روز عرفه"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 12, 10, "عید سعید قربان", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.QAMARI, 12, 15, "ولادت امام هادی (ع)"),
        CalendarOccasion(OccasionCalendarType.QAMARI, 12, 18, "عید سعید غدیر خم", isHoliday = true),
        CalendarOccasion(OccasionCalendarType.QAMARI, 12, 24, "روز مباهله"),
    )

    private val MILADI_OCCASIONS = listOf(
        CalendarOccasion(OccasionCalendarType.MILADI, 1, 1, "آغاز سال نو میلادی"),
        CalendarOccasion(OccasionCalendarType.MILADI, 1, 24, "روز جهانی آموزش"),
        CalendarOccasion(OccasionCalendarType.MILADI, 1, 26, "روز جهانی گمرک"),
        CalendarOccasion(OccasionCalendarType.MILADI, 2, 2, "روز جهانی تالاب‌ها"),
        CalendarOccasion(OccasionCalendarType.MILADI, 2, 4, "روز جهانی مبارزه با سرطان"),
        CalendarOccasion(OccasionCalendarType.MILADI, 2, 14, "روز جهانی عشق و دوستی (ولنتاین)"),
        CalendarOccasion(OccasionCalendarType.MILADI, 2, 21, "روز جهانی زبان مادری"),
        CalendarOccasion(OccasionCalendarType.MILADI, 3, 3, "روز جهانی حیات‌وحش"),
        CalendarOccasion(OccasionCalendarType.MILADI, 3, 8, "روز جهانی زن"),
        CalendarOccasion(OccasionCalendarType.MILADI, 3, 20, "روز جهانی شادی"),
        CalendarOccasion(OccasionCalendarType.MILADI, 3, 21, "روز جهانی شعر و نوروز"),
        CalendarOccasion(OccasionCalendarType.MILADI, 3, 22, "روز جهانی آب"),
        CalendarOccasion(OccasionCalendarType.MILADI, 3, 23, "روز جهانی هواشناسی"),
        CalendarOccasion(OccasionCalendarType.MILADI, 3, 27, "روز جهانی تئاتر"),
        CalendarOccasion(OccasionCalendarType.MILADI, 4, 2, "روز جهانی کتاب کودک"),
        CalendarOccasion(OccasionCalendarType.MILADI, 4, 7, "روز جهانی بهداشت"),
        CalendarOccasion(OccasionCalendarType.MILADI, 4, 18, "روز جهانی بناهای تاریخی"),
        CalendarOccasion(OccasionCalendarType.MILADI, 4, 22, "روز زمین پاک"),
        CalendarOccasion(OccasionCalendarType.MILADI, 4, 23, "روز جهانی کتاب"),
        CalendarOccasion(OccasionCalendarType.MILADI, 4, 26, "روز جهانی مالکیت معنوی"),
        CalendarOccasion(OccasionCalendarType.MILADI, 5, 1, "روز جهانی کار و کارگر"),
        CalendarOccasion(OccasionCalendarType.MILADI, 5, 3, "روز جهانی آزادی مطبوعات"),
        CalendarOccasion(OccasionCalendarType.MILADI, 5, 5, "روز جهانی ماما"),
        CalendarOccasion(OccasionCalendarType.MILADI, 5, 8, "روز جهانی صلیب سرخ و هلال احمر"),
        CalendarOccasion(OccasionCalendarType.MILADI, 5, 12, "روز جهانی پرستار"),
        CalendarOccasion(OccasionCalendarType.MILADI, 5, 15, "روز جهانی خانواده"),
        CalendarOccasion(OccasionCalendarType.MILADI, 5, 17, "روز جهانی ارتباطات"),
        CalendarOccasion(OccasionCalendarType.MILADI, 5, 18, "روز جهانی موزه‌ها"),
        CalendarOccasion(OccasionCalendarType.MILADI, 5, 22, "روز جهانی تنوع زیستی"),
        CalendarOccasion(OccasionCalendarType.MILADI, 5, 31, "روز جهانی مبارزه با دخانیات"),
        CalendarOccasion(OccasionCalendarType.MILADI, 6, 1, "روز جهانی کودک"),
        CalendarOccasion(OccasionCalendarType.MILADI, 6, 3, "روز جهانی دوچرخه"),
        CalendarOccasion(OccasionCalendarType.MILADI, 6, 5, "روز جهانی محیط‌زیست"),
        CalendarOccasion(OccasionCalendarType.MILADI, 6, 8, "روز جهانی اقیانوس‌ها"),
        CalendarOccasion(OccasionCalendarType.MILADI, 6, 14, "روز جهانی اهدای خون"),
        CalendarOccasion(OccasionCalendarType.MILADI, 6, 17, "روز جهانی بیابان‌زدایی"),
        CalendarOccasion(OccasionCalendarType.MILADI, 6, 21, "روز جهانی موسیقی"),
        CalendarOccasion(OccasionCalendarType.MILADI, 6, 26, "روز جهانی مبارزه با مواد مخدر"),
        CalendarOccasion(OccasionCalendarType.MILADI, 7, 11, "روز جهانی جمعیت"),
        CalendarOccasion(OccasionCalendarType.MILADI, 7, 18, "روز جهانی نلسون ماندلا"),
        CalendarOccasion(OccasionCalendarType.MILADI, 7, 30, "روز جهانی دوستی"),
        CalendarOccasion(OccasionCalendarType.MILADI, 8, 12, "روز جهانی جوانان"),
        CalendarOccasion(OccasionCalendarType.MILADI, 8, 19, "روز جهانی عکاسی و بشردوستی"),
        CalendarOccasion(OccasionCalendarType.MILADI, 9, 8, "روز جهانی سوادآموزی"),
        CalendarOccasion(OccasionCalendarType.MILADI, 9, 15, "روز جهانی دموکراسی"),
        CalendarOccasion(OccasionCalendarType.MILADI, 9, 16, "روز جهانی حفاظت از لایه اوزون"),
        CalendarOccasion(OccasionCalendarType.MILADI, 9, 21, "روز جهانی صلح"),
        CalendarOccasion(OccasionCalendarType.MILADI, 9, 27, "روز جهانی گردشگری"),
        CalendarOccasion(OccasionCalendarType.MILADI, 9, 29, "روز جهانی قلب"),
        CalendarOccasion(OccasionCalendarType.MILADI, 9, 30, "روز جهانی ترجمه"),
        CalendarOccasion(OccasionCalendarType.MILADI, 10, 1, "روز جهانی سالمندان"),
        CalendarOccasion(OccasionCalendarType.MILADI, 10, 4, "روز جهانی حیوانات"),
        CalendarOccasion(OccasionCalendarType.MILADI, 10, 5, "روز جهانی معلم"),
        CalendarOccasion(OccasionCalendarType.MILADI, 10, 9, "روز جهانی پست"),
        CalendarOccasion(OccasionCalendarType.MILADI, 10, 10, "روز جهانی بهداشت روان"),
        CalendarOccasion(OccasionCalendarType.MILADI, 10, 11, "روز جهانی دختر"),
        CalendarOccasion(OccasionCalendarType.MILADI, 10, 14, "روز جهانی استاندارد"),
        CalendarOccasion(OccasionCalendarType.MILADI, 10, 15, "روز جهانی عصای سفید"),
        CalendarOccasion(OccasionCalendarType.MILADI, 10, 16, "روز جهانی غذا"),
        CalendarOccasion(OccasionCalendarType.MILADI, 10, 24, "روز سازمان ملل متحد"),
        CalendarOccasion(OccasionCalendarType.MILADI, 11, 10, "روز جهانی علم در خدمت صلح"),
        CalendarOccasion(OccasionCalendarType.MILADI, 11, 14, "روز جهانی دیابت"),
        CalendarOccasion(OccasionCalendarType.MILADI, 11, 16, "روز جهانی مدارا"),
        CalendarOccasion(OccasionCalendarType.MILADI, 11, 19, "روز جهانی مردان"),
        CalendarOccasion(OccasionCalendarType.MILADI, 11, 20, "روز جهانی کودک (یونیسف)"),
        CalendarOccasion(OccasionCalendarType.MILADI, 11, 21, "روز جهانی تلویزیون"),
        CalendarOccasion(OccasionCalendarType.MILADI, 11, 25, "روز جهانی مبارزه با خشونت علیه زنان"),
        CalendarOccasion(OccasionCalendarType.MILADI, 12, 1, "روز جهانی مبارزه با ایدز"),
        CalendarOccasion(OccasionCalendarType.MILADI, 12, 3, "روز جهانی معلولان"),
        CalendarOccasion(OccasionCalendarType.MILADI, 12, 5, "روز جهانی داوطلبان"),
        CalendarOccasion(OccasionCalendarType.MILADI, 12, 9, "روز جهانی مبارزه با فساد"),
        CalendarOccasion(OccasionCalendarType.MILADI, 12, 10, "روز جهانی حقوق بشر"),
        CalendarOccasion(OccasionCalendarType.MILADI, 12, 11, "روز جهانی کوهستان"),
        CalendarOccasion(OccasionCalendarType.MILADI, 12, 18, "روز جهانی مهاجران"),
        CalendarOccasion(OccasionCalendarType.MILADI, 12, 25, "میلاد حضرت مسیح (ع) — کریسمس"),
    )

    fun occasionsForDate(
        jalaliDate: JalaliDate,
        filter: OccasionCalendarType = OccasionCalendarType.ALL
    ): List<CalendarOccasion> {
        val g = JalaliCalendar.jalaliToGregorian(jalaliDate.year, jalaliDate.month, jalaliDate.day)
        val h = HijriCalendar.gregorianToHijri(g.year, g.month, g.day)
        val result = mutableListOf<CalendarOccasion>()

        if (filter == OccasionCalendarType.ALL || filter == OccasionCalendarType.SHAMSI) {
            result.addAll(
                SHAMSI_OCCASIONS.filter { it.month == jalaliDate.month && it.day == jalaliDate.day }
            )
        }
        if (filter == OccasionCalendarType.ALL || filter == OccasionCalendarType.QAMARI) {
            val safarLen = HijriCalendar.hijriMonthLength(h.year, 2)
            result.addAll(
                QAMARI_OCCASIONS.filter { occ ->
                    if (occ.month == 2 && occ.day == 30 && safarLen == 29) {
                        h.month == 2 && h.day == 29
                    } else {
                        occ.month == h.month && occ.day == h.day
                    }
                }
            )
        }
        if (filter == OccasionCalendarType.ALL || filter == OccasionCalendarType.MILADI) {
            result.addAll(
                MILADI_OCCASIONS.filter { it.month == g.month && it.day == g.day }
            )
        }
        return result
    }

    fun isHoliday(date: JalaliDate): Boolean {
        if (date.dayOfWeekIndex() == 6) return true
        return occasionsForDate(date, OccasionCalendarType.ALL).any { it.isHoliday }
    }

    fun monthOccasionsByDay(
        jalaliYear: Int,
        jalaliMonth: Int,
        filter: OccasionCalendarType = OccasionCalendarType.ALL
    ): List<DayOccasionsEntry> {
        val length = JalaliCalendar.monthLength(jalaliYear, jalaliMonth)
        val list = mutableListOf<DayOccasionsEntry>()
        for (d in 1..length) {
            val jd = JalaliDate(jalaliYear, jalaliMonth, d)
            val occs = occasionsForDate(jd, filter)
            if (occs.isNotEmpty()) {
                val g = JalaliCalendar.jalaliToGregorian(jalaliYear, jalaliMonth, d)
                val h = HijriCalendar.gregorianToHijri(g.year, g.month, g.day)
                list.add(
                    DayOccasionsEntry(
                        jalaliDate = jd,
                        hijriDate = h,
                        gregorianDate = g,
                        occasions = occs,
                        isOfficialHoliday = occs.any { it.isHoliday } || jd.dayOfWeekIndex() == 6
                    )
                )
            }
        }
        return list
    }
}
