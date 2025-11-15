package com.badro.hayatiai.logic

import com.badro.hayatiai.data.model.Routine
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.TextStyle
import java.util.*

object RoutineGenerator {

    // هذه الدالة تنشئ روتين بناءً على اهتمامات المستخدم والوقت الحالي
    fun generateRoutine(interests: List<String>): Routine {
        val today = LocalDate.now()
        val dayOfWeek = today.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("ar"))
        val hour = LocalTime.now().hour

        // تحديد الفترة الزمنية من اليوم
        val isMorning = hour in 5..11
        val isAfternoon = hour in 12..17
        val isEvening = hour in 18..23

        // تحويل قائمة الاهتمامات إلى نص مفصول بـ "،"
        val interestText = interests.joinToString("، ")

        // نص الروتين اليومي حسب الوقت
        val daily = when {
            isMorning -> "ابدأ صباحك بنشاط مع ${suggestActivity(interests)}"
            isAfternoon -> "استغل الظهيرة في ${suggestActivity(interests)}"
            isEvening -> "اجعل مساءك هادئًا مع ${suggestActivity(interests)}"
            else -> "خذ قسطًا من الراحة واستعد لغدٍ جديد"
        }

        // الروتين الأسبوعي حسب اليوم الحالي
        val weekly = "كل $dayOfWeek خصص وقتًا لـ ${suggestActivity(interests)} بشكل أعمق."

        // الروتين الشهري
        val monthly = "في نهاية كل شهر، قيّم تقدمك في $interestText وضع خطة جديدة."

        // إرجاع كائن Routine مع القيم الأربعة المطلوبة
        return Routine(
            interests = interestText,
            dailyRoutine = daily,
            weeklyRoutine = weekly,
            monthlyRoutine = monthly
        )
    }

    // دالة مساعدة تعطي اقتراحًا بناءً على الاهتمامات
    private fun suggestActivity(interests: List<String>): String {
        return when {
            interests.contains("الرياضة") -> "ممارسة التمارين"
            interests.contains("القراءة") -> "قراءة كتاب جديد"
            interests.contains("البرمجة") -> "تعلم مهارة برمجية"
            interests.contains("الكتابة") -> "كتابة مقالة"
            interests.contains("الرسم") -> "الرسم الإبداعي"
            else -> "نشاط تحبه"
        }
    }
}
