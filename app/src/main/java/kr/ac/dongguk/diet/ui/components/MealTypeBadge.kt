package kr.ac.dongguk.diet.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kr.ac.dongguk.diet.domain.model.MealType

/**
 * 끼니 종류 배지. 끼니마다 다른 색을 쓰지 않는다: 같은 화면의 탄단지 그래프 색과 겹쳐
 * 같은 대상으로 오해할 수 있고, 글자만으로 구분된다(D15).
 */
@Composable
fun MealTypeBadge(type: MealType, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Text(
            type.label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}
