package com.toecly.ui

private fun saved(data: String) = """{"version":1,"data":$data}"""

/** Data of someone who has practiced for three weeks. */
val someProgress: Map<String, String> = mapOf(
    "answer_stats" to saved(
        """{"part5":[180,148],"part5.grammar":[100,88],"part5.vocabulary":[80,60],
           "part6":[90,64],"part6.connector":[20,11],"part6.grammar":[40,32],"part6.vocabulary":[30,21],
           "part7":[140,90],"part7.detail":[60,45],"part7.inference":[50,24],"part7.main_idea":[30,21]}""",
    ),
    "daily_progress" to saved("""{"2026-12-26":6,"2026-12-25":12,"2026-12-24":10,"2026-12-23":14,"2026-12-22":10,"2026-12-21":20}"""),
    "daily_goal" to saved("10"),
    "last_practice" to saved("""{"parts":[5,7],"count":10}"""),
    "known_words" to saved((1..128).joinToString(",", "[", "]") { "\"w-${it.toString().padStart(3, '0')}\"" }),
    "achievements_seen" to saved("""["streak3","answered100","words25"]"""),
    "session_history" to saved(
        listOf(26 to 72, 24 to 70, 21 to 68, 19 to 66, 16 to 58, 13 to 62, 12 to 55, 9 to 48, 6 to 52, 4 to 45).joinToString(",", "[", "]") { (day, correct) ->
            """{"mode":"practice","finishedAt":"2026-12-${day.toString().padStart(2, '0')}T18:00:00.000","parts":[5],"totalQuestions":100,"correctAnswers":$correct,"durationSeconds":600}"""
        },
    ),
)
