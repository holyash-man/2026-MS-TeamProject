package kr.ac.dongguk.diet.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

/** 현재 테마의 그래프 색. [DietAppTheme] 안에서 [chartColors] 로 읽는다. */
val LocalChartColors = staticCompositionLocalOf { LightChartColors }

/** 그래프 색 (탄수화물·단백질·지방). */
val chartColors: ChartColors
    @Composable get() = LocalChartColors.current

/** 앱 테마. 화면은 색·글꼴을 직접 쓰지 않고 MaterialTheme 값을 참조한다. 다크 모드는 시스템 설정을 따른다. */
@Composable
fun DietAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalChartColors provides if (darkTheme) DarkChartColors else LightChartColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = DietTypography,
            shapes = DietShapes,
            content = content,
        )
    }
}
