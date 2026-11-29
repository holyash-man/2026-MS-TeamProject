package kr.ac.dongguk.diet.ui.analysis

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kr.ac.dongguk.diet.domain.calc.DailySummary
import kr.ac.dongguk.diet.domain.model.macroRatio
import kr.ac.dongguk.diet.domain.model.rounded
import kr.ac.dongguk.diet.ui.components.formatGram
import kr.ac.dongguk.diet.ui.components.formatKcal
import kr.ac.dongguk.diet.ui.components.formatPercent
import kr.ac.dongguk.diet.ui.components.toDisplay
import java.time.LocalDate

const val DAILY_KCAL_CHART_TAG = "daily_kcal_chart"

/**
 * 기간 안 날짜별 열량 막대그래프 (docs/design.md: 추세는 맥락과 함께).
 *
 * - 기록이 없는 날도 0으로 자리를 둬 날짜 간격이 그대로 보이게 한다.
 * - 계열이 하나라 범례 상자 없이 제목이 이름 역할을 하고, 색은 앱 기본색 하나만 쓴다.
 * - 막대는 위쪽 끝만 4dp 둥글게, 막대 사이 2dp 틈, 평균선은 점선(D15, dataviz 표시 규칙).
 * - 막대를 누르면 그날 날짜·열량과 탄단지(하루 영양 균형)를 그래프 위에 보여준다(터치 화면의 툴팁). 다시 누르면 닫힌다.
 * - 날짜별 숫자 표는 목록 화면의 날짜 머리글(끼니 수·열량)이 대신한다.
 */
@Composable
fun DailyKcalChart(
    from: LocalDate,
    to: LocalDate,
    daily: List<DailySummary>,
    averageKcal: Double,
    modifier: Modifier = Modifier,
) {
    val days = remember(from, to) {
        generateSequence(from) { it.plusDays(1) }.takeWhile { !it.isAfter(to) }.toList()
    }
    val byDate = remember(daily) { daily.associateBy { it.date } }
    val values = remember(days, byDate) { days.map { byDate[it]?.kcal ?: 0.0 } }
    val max = values.maxOrNull()?.takeIf { it > 0 } ?: 1.0
    var selected by remember(days) { mutableStateOf<Int?>(null) }

    val barColor = MaterialTheme.colorScheme.primary
    val guideColor = MaterialTheme.colorScheme.onSurfaceVariant
    val baselineColor = MaterialTheme.colorScheme.outlineVariant
    val peakIndex = values.indices.maxByOrNull { values[it] }

    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("날짜별 열량", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            Text(
                "- - 평균 ${formatKcal(averageKcal)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            selected?.let { "${days[it].toDisplay()} · ${formatKcal(values[it])}" } ?: "막대를 누르면 그날 열량과 영양 균형이 보여요",
            style = MaterialTheme.typography.bodyMedium,
            color = if (selected == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
        )
        // 과제 설명의 "하루 영양 균형": 고른 날의 탄수화물·단백질·지방 열량 비율과 g
        selected?.let { byDate[days[it]] }?.let { day ->
            val n = day.nutrition.rounded()
            val r = day.nutrition.macroRatio()
            Text(
                "탄수화물 ${formatGram(n.carbs)} (${formatPercent(r.carbs)}) · " +
                    "단백질 ${formatGram(n.protein)} (${formatPercent(r.protein)}) · " +
                    "지방 ${formatGram(n.fat)} (${formatPercent(r.fat)})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(8.dp))
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(140.dp)
                .testTag(DAILY_KCAL_CHART_TAG)
                .semantics {
                    contentDescription = buildString {
                        append("날짜별 열량 막대그래프, ${days.first().toDisplay()}부터 ${days.last().toDisplay()}까지. ")
                        append("하루 평균 ${formatKcal(averageKcal)}")
                        if (peakIndex != null && values[peakIndex] > 0) {
                            append(", 가장 많은 날 ${days[peakIndex].toDisplay()} ${formatKcal(values[peakIndex])}")
                        }
                    }
                }
                .pointerInput(days) {
                    // 누른 위치가 속한 날짜 칸(막대 + 틈 전체)을 고른다: 막대보다 넓은 터치 영역.
                    detectTapGestures { offset ->
                        val index = (offset.x / (size.width.toFloat() / days.size)).toInt().coerceIn(0, days.lastIndex)
                        selected = if (selected == index) null else index
                    }
                },
        ) {
            val slot = size.width / days.size
            val gap = 2.dp.toPx()
            val radius = CornerRadius(4.dp.toPx())
            values.forEachIndexed { i, value ->
                if (value <= 0) return@forEachIndexed
                val barHeight = (value / max * size.height).toFloat()
                val left = i * slot + gap / 2
                val rect = Rect(left, size.height - barHeight, left + slot - gap, size.height)
                val path = Path().apply {
                    addRoundRect(RoundRect(rect, topLeft = radius, topRight = radius))
                }
                val dimmed = selected != null && selected != i
                drawPath(path, color = if (dimmed) barColor.copy(alpha = 0.35f) else barColor)
            }
            drawLine(baselineColor, Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = 1.dp.toPx())
            if (averageKcal > 0) {
                val y = (size.height - averageKcal / max * size.height).toFloat()
                drawLine(
                    guideColor,
                    Offset(0f, y),
                    Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(days.first().toDisplay(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(8.dp))
            Text(days.last().toDisplay(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
