package com.ultima.matchcardultima.model

data class AchievementDef(
    val id: String,
    val emoji: String,
    val name: String,
    val desc: String,
    val coins: Int
)

object Achievements {
    val ALL: List<AchievementDef> = listOf(
        AchievementDef("first_match", "\uD83C\uDCCF", "First Match", "Complete your first level", 20),
        AchievementDef("warming_up", "\uD83D\uDD25", "Warming Up", "Complete 5 levels", 30),
        AchievementDef("level_explorer", "\uD83D\uDDFA\uFE0F", "Level Explorer", "Complete 10 levels", 50),
        AchievementDef("half_way", "\uD83C\uDFAF", "Half Way There", "Complete 50 levels", 100),
        AchievementDef("ultima_master", "\uD83D\uDC51", "Ultima Master", "Complete all 100 levels", 500),
        AchievementDef("star_collector", "\u2B50", "Star Collector", "Earn 30 stars in total", 80),
        AchievementDef("star_master", "\uD83C\uDF1F", "Star Master", "Earn 90 stars in total", 150),
        AchievementDef("coin_collector", "\uD83E\uDE99", "Coin Collector", "Earn 1000 coins in total", 60),
        AchievementDef("on_fire", "\uD83D\uDD25", "On Fire", "Reach a 5 level win streak", 40),
        AchievementDef("unstoppable", "\u26A1", "Unstoppable", "Reach a 10 level win streak", 100),
        AchievementDef("sharp_shooter", "\uD83C\uDFB2", "Sharp Shooter", "Get 3 stars on 10 levels", 70),
        AchievementDef("duelist", "\u2694\uFE0F", "Duelist", "Win 5 two player matches", 80)
    )
}
