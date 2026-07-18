package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AdminInfoScreen(
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0C))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(scrollState)
                .padding(16.dp),
            horizontalAlignment = Alignment.End
        ) {
            // Header Logo
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "لوحة التحكم للآدمن ⚙️",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Right
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = null,
                    tint = Color(0xFFEA580C),
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Info Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFEA580C).copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF141418))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "كيف تتحكم بالتطبيق عبر لوحة HTML فايربيس؟",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Right
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "لقد تم إنشاء ملف آدمن HTML كامل وجميل ومستقل باسم admin_panel.html في جذر المشروع. يمكنك نسخه وفتحه على أي متصفح ويب على الكمبيوتر أو الهاتف للتحكم الكامل بقاعدة بيانات فايربيس الخاصة بالتطبيق لإضافة الأنميات والحلقات وإرسال التنبيهات المباشرة فوراً.",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Right,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Step 1
            AdminStepItem(
                stepNumber = "١",
                title = "افتح ملف admin_panel.html",
                desc = "الملف متواجد في المجلد الرئيسي للبرنامج. يمكنك فتحه مباشرة في متصفح جوجل كروم أو أي متصفح لتبدأ بإدخال البيانات."
            )

            // Step 2
            AdminStepItem(
                stepNumber = "٢",
                title = "إضافة وتعديل بيانات الأنميات",
                desc = "تتيح لك اللوحة إضافة عنوان الأنمي بالكامل (عربي/إنجليزي)، رابط الصورة، التقييم، التصنيف، الحالة (مستمر أو منتهي) وحفظها فوراً لتظهر لدى المستخدمين تلقائياً."
            )

            // Step 3
            AdminStepItem(
                stepNumber = "٣",
                title = "إدارة حلقات الأنمي",
                desc = "يمكنك اختيار الأنمي المطلوب وإضافة الحلقات برابط الفيديو المباشر وحجم الملف ليتمكن المستخدمون من المشاهدة الفائقة أو التحميل للمشاهدة بدون إنترنت."
            )

            // Step 4
            AdminStepItem(
                stepNumber = "٤",
                title = "تنبيهات الحلقات الجديدة 🔔",
                desc = "عند إضافة حلقة جديدة، سيقوم النظام تلقائياً بإضافة تنبيه يظهر في جرس الإشعارات بالتطبيق لإخبار المشاهدين بتوافر الحلقة فوراً بجودة عالية."
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Connection Config info
            Text(
                text = "معلومات الاتصال بقاعدة بيانات Firebase:",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF0F0F14))
                    .border(1.dp, Color(0xFF1F1F24), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Realtime Database URL:",
                        color = Color(0xFFF97316),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "https://studio-1737295542-906cd-default-rtdb.firebaseio.com",
                        color = Color.White,
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Unity Game ID: 6157767",
                        color = Color.White,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
fun AdminStepItem(
    stepNumber: String,
    title: String,
    desc: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Right
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = desc,
                color = Color(0xFF94A3B8),
                fontSize = 11.sp,
                textAlign = TextAlign.Right,
                lineHeight = 16.sp
            )
        }

        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(Color(0x33EA580C)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stepNumber,
                color = Color(0xFFEA580C),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
