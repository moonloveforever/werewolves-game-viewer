package com.zxl.soft.werewolves.config;

import com.zxl.soft.werewolves.prompt.ChinesePrompts;
import com.zxl.soft.werewolves.prompt.EnglishPrompts;

public class LanguageConfig {
    
    private static GameLanguage currentLanguage = GameLanguage.ENGLISH;
    
    public static void setLanguage(GameLanguage language) {
        currentLanguage = language;
    }
    
    public static GameLanguage getCurrentLanguage() {
        return currentLanguage;
    }
    
    public static boolean isChinese() {
        return currentLanguage == GameLanguage.CHINESE;
    }
    
    public static boolean isEnglish() {
        return currentLanguage == GameLanguage.ENGLISH;
    }
    
    public static String get(String englishText, String chineseText) {
        return isChinese() ? chineseText : englishText;
    }
}
