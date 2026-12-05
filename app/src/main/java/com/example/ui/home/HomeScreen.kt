package com.example.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.SavedSkin
import com.example.model.SkinModelType
import com.example.model.SkinStyle
import com.example.ui.ActiveSkinState
import com.example.ui.components.NeonCard
import com.example.ui.components.PixelCharacterFrontThumbnail
import com.example.ui.components.rememberDecodedBitmap
import com.example.ui.theme.CardNavySurface
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MutedBlueGrey
import com.example.ui.theme.NeonBorderBlue
import com.example.ui.theme.NeonCyan

private data class QuickTemplate(
    val title: String,
    val subtitle: String,
    val style: SkinStyle,
    val model: SkinModelType,
    val prompt: String
)

private val QUICK_TEMPLATES = listOf(
    QuickTemplate(
        title = "Ночной Аниме-Хакер",
        subtitle = "Slim • Аниме",
        style = SkinStyle.ANIME,
        model = SkinModelType.SLIM,
        prompt = "Парень в чёрно-синем худи с неоново-голубыми наушниками, тёмными волосами с чёлкой и светящимися синими глазами"
    ),
    QuickTemplate(
        title = "Кот-Неко с Заколкой",
        subtitle = "Slim • Милый",
        style = SkinStyle.CUTE,
        model = SkinModelType.SLIM,
        prompt = "Девушка с длинными чёрными волосами, кошачьими ушками, голубой заколкой, тёмной школьной курткой и белыми кроссовками"
    ),
    QuickTemplate(
        title = "Кибер-Воин 2099",
        subtitle = "Classic • Киберпанк",
        style = SkinStyle.CYBERPUNK,
        model = SkinModelType.CLASSIC,
        prompt = "Киберпанк боец в тёмно-синей техно-броне с бирюзовым неоновым визором, перчатками и светящимися полосами"
    ),
    QuickTemplate(
        title = "Ледяной Король Рун",
        subtitle = "Classic • Фэнтези",
        style = SkinStyle.FANTASY,
        model = SkinModelType.CLASSIC,
        prompt = "Фэнтези маг в тёмном плаще с золотой короной, белой и чёрной половинами волос и ледяными синими глазами"
    )
)

@Composable
fun HomeScreen(
    activeSkin: ActiveSkinState,
    librarySkins: List<SavedSkin>,
    onOpenGenerator: () -> Unit,
    onApplyTemplate: (description: String, style: SkinStyle, model: SkinModelType) -> Unit,
    onOpenActivePreview: () -> Unit,
    onOpenActiveEditor: () -> Unit,
    onOpenSavedSkin: (SavedSkin) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenSettings: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavyBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_launcher_art),
                        contentDescription = "Логотип Minecraft Skin AI",
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, NeonCyan.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    )
                    Column {
                        Text(
                            text = "Minecraft Skin AI",
                            style = MaterialTheme.typography.titleLarge,
                            color = IceWhite
                        )
                        Text(
                            text = "Нейросеть + локальный UV-движок",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonCyan
                        )
                    }
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("home_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Настройки",
                        tint = MutedBlueGrey
                    )
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, ElectricBlue.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(R.drawable.hero_night_castle),
                    contentDescription = "Ночной замок Minecraft",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x66050914),
                                    Color(0xCC050914),
                                    Color(0xF5050914)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = ElectricBlue.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "64×64 / 128×128 UV ENGINE",
                                style = MaterialTheme.typography.labelSmall,
                                color = IceWhite
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Создай настоящий скин по описанию",
                            style = MaterialTheme.typography.headlineMedium,
                            color = IceWhite
                        )
                        Button(
                            onClick = onOpenGenerator,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("home_create_skin_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Создать скин с ИИ", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        item {
            NeonCard(highlighted = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PixelCharacterFrontThumbnail(
                        bitmap = activeSkin.bitmap,
                        modelType = activeSkin.spec.modelType,
                        outerLayer = activeSkin.spec.outerLayer,
                        modifier = Modifier
                            .size(width = 78.dp, height = 112.dp)
                            .clickable(onClick = onOpenActivePreview)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "ТЕКУЩИЙ ПРОЕКТ",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan
                        )
                        Text(
                            text = activeSkin.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = IceWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${activeSkin.spec.style.labelRu} • ${activeSkin.spec.modelType.shortLabelRu}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedBlueGrey
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onOpenActivePreview,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_open_3d_button"),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                            ) {
                                Icon(Icons.Default.ViewInAr, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("3D-вид", style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = onOpenActiveEditor,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_open_editor_button"),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, NeonCyan)
                            ) {
                                Icon(Icons.Default.Brush, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Пиксели", color = NeonCyan, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Быстрые идеи для старта",
                    style = MaterialTheme.typography.titleLarge,
                    color = IceWhite
                )
                Image(
                    painter = painterResource(R.drawable.showcase_skins),
                    contentDescription = "Примеры стилей скинов",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(106.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, NeonBorderBlue, RoundedCornerShape(16.dp))
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(QUICK_TEMPLATES) { template ->
                        NeonCard(
                            modifier = Modifier.width(210.dp),
                            onClick = {
                                onApplyTemplate(template.prompt, template.style, template.model)
                            }
                        ) {
                            Text(
                                text = template.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = template.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = IceWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = template.prompt,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedBlueGrey,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Сохранённые скины (${librarySkins.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = IceWhite
                )
                OutlinedButton(
                    onClick = onOpenLibrary,
                    border = androidx.compose.foundation.BorderStroke(1.dp, NeonBorderBlue)
                ) {
                    Icon(Icons.Default.Collections, contentDescription = null, modifier = Modifier.size(16.dp), tint = NeonCyan)
                    Spacer(Modifier.width(6.dp))
                    Text("Все", color = NeonCyan)
                }
            }
        }

        if (librarySkins.isEmpty()) {
            item {
                NeonCard {
                    Text(
                        text = "Библиотека пока пуста",
                        style = MaterialTheme.typography.titleMedium,
                        color = IceWhite
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Сгенерируйте первый скин или откройте текущий проект в 3D-предпросмотре и нажмите «Сохранить».",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedBlueGrey
                    )
                }
            }
        } else {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(librarySkins.take(8), key = { it.id }) { item ->
                        val bmp = rememberDecodedBitmap(item.pngPath)
                        NeonCard(
                            modifier = Modifier.width(136.dp),
                            onClick = { onOpenSavedSkin(item) }
                        ) {
                            PixelCharacterFrontThumbnail(
                                bitmap = bmp,
                                modelType = item.modelType,
                                outerLayer = item.outerLayer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(104.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = IceWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.style.labelRu,
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
