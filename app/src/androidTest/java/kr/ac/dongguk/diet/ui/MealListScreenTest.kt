package kr.ac.dongguk.diet.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import kr.ac.dongguk.diet.ui.list.MEAL_LIST_TAG
import kr.ac.dongguk.diet.ui.list.MealListContent
import kr.ac.dongguk.diet.ui.list.MealListUiState
import kr.ac.dongguk.diet.ui.list.MealListViewModel
import kr.ac.dongguk.diet.ui.theme.DietAppTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MealListScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    /** 기록이 없으면 '샘플 데이터 불러오기' 버튼이 보이고, 누르면 불러오기가 호출된다. */
    @Test
    fun emptyList_showsSampleButton_andLoadsSample() {
        var loadCalled = false
        composeRule.setContent {
            DietAppTheme {
                MealListContent(
                    state = MealListUiState(isLoading = false),
                    onMealClick = {},
                    onLoadSample = { loadCalled = true },
                )
            }
        }

        composeRule.onNodeWithText("샘플 데이터 불러오기").assertIsDisplayed().performClick()
        assertTrue(loadCalled)
    }

    /** 날짜 머리글에 끼니 수·열량이, 줄에 끼니 배지·음식 이름·시각이 보이고, 누르면 그 끼니 id 로 이동한다. */
    @Test
    fun daySection_showsSummary_andOpensDetail() {
        var clickedId: Long? = null
        composeRule.setContent {
            DietAppTheme {
                MealListContent(
                    state = MealListUiState(
                        isLoading = false,
                        days = MealListViewModel.toSections(listOf(TestFoods.lunch)),
                    ),
                    onMealClick = { clickedId = it },
                    onLoadSample = {},
                )
            }
        }

        composeRule.onNodeWithText("11월 16일 (월)").assertIsDisplayed()
        composeRule.onNodeWithText("1끼 · 465 kcal").assertIsDisplayed()
        composeRule.onNodeWithText("중식").assertIsDisplayed()
        composeRule.onNodeWithText("쌀밥, 된장국").assertIsDisplayed()
        composeRule.onNodeWithText("12:30").assertIsDisplayed().performClick()
        assertTrue(clickedId == TestFoods.lunch.id)
    }

    /**
     * 샘플 불러오기가 끝나면 목록이 맨 위(가장 최근 날짜)로 올라간다.
     * 한 끼씩 저장되는 동안 목록이 가장 오래된 날에 머물러 있던 문제(시연 흐름)를 막는다.
     */
    @Test
    fun sampleLoadFinished_scrollsToTop() {
        val meals = (0 until 20).map { day ->
            TestFoods.lunch.copy(id = day + 1L, dateTime = TestFoods.lunch.dateTime.minusDays(day.toLong()))
        }
        var state by mutableStateOf(
            MealListUiState(isLoading = false, days = MealListViewModel.toSections(meals), isLoadingSample = true),
        )
        composeRule.setContent {
            DietAppTheme { MealListContent(state = state, onMealClick = {}, onLoadSample = {}) }
        }

        // 날짜 20개 × (머리글 + 끼니 한 줄) = 40칸, 맨 아래로 내린다(불러오는 동안 생기던 상태)
        composeRule.onNodeWithTag(MEAL_LIST_TAG).performScrollToIndex(39)
        composeRule.onNodeWithText("11월 16일 (월)").assertDoesNotExist()

        state = state.copy(isLoadingSample = false)
        composeRule.onNodeWithText("11월 16일 (월)").assertIsDisplayed()
    }
}
