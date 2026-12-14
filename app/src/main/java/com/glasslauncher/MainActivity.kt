
package com.glasslauncher

import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

data class LauncherApp(
    val name: String,
    val packageName: String,
    val icon: Drawable
)

enum class LauncherStyle {
    DARK, GLASS, DARK_COLOR, GLASS_COLOR
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            GlassLauncher()
        }
    }
}

@Composable
fun GlassLauncher() {

    val context = androidx.compose.ui.platform.LocalContext.current

    var search by remember { mutableStateOf("") }
    var selectedStyle by remember {
        mutableStateOf(LauncherStyle.GLASS)
    }
    var showSettings by remember { mutableStateOf(false) }

    val apps = remember {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        context.packageManager
            .queryIntentActivities(intent, 0)
            .mapNotNull { info ->
                try {
                    LauncherApp(
                        name = info.loadLabel(context.packageManager).toString(),
                        packageName = info.activityInfo.packageName,
                        icon = info.loadIcon(context.packageManager)
                    )
                } catch (_: Exception) {
                    null
                }
            }
            .distinctBy { it.packageName }
            .sortedBy { it.name.lowercase() }
    }

    val filteredApps = apps.filter {
        it.name.contains(search, ignoreCase = true)
    }

    val background = when (selectedStyle) {
        LauncherStyle.DARK -> Color(0xFF111111)
        LauncherStyle.GLASS -> Color(0xFFE9F0ED)
        LauncherStyle.DARK_COLOR -> Color(0xFF101820)
        LauncherStyle.GLASS_COLOR -> Color(0xFFE6F0FF)
    }

    val surface = when (selectedStyle) {
        LauncherStyle.DARK -> Color(0xFF242424)
        LauncherStyle.GLASS -> Color(0xFFFFFFFF)
        LauncherStyle.DARK_COLOR -> Color(0xFF202D3A)
        LauncherStyle.GLASS_COLOR -> Color(0xFFFFFFFF)
    }

    val foreground = if (
        selectedStyle == LauncherStyle.DARK ||
        selectedStyle == LauncherStyle.DARK_COLOR
    ) Color.White else Color(0xFF17251D)

    val accent = when (selectedStyle) {
        LauncherStyle.DARK -> Color(0xFFBBBBBB)
        LauncherStyle.GLASS -> Color(0xFF168653)
        LauncherStyle.DARK_COLOR -> Color(0xFF62B5FF)
        LauncherStyle.GLASS_COLOR -> Color(0xFF547FE8)
    }

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(background)
                .padding(horizontal = 20.dp)
        ) {

            Spacer(Modifier.height(28.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "GLASS",
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold,
                        color = foreground
                    )
                    Text(
                        "Your space. Your style.",
                        fontSize = 13.sp,
                        color = foreground.copy(alpha = 0.65f)
                    )
                }

                TextButton(
                    onClick = { showSettings = !showSettings }
                ) {
                    Text(
                        if (showSettings) "Apps" else "Appearance",
                        color = accent
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            if (showSettings) {

                Text(
                    "Choose your style",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = foreground
                )

                Spacer(Modifier.height(16.dp))

                val styles = listOf(
                    LauncherStyle.DARK to "Dark",
                    LauncherStyle.GLASS to "Liquid Glass",
                    LauncherStyle.DARK_COLOR to "Dark + Color",
                    LauncherStyle.GLASS_COLOR to "Liquid Glass + Color"
                )

                styles.forEach { (style, title) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .background(
                                surface,
                                RoundedCornerShape(18.dp)
                            )
                            .clickable {
                                selectedStyle = style
                            }
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            title,
                            color = foreground,
                            modifier = Modifier.weight(1f),
                            fontSize = 16.sp
                        )

                        if (selectedStyle == style) {
                            Text(
                                "✓",
                                color = accent,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

            } else {

                Text(
                    "All applications",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = foreground
                )

                Spacer(Modifier.height(14.dp))

                BasicTextField(
                    value = search,
                    onValueChange = { search = it },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            surface,
                            RoundedCornerShape(18.dp)
                        )
                        .padding(17.dp),
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = foreground,
                        fontSize = 15.sp
                    ),
                    decorationBox = { innerTextField ->
                        Box {
                            if (search.isEmpty()) {
                                Text(
                                    "Search applications...",
                                    color = foreground.copy(alpha = 0.5f)
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                Spacer(Modifier.height(18.dp))

                Text(
                    "${filteredApps.size} applications",
                    fontSize = 12.sp,
                    color = foreground.copy(alpha = 0.55f)
                )

                Spacer(Modifier.height(12.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    items(filteredApps) { app ->

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable {
                                    val launchIntent =
                                        context.packageManager
                                            .getLaunchIntentForPackage(
                                                app.packageName
                                            )

                                    launchIntent?.let {
                                        context.startActivity(it)
                                    }
                                }
                                .padding(vertical = 5.dp)
                        ) {

                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .background(
                                        surface,
                                        RoundedCornerShape(19.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                AndroidView(
                                    factory = { ctx ->
                                        ImageView(ctx).apply {
                                            scaleType =
                                                ImageView.ScaleType.FIT_CENTER
                                            setImageDrawable(app.icon)
                                        }
                                    },
                                    modifier = Modifier
                                        .size(38.dp)
                                )
                            }

                            Spacer(Modifier.height(7.dp))

                            Text(
                                app.name,
                                color = foreground,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
