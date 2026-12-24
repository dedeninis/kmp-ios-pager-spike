package spike.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.coroutines.launch

private object BrandOpeningColors {
    val Bg = Color(0xFF302719)
    val Cream = Color(0xFFF1E3C4)
    val Orange = Color(0xFFF0913A)
    val Olive = Color(0xFF6B5A17)
}

private data class WelcomePage(
    val icon: ImageVector,
    val title: String,
    val paragraphs: List<String>
)

private val WELCOME_PAGES = listOf(
    WelcomePage(
        icon = Icons.Filled.AutoAwesome,
        title = "拍一張照，AI 幫你填好",
        paragraphs = listOf(
            "拍下要送的東西，標題、分類和描述交給 AI 來寫。",
            "整格書架的書，也能一次批次上架。"
        )
    ),
    WelcomePage(
        icon = Icons.Filled.EmojiEvents,
        title = "送出去，累積點數與稱號",
        paragraphs = listOf(
            "有些物品免費，有些用點數換。點數只是讓價值差異更公平的工具，不能兌現，也不是買賣。",
            "新帳號送 100 點，一半可以立即使用。"
        )
    ),
)

/** 登入前的歡迎頁，共兩頁。 */
@Composable
fun WelcomeScreen(onFinish: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { WELCOME_PAGES.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == WELCOME_PAGES.lastIndex
    val colors = BrandOpeningColors

    // 第二頁按返回鍵回第一頁，而不是直接離開 App。
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = pagerState.currentPage > 0,
    ) {
        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
    }

    Column(modifier = Modifier.fillMaxSize().background(colors.Bg).systemBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onFinish) {
                Text("跳過", color = colors.Cream.copy(alpha = 0.7f))
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) { page ->
            val item = WELCOME_PAGES[page]
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier.size(96.dp).clip(CircleShape).background(colors.Olive),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = colors.Cream,
                        modifier = Modifier.size(44.dp)
                    )
                }
                Spacer(Modifier.height(28.dp))
                Text(
                    text = item.title,
                    color = colors.Cream,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                item.paragraphs.forEach { paragraph ->
                    Text(
                        text = paragraph,
                        color = colors.Cream.copy(alpha = 0.8f),
                        fontSize = 15.sp,
                        lineHeight = 23.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(WELCOME_PAGES.size) { index ->
                val selected = index == pagerState.currentPage
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (selected) 8.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (selected) colors.Orange else colors.Cream.copy(alpha = 0.3f))
                )
            }
        }

        Button(
            onClick = {
                if (isLastPage) {
                    onFinish()
                } else {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = colors.Orange, contentColor = colors.Bg),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(if (isLastPage) "開始使用" else "下一步", fontWeight = FontWeight.Bold)
        }
    }
}
