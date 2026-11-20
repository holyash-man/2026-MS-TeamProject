package kr.ac.dongguk.diet.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kr.ac.dongguk.diet.domain.model.MacroRatio
import kr.ac.dongguk.diet.domain.model.Nutrition
import kr.ac.dongguk.diet.domain.model.macroRatio
import kr.ac.dongguk.diet.domain.model.rounded
import kr.ac.dongguk.diet.ui.theme.chartColors

/** 탄수화물·단백질·지방 표시 색. 차트·범례가 같은 색을 쓰도록 테마의 그래프 색을 한 곳에서 읽는다. */
object MacroColors {
    val carbs: Color @Composable get() = chartColors.carbs
    val protein: Color @Composable get() = chartColors.protein
    val fat: Color @Composable get() = chartColors.fat
}

/** 계산값이 추정치임을 알리는 안내(docs/design.md: 계산값은 추정치로 보이게). */
const val ESTIMATE_NOTE = "식약처 영양성분 DB의 100g(ml) 기준값을 섭취량으로 환산한 값이에요."

/**
 * 열량 + 탄단지 요약 카드. 입력 화면 미리보기, 상세 화면 합계에서 같이 쓴다.
 * 값은 [Nutrition.rounded] 를 거쳐 표시한다.
 * @param showEstimateNote 계산 근거 안내를 카드 아래에 붙일지
 */
@Composable
fun NutritionSummaryCard(
    title: String,
    nutrition: Nutrition,
    modifier: Modifier = Modifier,
    ratio: MacroRatio = nutrition.macroRatio(),
    showEstimateNote: Boolean = false,
) {
    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(formatKcal(nutrition.rounded().kcal), style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(12.dp))
            MacroBreakdown(nutrition, ratio)
            if (showEstimateNote) {
                Spacer(Modifier.height(12.dp))
                EstimateNote()
            }
        }
    }
}

/** 탄단지 열량 비율 막대 + 탄수화물·단백질·지방 g. 요약 카드와 분석 화면이 같이 쓴다. */
@Composable
fun MacroBreakdown(nutrition: Nutrition, ratio: MacroRatio, modifier: Modifier = Modifier) {
    val shown = nutrition.rounded()
    Column(modifier) {
        MacroRatioBar(ratio)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            MacroValue("탄수화물", shown.carbs, ratio.carbs, MacroColors.carbs)
            MacroValue("단백질", shown.protein, ratio.protein, MacroColors.protein)
            MacroValue("지방", shown.fat, ratio.fat, MacroColors.fat)
        }
    }
}

@Composable
fun EstimateNote(modifier: Modifier = Modifier) {
    Text(
        ESTIMATE_NOTE,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

/** 이름 앞의 점만 그래프 색을 쓰고, 글자(이름·g·%)는 글자 색을 쓴다(색만으로 구분하지 않기). */
@Composable
private fun MacroValue(label: String, gram: Double, percent: Double, color: Color) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(color))
            Spacer(Modifier.size(4.dp))
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
        Text(formatGram(gram), style = MaterialTheme.typography.bodyLarge)
        Text(
            formatPercent(percent),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * 탄단지 열량 비율 가로 막대. 조각 사이에 2dp 틈을 둬 색이 맞닿아 섞여 보이지 않게 한다.
 * 셋 다 0이면 빈 트랙만 보인다.
 */
@Composable
fun MacroRatioBar(ratio: MacroRatio, modifier: Modifier = Modifier) {
    val parts = listOf(
        ratio.carbs to MacroColors.carbs,
        ratio.protein to MacroColors.protein,
        ratio.fat to MacroColors.fat,
    ).filter { it.first > 0 }
    Row(
        modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(CircleShape)
            .background(if (parts.isEmpty()) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        parts.forEach { (percent, color) ->
            Box(Modifier.weight(percent.toFloat()).height(10.dp).background(color))
        }
    }
}
