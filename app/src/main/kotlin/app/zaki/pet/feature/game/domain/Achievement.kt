package app.zaki.pet.feature.game.domain

enum class Achievement(val id: String) {
    FIRST_FEAST("first_feast"),
    DRESS_UP("dress_up"),
    ROOM_DESIGNER("room_designer"),
    TREAT_DASHER("treat_dasher"),
    RIDDLE_SOLVER("riddle_solver"),
    TRIVIA_MASTER("trivia_master"),
    SPIN_WINNER("spin_winner"),
    WEEK_STREAK("week_streak"),
    PHOTO_STAR("photo_star"),
    HOOP_SHOOTER("hoop_shooter"),
    DRUM_PLAYER("drum_player"),
    GROWN_UP("grown_up");

    companion object {
        fun fromId(id: String): Achievement? = entries.firstOrNull { achievement -> achievement.id == id }
    }
}
