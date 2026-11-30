package com.example.screencapture

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Paper = Color(0xFFF8F7F1)
private val Ink = Color(0xFF1E342D)
private val Muted = Color(0xFF56665D)
private val Forest = Color(0xFF183D32)
private val Sage = Color(0xFFDAE9DA)
private val Gold = Color(0xFFFFD782)
private val Rule = Color(0xFFDDDFD5)
private val Surface = Color(0xFFFFFEFA)
private val CardShape = RoundedCornerShape(20.dp)
private val palette = lightColorScheme(
    primary = Forest, onPrimary = Color.White, surface = Surface,
    onSurface = Ink, onSurfaceVariant = Muted, background = Paper
)

private data class CaptureMode(
    val icon: Int, val title: String, val summary: String, val guide: String,
    val tint: Color, val tile: Color
)

private val modes = listOf(
    CaptureMode(R.drawable.glyph_single, "單張截圖", "儲存目前的畫面", "切換到想保留的畫面，點懸浮工具列的「單張截圖」。工具列會暫時隱藏，存好後再出現。",
        Forest, Sage),
    CaptureMode(R.drawable.glyph_stitch, "拼接長圖", "將捲動畫面接成一張長圖", "點「拼接長圖」後，每次往下捲約半個畫面，讓上下兩段有重疊。捲到想結束的位置後，點通知裡的「完成」。",
        Color(0xFF7F531E), Color(0xFFF8E7C6)),
    CaptureMode(R.drawable.glyph_pages, "分段截圖", "每個停留的畫面各存一張", "點「分段截圖」後，慢慢往下捲，在想保留的地方稍作停留。點通知裡的「完成」結束擷取。",
        Color(0xFF765344), Color(0xFFF1DFD5))
)

