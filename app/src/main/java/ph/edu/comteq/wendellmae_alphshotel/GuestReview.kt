package ph.edu.comteq.wendellmae_alphshotel

data class GuestReview(
    val ratings_categories: List<Map<String, Double>>,
    val reviews_objects: List<ReviewObject>
)