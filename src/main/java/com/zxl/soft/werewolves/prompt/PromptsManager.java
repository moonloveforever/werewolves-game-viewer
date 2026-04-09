package com.zxl.soft.werewolves.prompt;

import com.zxl.soft.werewolves.config.LanguageConfig;

public class PromptsManager {
    
    public static String TO_DEAD_PLAYER() {
        return LanguageConfig.get(
            EnglishPrompts.TO_DEAD_PLAYER,
            ChinesePrompts.TO_DEAD_PLAYER
        );
    }

    public static String TO_ALL_NEW_GAME() {
        return LanguageConfig.get(
            EnglishPrompts.TO_ALL_NEW_GAME,
            ChinesePrompts.TO_ALL_NEW_GAME
        );
    }

    public static String TO_ALL_NIGHT() {
        return LanguageConfig.get(
            EnglishPrompts.TO_ALL_NIGHT,
            ChinesePrompts.TO_ALL_NIGHT
        );
    }

    public static String TO_WOLVES_DISCUSSION() {
        return LanguageConfig.get(
            EnglishPrompts.TO_WOLVES_DISCUSSION,
            ChinesePrompts.TO_WOLVES_DISCUSSION
        );
    }

    public static String TO_WOLVES_VOTE() {
        return LanguageConfig.get(
            EnglishPrompts.TO_WOLVES_VOTE,
            ChinesePrompts.TO_WOLVES_VOTE
        );
    }

    public static String TO_WOLVES_RES() {
        return LanguageConfig.get(
            EnglishPrompts.TO_WOLVES_RES,
            ChinesePrompts.TO_WOLVES_RES
        );
    }

    public static String TO_ALL_WITCH_TURN() {
        return LanguageConfig.get(
            EnglishPrompts.TO_ALL_WITCH_TURN,
            ChinesePrompts.TO_ALL_WITCH_TURN
        );
    }

    public static String TO_WITCH_RESURRECT() {
        return LanguageConfig.get(
            EnglishPrompts.TO_WITCH_RESURRECT,
            ChinesePrompts.TO_WITCH_RESURRECT
        );
    }

    public static String TO_WITCH_RESURRECT_NO() {
        return LanguageConfig.get(
            EnglishPrompts.TO_WITCH_RESURRECT_NO,
            ChinesePrompts.TO_WITCH_RESURRECT_NO
        );
    }

    public static String TO_WITCH_RESURRECT_YES() {
        return LanguageConfig.get(
            EnglishPrompts.TO_WITCH_RESURRECT_YES,
            ChinesePrompts.TO_WITCH_RESURRECT_YES
        );
    }

    public static String TO_WITCH_POISON() {
        return LanguageConfig.get(
            EnglishPrompts.TO_WITCH_POISON,
            ChinesePrompts.TO_WITCH_POISON
        );
    }

    public static String TO_ALL_SEER_TURN() {
        return LanguageConfig.get(
            EnglishPrompts.TO_ALL_SEER_TURN,
            ChinesePrompts.TO_ALL_SEER_TURN
        );
    }

    public static String TO_SEER() {
        return LanguageConfig.get(
            EnglishPrompts.TO_SEER,
            ChinesePrompts.TO_SEER
        );
    }

    public static String TO_SEER_RESULT() {
        return LanguageConfig.get(
            EnglishPrompts.TO_SEER_RESULT,
            ChinesePrompts.TO_SEER_RESULT
        );
    }

    public static String TO_HUNTER() {
        return LanguageConfig.get(
            EnglishPrompts.TO_HUNTER,
            ChinesePrompts.TO_HUNTER
        );
    }

    public static String TO_ALL_HUNTER_SHOOT() {
        return LanguageConfig.get(
            EnglishPrompts.TO_ALL_HUNTER_SHOOT,
            ChinesePrompts.TO_ALL_HUNTER_SHOOT
        );
    }

    public static String TO_ALL_DAY() {
        return LanguageConfig.get(
            EnglishPrompts.TO_ALL_DAY,
            ChinesePrompts.TO_ALL_DAY
        );
    }

    public static String TO_ALL_PEACE() {
        return LanguageConfig.get(
            EnglishPrompts.TO_ALL_PEACE,
            ChinesePrompts.TO_ALL_PEACE
        );
    }

    public static String TO_ALL_DISCUSS() {
        return LanguageConfig.get(
            EnglishPrompts.TO_ALL_DISCUSS,
            ChinesePrompts.TO_ALL_DISCUSS
        );
    }

    public static String TO_ALL_VOTE() {
        return LanguageConfig.get(
            EnglishPrompts.TO_ALL_VOTE,
            ChinesePrompts.TO_ALL_VOTE
        );
    }

    public static String TO_ALL_RES() {
        return LanguageConfig.get(
            EnglishPrompts.TO_ALL_RES,
            ChinesePrompts.TO_ALL_RES
        );
    }

    public static String TO_ALL_WOLF_WIN() {
        return LanguageConfig.get(
            EnglishPrompts.TO_ALL_WOLF_WIN,
            ChinesePrompts.TO_ALL_WOLF_WIN
        );
    }

    public static String TO_ALL_VILLAGE_WIN() {
        return LanguageConfig.get(
            EnglishPrompts.TO_ALL_VILLAGE_WIN,
            ChinesePrompts.TO_ALL_VILLAGE_WIN
        );
    }

    public static String TO_ALL_CONTINUE() {
        return LanguageConfig.get(
            EnglishPrompts.TO_ALL_CONTINUE,
            ChinesePrompts.TO_ALL_CONTINUE
        );
    }

    public static String TO_ALL_REFLECT() {
        return LanguageConfig.get(
            EnglishPrompts.TO_ALL_REFLECT,
            ChinesePrompts.TO_ALL_REFLECT
        );
    }
}
