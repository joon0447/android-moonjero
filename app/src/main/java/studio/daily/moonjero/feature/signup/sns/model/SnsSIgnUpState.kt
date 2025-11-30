package studio.daily.moonjero.feature.signup.sns.model

data class SnsSIgnUpState(
    val allAgreed: Boolean = false,
    val termsAgreed: Boolean = false,
    val policyAgreed: Boolean = false
)