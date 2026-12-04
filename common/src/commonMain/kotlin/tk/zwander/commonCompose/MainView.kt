package tk.zwander.commonCompose

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.linroid.ketch.api.DownloadState
import dev.zwander.kmp.platform.HostOS
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import tk.zwander.common.GradleConfig
import tk.zwander.common.generated.resources.Res
import tk.zwander.common.generated.resources.dragon_mark
import tk.zwander.common.tools.AuthParamsHandler
import tk.zwander.common.util.ketch
import tk.zwander.commonCompose.view.LocalPagerState
import tk.zwander.commonCompose.view.LocalUseTransparencyEffects
import tk.zwander.commonCompose.view.components.BifrostTheme
import tk.zwander.commonCompose.view.components.TabView
import tk.zwander.commonCompose.view.components.pages
import kotlin.time.ExperimentalTime

/**
 * The main UI view.
 */
@ExperimentalTime
@Composable
fun MainView(
    modifier: Modifier = Modifier,
    fullPadding: PaddingValues = PaddingValues(),
) {
    val scope = rememberCoroutineScope()

    val pagerState = LocalPagerState.current

    LaunchedEffect(null) {
        ketch.start()
        ketch.tasks.value.forEach {
            if (it.state.value is DownloadState.Completed) {
                it.remove()
            }
        }

        AuthParamsHandler.extractFile()
    }

    BifrostTheme {
        val useTransparency = LocalUseTransparencyEffects.current

        Surface(
            color = if (useTransparency) Color.Transparent else MaterialTheme.colorScheme.surface,
        ) {
            CompositionLocalProvider(
                LocalContentColor provides if (useTransparency) MaterialTheme.colorScheme.onBackground else LocalContentColor.current,
            ) {
                Column(
                    modifier = modifier.fillMaxSize()
                        .padding(fullPadding),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(max = 1200.dp)
                            .align(Alignment.CenterHorizontally)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .height(56.dp)
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Image(
                                painter = painterResource(Res.drawable.dragon_mark),
                                contentDescription = null,
                                modifier = Modifier.size(34.dp),
                            )
                            Spacer(Modifier.size(12.dp))
                            Text(
                                text = GradleConfig.appName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        HorizontalPager(
                            state = pagerState,
                            pageSpacing = 8.dp,
                            userScrollEnabled = HostOS.current == HostOS.Android || HostOS.current == HostOS.IOS,
                            beyondViewportPageCount = pagerState.pageCount,
                        ) {
                            pages[it].render()
                        }
                    }

                    TabView(
                        selectedPage = pagerState.currentPage,
                        onPageSelected = {
                            scope.launch {
                                pagerState.animateScrollToPage(it)
                            }
                        },
                    )
                }
            }
        }
    }
}
