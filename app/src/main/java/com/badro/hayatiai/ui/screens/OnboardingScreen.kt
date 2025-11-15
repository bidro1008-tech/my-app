package com.badro.hayatiai.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.badro.hayatiai.R
import com.badro.hayatiai.models.UserType
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    onFinished: (UserType) -> Unit
) {
    val pages = listOf(
        OnboardingPage(
            R.drawable.ic_onboarding_1,
            "مرحباً بك في Hayatiai 👋",
            "ذكاؤك + ذكاء Hayatiai = حياة منظمة وسعيدة."
        ),
        OnboardingPage(
            R.drawable.ic_onboarding_2,
            "خطط يومك بذكاء 🧭",
            "دع الذكاء الاصطناعي ينشئ روتينك المثالي حسب نمط حياتك."
        )
    )

    val pagerState = rememberPagerState(initialPage = 0) { pages.size }
    val scope = rememberCoroutineScope()

    // 🌈 خلفية متدرجة خفيفة متوافقة مع الوضع الحالي
    val gradient = Brush.verticalGradient(
        listOf(
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.background.copy(alpha = 0.95f)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            // 🔹 زر "تخطي"
            if (pagerState.currentPage < pages.lastIndex) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { onFinished(UserType.GUEST) }) {
                        Text(
                            "تخطي",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 🔹 المحتوى الرئيسي (صفحات الانزلاق)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                OnboardingPageContent(pageData = pages[page])
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 🔹 مؤشرات الصفحات (دوائر)
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                repeat(pages.size) { index ->
                    val selected = pagerState.currentPage == index
                    val alpha by animateFloatAsState(if (selected) 1f else 0.3f)
                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .size(if (selected) 12.dp else 8.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = alpha),
                                shape = MaterialTheme.shapes.small
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 🔹 زر "التالي" أو "ابدأ الآن"
            Button(
                onClick = {
                    if (pagerState.currentPage == pages.lastIndex) {
                        onFinished(UserType.REGISTERED)
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = if (pagerState.currentPage == pages.lastIndex) "ابدأ الآن" else "التالي",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            // 🔹 زر "جرب كزائر"
            AnimatedVisibility(visible = pagerState.currentPage == pages.lastIndex) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { onFinished(UserType.GUEST) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text("جرّب كزائر", fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingPageContent(pageData: OnboardingPage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = pageData.imageRes),
            contentDescription = pageData.title,
            modifier = Modifier
                .size(230.dp)
                .padding(bottom = 24.dp)
        )

        Text(
            text = pageData.title,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Text(
            text = pageData.description,
            style = MaterialTheme.typography.bodyLarge.copy(
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            ),
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.9f),
            modifier = Modifier.padding(horizontal = 20.dp)
        )
    }
}

data class OnboardingPage(
    val imageRes: Int,
    val title: String,
    val description: String
)
