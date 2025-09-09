package com.reminderapp.presentation.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.reminderapp.MainActivity
import dagger.hilt.android.EntryPointAccessors

class ReminderWidget : GlanceAppWidget() {
    
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context,
            ReminderWidgetEntryPoint::class.java
        )
        
        val repository = entryPoint.reminderRepository()
        
        provideContent {
            GlanceTheme {
                ReminderWidgetContent(context, repository)
            }
        }
    }
}

@Composable
fun ReminderWidgetContent(
    context: Context,
    repository: com.reminderapp.domain.repository.ReminderRepository
) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(Color.White))
            .padding(16.dp)
            .clickable(actionStartActivity<MainActivity>()),
        verticalAlignment = Alignment.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Заголовок виджета
        Text(
            text = "Напоминания",
            style = TextStyle(
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = ColorProvider(Color.Black)
            ),
            modifier = GlanceModifier.padding(bottom = 8.dp)
        )
        
        // Список ближайших напоминаний
        ReminderList(repository)
        
        Spacer(modifier = GlanceModifier.height(8.dp))
        
        // Кнопка для открытия приложения
        Text(
            text = "Нажмите для открытия",
            style = TextStyle(
                fontSize = 12.sp,
                color = ColorProvider(Color.Gray),
                textAlign = TextAlign.Center
            )
        )
    }
}

@Composable
fun ReminderList(repository: com.reminderapp.domain.repository.ReminderRepository) {
    // Здесь будет логика получения и отображения напоминаний
    // Для простоты показываем статичный контент
    Column {
        repeat(3) { index ->
            ReminderItem(
                title = "Напоминание ${index + 1}",
                time = "${10 + index}:00"
            )
            if (index < 2) {
                Spacer(modifier = GlanceModifier.height(4.dp))
            }
        }
    }
}

@Composable
fun ReminderItem(title: String, time: String) {
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(ColorProvider(Color(0xFFF5F5F5)))
            .padding(8.dp),
        horizontalAlignment = Alignment.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = GlanceModifier.defaultWeight()
        ) {
            Text(
                text = title,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = ColorProvider(Color.Black)
                )
            )
            Text(
                text = time,
                style = TextStyle(
                    fontSize = 12.sp,
                    color = ColorProvider(Color.Gray)
                )
            )
        }
    }
}