@Composable
private fun Glyph(id: Int, tint: Color, modifier: Modifier = Modifier, description: String? = null) {
    Icon(painterResource(id), description, modifier, tint)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CaptureScreen(running: Boolean, feedback: String?, onToggle: () -> Unit, onOpenFolder: () -> Unit) {
    var showHelp by rememberSaveable { mutableStateOf(false) }
    var expanded by rememberSaveable { mutableIntStateOf(-1) }
    MaterialTheme(colorScheme = palette) {
        Box(Modifier.fillMaxSize().background(Paper).windowInsetsPadding(WindowInsets.safeDrawing), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = 560.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp).padding(top = 14.dp, bottom = 26.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(36.dp).background(Forest, RoundedCornerShape(11.dp)), contentAlignment = Alignment.Center) {
                        Glyph(R.drawable.glyph_finder, Gold, Modifier.size(24.dp))
                    }
                    Text("螢幕擷取", Modifier.weight(1f).padding(start = 10.dp), color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { showHelp = true }) {
                        Glyph(R.drawable.glyph_help, Muted, Modifier.size(24.dp), "使用說明")
                    }
                }
                Spacer(Modifier.height(16.dp))
                CaptureHero(running, onToggle)
                if (feedback != null) {
                    Text(feedback, Modifier.padding(top = 10.dp).semantics { liveRegion = LiveRegionMode.Polite },
                        color = Ink, style = MaterialTheme.typography.bodyMedium)
                }
                SectionTitle("擷取方式")
                Column(Modifier.fillMaxWidth().clip(CardShape).background(Surface).border(1.dp, Rule, CardShape)) {
                    modes.forEachIndexed { index, mode ->
                        if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = Rule)
                        val open = index == expanded
                        Column(Modifier.fillMaxWidth().clickable(role = Role.Button) { expanded = if (open) -1 else index }
                            .semantics { stateDescription = if (open) "已展開" else "已收合" }
                            .padding(horizontal = 16.dp, vertical = 13.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(Modifier.size(44.dp).background(mode.tile, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                                    Glyph(mode.icon, mode.tint, Modifier.size(25.dp))
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(mode.title, color = Ink, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold)
                                    Text(mode.summary, color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
                                }
                                Glyph(R.drawable.glyph_down, Muted, Modifier.size(19.dp).rotate(if (open) 180f else 0f))
                            }
                            AnimatedVisibility(open) {
                                Text(mode.guide, Modifier.padding(top = 12.dp), style = MaterialTheme.typography.bodyMedium, color = Muted)
                            }
                        }
                    }
                }
                SectionTitle("儲存位置")
                Row(Modifier.fillMaxWidth().clip(CardShape).background(Color(0xFFEAF0E5))
                    .clickable(role = Role.Button, onClick = onOpenFolder).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Glyph(R.drawable.glyph_folder, Forest, Modifier.size(28.dp))
                    Column(Modifier.weight(1f)) {
                        Text("截圖資料夾", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Pictures / Screenshot Capture", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
                    }
                    Glyph(R.drawable.glyph_right, Forest, Modifier.size(21.dp))
                }
            }
        }
        if (showHelp) {
            ModalBottomSheet(onDismissRequest = { showHelp = false }, containerColor = Surface,
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(15.dp)) {
                    Text("使用說明", Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Ink)
                    HelpItem("啟用與授權", "允許顯示在其他 App 上層，再依系統提示授權螢幕擷取。開啟通知後，就能從通知列結束長截圖。")
                    HelpItem("移動工具列", "按住任一工具並拖曳，就能移到螢幕邊緣。點「擷取首頁」可回到這裡查看操作方式。")
                    HelpItem("結束擷取", "在首頁停用工具列即可結束這次授權。「關閉工具」會同時離開本程式。")
                    Button(onClick = { showHelp = false }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) { Text("知道了") }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Row(Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 11.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(title, Modifier.semantics { heading() }, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        HorizontalDivider(Modifier.weight(1f), color = Rule)
    }
}

@Composable
private fun CaptureHero(running: Boolean, onToggle: () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
        .background(Brush.linearGradient(listOf(Color(0xFF163B31), Color(0xFF295444))))) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val showArt = maxWidth >= 265.dp && LocalDensity.current.fontScale < 1.6f
            val artWidth = (maxWidth * 0.39f).coerceAtMost(158.dp)
            if (showArt) {
                Box(Modifier.align(Alignment.CenterEnd).padding(end = 12.dp).size(artWidth), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize()) {
                        val step = size.width / 13f
                        for (x in 1..12) for (y in 1..12) {
                            drawCircle(Color.White.copy(alpha = 0.14f), 0.75.dp.toPx(), Offset(x * step, y * step))
                        }
                        val tick = size.width * .10f
                        val inset = 2.dp.toPx()
                        for (x in listOf(inset, size.width - inset)) for (y in listOf(inset, size.height - inset)) {
                            val start = Offset(x, y)
                            val color = Gold.copy(alpha = .68f)
                            drawLine(color, start, Offset(x + if (x == inset) tick else -tick, y), 1.dp.toPx())
                            drawLine(color, start, Offset(x, y + if (y == inset) tick else -tick), 1.dp.toPx())
                        }
                    }
                    Image(painterResource(R.drawable.capture_cat), null, Modifier.fillMaxSize(.90f))
                }
            }
            Column(Modifier.padding(start = 20.dp, end = if (showArt) artWidth + 18.dp else 20.dp, top = 20.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(Modifier.background(Color.White.copy(alpha = .10f), CircleShape).padding(horizontal = 10.dp, vertical = 4.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.size(6.dp).background(if (running) Color(0xFF9EE2AD) else Gold, CircleShape))
                    Text(if (running) "已啟用" else "尚未啟用", color = Color.White, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium)
                }
                Text("懸浮擷取", Modifier.semantics { heading() }, color = Color.White, fontSize = 30.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold)
                Text(if (running) "切換到想截圖的畫面，從工具列選擇擷取方式。" else "在其他 App 上方顯示工具列，隨時截圖或接長圖。",
                    color = Color(0xFFD6E5D9), fontSize = 14.sp, lineHeight = 21.sp)
            }
        }
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
            .clip(RoundedCornerShape(14.dp)).background(if (running) Sage else Gold)
            .clickable(role = Role.Button, onClick = onToggle).heightIn(min = 50.dp).padding(horizontal = 15.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Glyph(if (running) R.drawable.glyph_stop else R.drawable.glyph_finder, Forest, Modifier.size(21.dp))
            Text(if (running) "停用懸浮工具列" else "啟用懸浮工具列", Modifier.weight(1f), color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Glyph(R.drawable.glyph_right, Forest, Modifier.size(20.dp))
        }
    }
}

@Composable
private fun HelpItem(title: String, text: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, color = Ink, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(text, color = Muted, style = MaterialTheme.typography.bodyMedium)
    }
}
