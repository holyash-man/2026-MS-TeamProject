package kr.ac.dongguk.diet.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasTestTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import kr.ac.dongguk.diet.domain.calc.DailySummary
import kr.ac.dongguk.diet.domain.calc.PeriodAnalysis
import kr.ac.dongguk.diet.domain.model.DataSourceInfo
import kr.ac.dongguk.diet.domain.model.Nutrition
import kr.ac.dongguk.diet.ui.analysis.ANALYSIS_LIST_TAG
import kr.ac.dongguk.diet.ui.analysis.DAILY_KCAL_CHART_TAG
import kr.ac.dongguk.diet.ui.analysis.AnalysisContent
import kr.ac.dongguk.diet.ui.analysis.AnalysisPeriod
import kr.ac.dongguk.diet.ui.analysis.AnalysisUiState
import kr.ac.dongguk.diet.ui.theme.DietAppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class AnalysisScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val source = DataSourceInfo(
        provider = "식품의약품안전처",
        dataset = "전국통합식품영양성분정보(음식)표준데이터",
        url = "https://www.data.go.kr",
        referenceDate = "2026-01-01",
        note = "",
    )

    /** 과제 요구사항: 영양 데이터 출처가 앱 화면에 보여야 한다. */
    @Test
    fun showsDataSource() {
        composeRule.setContent {
            DietAppTheme { AnalysisContent(state = AnalysisUiState(isLoading = false, source = source), onPeriodChange = {}) }
        }

        composeRule.onNodeWithTag(ANALYSIS_LIST_TAG).performScrollToNode(hasText("영양 데이터 출처"))
        composeRule.onNodeWithText("식품의약품안전처", substring = true).assertIsDisplayed()
    }

    /** 기간 버튼을 누르면 그 기간으로 바꾸도록 요청한다. */
    @Test
    fun periodSelector_changesPeriod() {
        var selected: AnalysisPeriod? = null
        composeRule.setContent {
            DietAppTheme {
                AnalysisContent(state = AnalysisUiState(isLoading = false), onPeriodChange = { selected = it })
            }
        }

        composeRule.onNodeWithText(AnalysisPeriod.WEEK.label).performClick()
        assertEquals(AnalysisPeriod.WEEK, selected)
    }

    /**
     * 기간 요약과 날짜별 그래프. 11/14~11/16(3일) 중 11/15 하루에만 465kcal를 먹었다면
     * 총량 465kcal, 하루 평균은 기록 없는 날 포함 3일로 나눈 155kcal. 가운데 막대를 누르면 그날 열량과 탄단지가 보인다.
     */
    @Test
    fun overviewAndDailyChart_showTotals_andTapShowsDay() {
        val day = DailySummary(LocalDate.of(2026, 11, 15), 1, Nutrition(465.0, 85.0, 14.0, 6.0))
        val analysis = PeriodAnalysis(
            from = LocalDate.of(2026, 11, 14),
            to = LocalDate.of(2026, 11, 16),
            mealCount = 1,
            total = day.nutrition,
            byType = emptyList(),
            daily = listOf(day),
        )
        composeRule.setContent {
            DietAppTheme { AnalysisContent(state = AnalysisUiState(isLoading = false, analysis = analysis), onPeriodChange = {}) }
        }

        composeRule.onNodeWithText("465 kcal").assertIsDisplayed()
        composeRule.onNodeWithText("하루 평균 155 kcal · 총 1끼").assertIsDisplayed()

        composeRule.onNodeWithTag(ANALYSIS_LIST_TAG).performScrollToNode(hasTestTag(DAILY_KCAL_CHART_TAG))
        composeRule.onNodeWithTag(DAILY_KCAL_CHART_TAG).performTouchInput {
            click(Offset(width * 1.5f / 3, height - 1f)) // 3칸 중 가운데 칸의 바닥 쪽
        }
        composeRule.onNodeWithText("11월 15일 (일) · 465 kcal").assertIsDisplayed()
        // 그날 영양 균형: 탄 85g×4=340, 단 14g×4=56, 지 6g×9=54 → 합 450kcal 중 76% · 12% · 12%
        composeRule.onNodeWithText("탄수화물 85.0 g (76%) · 단백질 14.0 g (12%) · 지방 6.0 g (12%)").assertIsDisplayed()
    }
}
