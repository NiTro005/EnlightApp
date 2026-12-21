
package com.example.enlightapp.presentation.util

import androidx.annotation.DrawableRes
import com.example.enlightapp.R
import com.example.enlightapp.domain.model.CourseType

@DrawableRes
fun courseTypeImage(type: CourseType?): Int {
    return when (type?.name?.uppercase()?.trim()) {
        "MENTAL" -> R.drawable.course_mental
        "PHYSICAL" -> R.drawable.course_physical
        "FINANCIAL" -> R.drawable.course_financial
        "SOCIAL" -> R.drawable.course_social
        "CREATIVE" -> R.drawable.course_creative
        "LIFESTYLE" -> R.drawable.course_lifestyle
        "EDUCATION" -> R.drawable.course_education
        else -> R.drawable.course_education
    }
}
