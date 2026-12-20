package spike.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.coroutines.launch

private const val PAGES = 3

@Composable
fun PagerScreen() {
  MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
    Surface(Modifier.fillMaxSize()) { Pages() }
  }
}

@Composable
private fun Pages() {
  val pagerState = rememberPagerState { PAGES }
  val scope = rememberCoroutineScope()
  var backCount by remember { mutableIntStateOf(0) }

  NavigationBackHandler(
    state = rememberNavigationEventState(NavigationEventInfo.None),
    isBackEnabled = pagerState.currentPage > 0,
  ) {
    backCount++
    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
  }

  // CI looks for this line to know the screen was composed.
  LaunchedEffect(Unit) { println("SPIKE_READY") }

  Column(
    Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    HorizontalPager(state = pagerState, modifier = Modifier.weight(1f).fillMaxWidth()) { page ->
      Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("第 ${page + 1} 頁", style = MaterialTheme.typography.headlineMedium)
          Text("左右滑動換頁，或從左緣往右滑返回上一頁", Modifier.padding(top = 12.dp))
        }
      }
    }
    Text("返回手勢觸發 $backCount 次")
    Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      repeat(PAGES) { index ->
        val color = if (index == pagerState.currentPage) {
          MaterialTheme.colorScheme.primary
        } else {
          MaterialTheme.colorScheme.outlineVariant
        }
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
      }
    }
    Button(
      onClick = {
        if (pagerState.currentPage < PAGES - 1) {
          scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
        }
      },
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text(if (pagerState.currentPage < PAGES - 1) "下一步" else "最後一頁")
    }
  }
}
