
package com.glasslauncher

import android.content.Intent
import android.os.Bundle
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow

private val page = Color(0xFFF5F6F8)
private val ink = Color(0xFF17191D)
private val green = Color(0xFF287B58)

enum class IconStyle(val title: String, val subtitle: String) {
    GLASS("Glassify", "زجاج شفاف"),
    DARK("Darkify", "داكن"),
    GLASS_COLOR("Glassify Color", "زجاج ملون"),
    DARK_COLOR("Darkify Color", "داكن ملون")
}

data class AppEntry(
    val name: String,
    val packageName: String,
    val icon: android.graphics.drawable.Drawable
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LauncherScreen() }
    }
}

@Composable
fun LauncherScreen() {
    val context = LocalContext.current
    val pm = context.packageManager
    var style by remember { mutableStateOf(IconStyle.GLASS) }
    var query by remember { mutableStateOf("") }

    val apps = remember {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .map {
                AppEntry(
                    it.loadLabel(pm).toString(),
                    it.activityInfo.packageName,
                    it.loadIcon(pm)
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.name.lowercase() }
    }

    val filtered = apps.filter { it.name.contains(query, true) }

    MaterialTheme {
        Column(
            Modifier.fillMaxSize().background(page).padding(horizontal = 18.dp)
        ) {
            Spacer(Modifier.height(30.dp))
            Text("GLASS", fontSize = 29.sp, fontWeight = FontWeight.Bold, color = ink)
            Text("Your icons. Your style.", color = Color.Gray, fontSize = 13.sp)
            Spacer(Modifier.height(24.dp))

            Text("ICON STYLES", fontSize = 12.sp, color = green, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))

            IconStyle.values().forEach { item ->
                Row(
                    Modifier.fillMaxWidth()
                        .padding(bottom = 9.dp)
                        .shadow(if (style == item) 3.dp else 0.dp, RoundedCornerShape(17.dp))
                        .clip(RoundedCornerShape(17.dp))
                        .background(if (style == item) Color.White else Color(0xFFEDEFF1))
                        .clickable { style = item }
                        .padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(43.dp).clip(RoundedCornerShape(13.dp))
                            .background(styleColor(item)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("G", color = styleForeground(item), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(13.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.title, color = ink, fontWeight = FontWeight.SemiBold)
                        Text(item.subtitle, color = Color.Gray, fontSize = 12.sp)
                    }
                    RadioButton(selected = style == item, onClick = { style = item })
                }
            }

            Spacer(Modifier.height(14.dp))
            Text("APPLICATIONS", fontSize = 12.sp, color = green, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("ابحث عن تطبيق...") },
                singleLine = true,
                shape = RoundedCornerShape(15.dp)
            )

            Spacer(Modifier.height(12.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(17.dp),
                contentPadding = PaddingValues(bottom = 25.dp)
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable {
                            val launch = pm.getLaunchIntentForPackage(app.packageName)
                            if (launch != null) context.startActivity(launch)
                        }
                    ) {
                        Box(
                            Modifier.size(58.dp)
                                .clip(RoundedCornerShape(17.dp))
                                .background(styleColor(style)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = app.icon.toBitmapImage(),
                                contentDescription = app.name,
                                modifier = Modifier.size(37.dp)
                                    .graphicsLayer {
                                        alpha = if (style == IconStyle.GLASS) 0.78f else 1f
                                    },
                                colorFilter = when (style) {
                                    IconStyle.DARK -> ColorFilter.tint(Color(0xFF34383D))
                                    IconStyle.DARK_COLOR -> ColorFilter.tint(Color(0xFF8A9A91))
                                    else -> null
                                }
                            )
                        }
                        Spacer(Modifier.height(5.dp))
                        Text(
                            app.name,
                            fontSize = 10.sp,
                            color = ink,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

private fun styleColor(style: IconStyle): Color = when (style) {
    IconStyle.GLASS -> Color(0xFFDDE9E5)
    IconStyle.DARK -> Color(0xFF24272B)
    IconStyle.GLASS_COLOR -> Color(0xFFDCE8F8)
    IconStyle.DARK_COLOR -> Color(0xFF303A40)
}

private fun styleForeground(style: IconStyle): Color = when (style) {
    IconStyle.DARK, IconStyle.DARK_COLOR -> Color.White
    else -> green
}

private fun android.graphics.drawable.Drawable.toBitmapImage(): ImageBitmap {
    val bitmap = android.graphics.Bitmap.createBitmap(
        intrinsicWidth.coerceAtLeast(1),
        intrinsicHeight.coerceAtLeast(1),
        android.graphics.Bitmap.Config.ARGB_8888
    )
    val canvas = android.graphics.Canvas(bitmap)
    setBounds(0, 0, canvas.width, canvas.height)
    draw(canvas)
    return bitmap.asImageBitmap()
}
