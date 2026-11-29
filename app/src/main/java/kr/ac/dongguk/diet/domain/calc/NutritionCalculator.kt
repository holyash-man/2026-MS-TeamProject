package kr.ac.dongguk.diet.domain.calc

import kr.ac.dongguk.diet.domain.model.Food
import kr.ac.dongguk.diet.domain.model.Meal
import kr.ac.dongguk.diet.domain.model.MealItem
import kr.ac.dongguk.diet.domain.model.Nutrition

/**
 * 섭취량 → 영양성분 환산.
 *
 * 식약처 원본 값은 100g(음료는 100ml) 기준이므로 `값 × 섭취량 / 100` 으로 계산한다.
 * 계산 중에는 반올림하지 않고, 화면에 보여줄 때만 [Nutrition.rounded] 로 반올림한다.
 * (음식마다 먼저 반올림한 뒤 더하면 합계 오차가 쌓이기 때문)
 */
object NutritionCalculator {

    /** 100g(ml)당 영양성분 [per100] 을 [amount] 만큼 먹었을 때의 영양성분. */
    fun forAmount(per100: Nutrition, amount: Double): Nutrition {
        require(amount.isFinite() && amount > 0) { "섭취량은 0보다 커야 함: $amount" }
        val ratio = amount / 100.0
        return Nutrition(
            kcal = per100.kcal * ratio,
            carbs = per100.carbs * ratio,
            protein = per100.protein * ratio,
            fat = per100.fat * ratio,
        )
    }

    fun forFood(food: Food, amount: Double): Nutrition = forAmount(food.per100, amount)

    fun forItem(item: MealItem): Nutrition = forFood(item.food, item.amount)

    /** 입력 화면 미리보기용: 아직 저장하지 않은 음식 목록의 합계. */
    fun forItems(items: List<MealItem>): Nutrition =
        items.fold(Nutrition.ZERO) { sum, item -> sum + forItem(item) }

    fun forMeal(meal: Meal): Nutrition = forItems(meal.items)

    /**
     * 섭취량을 입력하지 않았을 때 쓸 기본값: 1인분 참고량 → 없으면 [SERVING_FALLBACKS] → 그래도 없으면 100.
     * 입력 화면 기본값과 샘플 데이터가 같은 규칙을 쓴다.
     */
    fun defaultAmount(food: Food): Double = food.servingSize ?: SERVING_FALLBACKS[food.name] ?: 100.0

    /**
     * 식약처 원본에 1인분 참고량이 없는 음식의 보통 1인분 양(단위는 음식의 g/ml).
     * 예: 쌀밥은 원본에 1인분 값이 없어 100g 이 들어가던 것을 공깃밥 한 그릇(210g)으로 쓴다.
     */
    val SERVING_FALLBACKS: Map<String, Double> = mapOf(
        "쌀밥" to 210.0, "비빔국수" to 400.0, "소고기장조림" to 50.0, "고등어조림" to 120.0,
        "배추김치" to 40.0, "총각김치" to 40.0, "열무김치" to 40.0,
        "햄치즈샌드위치" to 150.0, "인절미" to 100.0, "삶은달걀" to 50.0,
        "아메리카노" to 355.0, "카페라떼" to 355.0, "과일주스" to 250.0,
    )
}
