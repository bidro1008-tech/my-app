package com.badro.hayatiai.data

import java.util.Calendar

object DailyRoutineProvider {

    // يمكنك لاحقًا تعديل هذه القيم أو جعلها تقرأ من DataStore
    fun getTodayRoutine(): String {
        return when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "ابدأ أسبوعك بنشاط ✨ مارس 10 دقائق من التمارين."
            Calendar.TUESDAY -> "نظم مهامك وراجع أهدافك 📝."
            Calendar.WEDNESDAY -> "خذ استراحة قصيرة وتأمل يومك ☕."
            Calendar.THURSDAY -> "اعمل بتركيز لكن لا تنسَ الراحة 🌿."
            Calendar.FRIDAY -> "يوم الجمعة 🌙، خذ وقتك للعبادة والراحة."
            Calendar.SATURDAY -> "استمتع بوقتك مع العائلة 👨‍👩‍👧‍👦."
            Calendar.SUNDAY -> "ابدأ التحضير لأسبوع جديد بنشاط 🚀."
            else -> "استمتع بيومك وابتسم 😊."
        }
    }

    // اختياري: دالة تقبل نوع تفضيل لتخصيص النص حسب "صحي" أو "ذهني" إلخ
    fun getTodayRoutine(type: String?): String {
        val base = getTodayRoutine()
        return when (type) {
            "health" -> "$base نصائح صحية: شرب ماء ومشي 15 دقيقة."
            "mind" -> "$base نصائح ذهنية: قراءة 20 دقيقة أو تأمل."
            else -> base
        }
    }
}


