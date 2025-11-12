package com.example.androidmusic.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import android.widget.Toast
import com.example.androidmusic.R

data class ActivityItem(val iconRes: Int, val description: String)

@Composable
fun ProfileScreen(
    tracksCount: Int,
    likesCount: Int,
    followersCount: Int,
    recentActivitiesInit: List<ActivityItem>
) {
    val context = LocalContext.current

    var userName by remember { mutableStateOf("Имя Пользователя") }
    var userHandle by remember { mutableStateOf("@username") }

    val recentActivities = remember { mutableStateListOf<ActivityItem>().apply { addAll(recentActivitiesInit) } }

    var showEditDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Верхняя часть: аватар и имя
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.profile_avatar),
                contentDescription = "Avatar",
                modifier = Modifier.size(80.dp).clip(RoundedCornerShape(40.dp))
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(userName, style = MaterialTheme.typography.titleLarge)
                Text(userHandle, style = MaterialTheme.typography.bodyMedium)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Статистика
        Row(horizontalArrangement = Arrangement.SpaceAround, modifier = Modifier.fillMaxWidth()) {
            ProfileStat(count = tracksCount, label = "Треки")
            ProfileStat(count = likesCount, label = "Лайки")
            ProfileStat(count = followersCount, label = "Подписчики")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Кнопки действий
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { showEditDialog = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Редактировать профиль")
            }
            OutlinedButton(onClick = { showSettingsDialog = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Настройки")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Диалог редактирования
        if (showEditDialog) {
            AlertDialog(
                onDismissRequest = { showEditDialog = false },
                title = { Text("Редактировать профиль") },
                text = {
                    Column {
                        OutlinedTextField(
                            value = userName,
                            onValueChange = { userName = it },
                            label = { Text("Имя") }
                        )
                        OutlinedTextField(
                            value = userHandle,
                            onValueChange = { userHandle = it },
                            label = { Text("Handle") }
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        recentActivities.add(ActivityItem(R.drawable.heart, "Редактировал профиль"))
                        showEditDialog = false
                    }) { Text("Сохранить") }
                },
                dismissButton = {
                    OutlinedButton(onClick = { showEditDialog = false }) { Text("Отмена") }
                }
            )
        }

        // Диалог настроек
        if (showSettingsDialog) {
            AlertDialog(
                onDismissRequest = { showSettingsDialog = false },
                title = { Text("Настройки") },
                text = { Text("Здесь можно настроить уведомления, тему и другие параметры") },
                confirmButton = {
                    Button(onClick = {
                        Toast.makeText(context, "Настройки сохранены", Toast.LENGTH_SHORT).show()
                        showSettingsDialog = false
                    }) { Text("ОК") }
                }
            )
        }

        // Недавняя активность с прокруткой
        Text("Недавняя активность", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(recentActivities.reversed()) { activity ->
                Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = activity.iconRes),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(activity.description)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileStat(count: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$count", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
