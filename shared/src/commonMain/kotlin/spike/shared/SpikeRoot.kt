package spike.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/** 先顯示歡迎頁，按「跳過」或「開始使用」後換成原本的翻頁測試畫面。 */
@Composable
fun SpikeRoot() {
  var welcomeDone by rememberSaveable { mutableStateOf(false) }

  // CI looks for this line to know the screen was composed.
  LaunchedEffect(Unit) { println("SPIKE_READY") }

  if (welcomeDone) PagerScreen() else WelcomeScreen(onFinish = { welcomeDone = true })
}
