package com.focusdetox.app

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

/**
 * Rueda de numeros que gira en bucle, como el temporizador del reloj de Samsung.
 * Muestra tres numeros; el del centro es el elegido.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WheelPicker(
    range: IntRange,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    itemHeight: Dp = 88.dp,
) {
    val size = range.last - range.first + 1
    val count = size * 1000
    val middle = (count / 2) - (count / 2) % size
    fun indexFor(v: Int) = middle + (v - range.first) - 1
    val state = rememberLazyListState(initialFirstVisibleItemIndex = indexFor(value))
    val fling = rememberSnapFlingBehavior(lazyListState = state)
    val itemPx = with(LocalDensity.current) { itemHeight.toPx() }
    val onChange by rememberUpdatedState(onValueChange)

    val centerIndex by remember {
        derivedStateOf {
            state.firstVisibleItemIndex + 1 + if (state.firstVisibleItemScrollOffset > itemPx / 2) 1 else 0
        }
    }

    // Avisar el valor elegido cuando la rueda se detiene
    LaunchedEffect(state) {
        snapshotFlow { state.isScrollInProgress to centerIndex }
            .filter { !it.first }
            .distinctUntilChanged()
            .collect { (_, idx) -> onChange(range.first + idx % size) }
    }

    // Si el valor cambia desde afuera (por ejemplo, el limite de 90 minutos), mover la rueda
    LaunchedEffect(value) {
        val current = range.first + centerIndex % size
        if (!state.isScrollInProgress && current != value) {
            val delta = value - current
            state.animateScrollToItem(state.firstVisibleItemIndex + delta)
        }
    }

    LazyColumn(
        state = state,
        flingBehavior = fling,
        modifier = modifier.height(itemHeight * 3).width(120.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items(count) { i ->
            val selected = i == centerIndex
            Box(Modifier.height(itemHeight).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    "%02d".format(range.first + i % size),
                    fontSize = if (selected) 64.sp else 56.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (selected) Color.White else Color(0xFF3A3A3A),
                )
            }
        }
    }
}
