package com.toecly.core.progress

/** Milestones worked out from data already saved, so there is no extra counter to keep in sync. */
enum class Achievement(val storedName: String) {
    Streak3("streak3"),
    Streak7("streak7"),
    Streak30("streak30"),
    Answered100("answered100"),
    Answered500("answered500"),
    Answered1000("answered1000"),
    FirstExam("firstExam"),
    Words25("words25"),
}

internal fun unlockedAchievements(bestStreak: Int, answered: Int, exams: Int, knownWords: Int): Set<Achievement> =
    Achievement.entries.filterTo(mutableSetOf()) { achievement ->
        when (achievement) {
            Achievement.Streak3 -> bestStreak >= 3
            Achievement.Streak7 -> bestStreak >= 7
            Achievement.Streak30 -> bestStreak >= 30
            Achievement.Answered100 -> answered >= 100
            Achievement.Answered500 -> answered >= 500
            Achievement.Answered1000 -> answered >= 1000
            Achievement.FirstExam -> exams >= 1
            Achievement.Words25 -> knownWords >= 25
        }
    }
