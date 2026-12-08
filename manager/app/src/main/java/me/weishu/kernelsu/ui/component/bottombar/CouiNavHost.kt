package me.weishu.kernelsu.ui.component.bottombar

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.layout.Scaffold as CouiScaffold
import com.itos.coui.navigation.CouiNavigationItem
import com.itos.coui.navigation.NavigationBar as CouiNavigationBar
import com.itos.coui.theme.CouiTheme

/**
 * The COUI navigation shell.
 *
 * Portrait and compact windows get the COUI floating capsule docked at the bottom. Wide landscape
 * windows move the capsule to the left edge as a vertical rail, which mirrors the Material 3 rail
 * rule the rest of the app already follows.
 *
 * Both forms read their palette from [CouiTheme], so the Monet scheme and the dark/light polarity
 * stay whatever the manager resolved — the shell never introduces a second palette.
 */
@Composable
fun CouiMainNavHost(
    mainPagerState: MainPagerState,
    navigationBadge: NavigationBadgeState,
    sideRail: Boolean,
    pagerContent: @Composable (Dp) -> Unit,
) {
    val destinations = mainPagerState.destinations
    val items = destinations.map { destination ->
        CouiNavigationItem(
            title = stringResource(destination.label),
            icon = destination.iconNotSelected,
            selectedIcon = destination.iconSelected,
        )
    }
    val selectedIndex = destinations.indexOf(mainPagerState.selectedDestination).coerceAtLeast(0)
    val onSelect: (Int) -> Unit = { index ->
        destinations.getOrNull(index)?.let { destination ->
            if (destination != mainPagerState.selectedDestination) {
                mainPagerState.animateToDestination(destination)
                me.weishu.kernelsu.media.MediaFeedback.navigation()
            }
        }
    }

    if (sideRail) {
        Row(modifier = Modifier.fillMaxSize()) {
            CouiSideRail(items = items, selectedIndex = selectedIndex, onSelect = onSelect)
            Box(modifier = Modifier.weight(1f)) {
                pagerContent(0.dp)
            }
        }
    } else {
        CouiScaffold(
            bottomBar = {
                if (Build.VERSION.SDK_INT >= 34) {
                    CouiBottomBar(items = items, selectedIndex = selectedIndex, onSelect = onSelect)
                }
            },
        ) { padding ->
            pagerContent(padding.calculateBottomPadding())
        }
    }
}

@RequiresApi(34)
@Composable
private fun CouiBottomBar(
    items: List<CouiNavigationItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    CouiNavigationBar(
        modifier = Modifier.fillMaxWidth(),
        items = items,
        selectedIndex = selectedIndex,
        onSelection = onSelect,
    )
}

/**
 * The landscape form of the capsule: an icon rail with a label under each icon, pinned to the
 * start edge. It borrows the COUI container colour so it reads as the same material as the docked
 * capsule rather than a second, unrelated surface.
 */
@Composable
private fun CouiSideRail(
    items: List<CouiNavigationItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val colors = CouiTheme.colorScheme
    val capsule = RoundedCornerShape(32.dp)
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(vertical = 24.dp, horizontal = 12.dp)
            .width(76.dp)
            .clip(capsule)
            .background(colors.container)
            .padding(vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items.forEachIndexed { index, item ->
            val selected = index == selectedIndex
            val tint = if (selected) colors.accent else colors.onSurfaceVariant
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onSelect(index) }
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = if (selected) item.selectedIcon else item.icon,
                    contentDescription = item.title,
                    tint = tint,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = tint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
