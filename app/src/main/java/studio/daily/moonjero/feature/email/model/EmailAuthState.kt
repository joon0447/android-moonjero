package studio.daily.moonjero.feature.email.model

object EmailAuthState {
    private var pendingEmail: String? = null
    private var pendingIsNewUser: Boolean = false

    fun setPendingAuth(email: String, isNewUser: Boolean) {
        pendingEmail = email
        pendingIsNewUser = isNewUser
    }

    fun getPendingAuth(): Pair<String, Boolean>? {
        return pendingEmail?.let { it to pendingIsNewUser }
    }

    fun clear() {
        pendingEmail = null
        pendingIsNewUser = false
    }
}