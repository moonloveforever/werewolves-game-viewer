package com.zxl.soft.werewolves.prompt;

public class EnglishPrompts {
    
    public static final String TO_DEAD_PLAYER = 
        "{}, you're eliminated now. Now you can make a final statement to " +
        "all alive players before you leave the game.";

    public static final String TO_ALL_NEW_GAME = 
        "A new game is starting, the players are: {}. Now we randomly " +
        "reassign the roles to each player and inform them of their roles " +
        "privately.";

    public static final String TO_ALL_NIGHT = 
        "Night has fallen, everyone close your eyes. Werewolves open your " +
        "eyes and choose a player to eliminate tonight.";

    public static final String TO_WOLVES_DISCUSSION = 
        "[WEREWOLVES ONLY] {}, you should discuss and " +
        "decide on a player to eliminate tonight. Current alive players " +
        "are {}. Remember to set `reach_agreement` to True if you reach an " +
        "agreement during the discussion.";

    public static final String TO_WOLVES_VOTE = 
        "[WEREWOLVES ONLY] Which player do you vote to kill?";

    public static final String TO_WOLVES_RES = 
        "[WEREWOLVES ONLY] The voting result is {}. So you have chosen to " +
        "eliminate {}.";

    public static final String TO_ALL_WITCH_TURN = 
        "Witch's turn, witch open your eyes and decide your action tonight...";

    public static final String TO_WITCH_RESURRECT = 
        "[WITCH ONLY] {witch_name}, you're the witch, and tonight {dead_name} " +
        "is eliminated. You can resurrect him/her by using your healing " +
        "potion, and note you can only use it once in the whole game. Do you want to " +
        "resurrect {dead_name}? Give me your reason and decision.";

    public static final String TO_WITCH_RESURRECT_NO = 
        "[WITCH ONLY] The witch has chosen not to resurrect the player.";

    public static final String TO_WITCH_RESURRECT_YES = 
        "[WITCH ONLY] The witch has chosen to resurrect the player.";

    public static final String TO_WITCH_POISON = 
        "[WITCH ONLY] {witch_name}, as a witch, you have a one-time-use " +
        "poison potion, do you want to use it tonight? Give me your reason " +
        "and decision.";

    public static final String TO_ALL_SEER_TURN = 
        "Seer's turn, seer open your eyes and check one player's identity " +
        "tonight...";

    public static final String TO_SEER = 
        "[SEER ONLY] {}, as the seer you can check one player's identity " +
        "tonight. Who do you want to check? Give me your reason and decision.";

    public static final String TO_SEER_RESULT = 
        "[SEER ONLY] You've checked {agent_name}, and the result is: {role}.";

    public static final String TO_HUNTER = 
        "[HUNTER ONLY] {name}, as the hunter you're eliminated tonight. You " +
        "can choose one player to take down with you. Also, you can choose " +
        "not to use this ability. Give me your reason and decision.";

    public static final String TO_ALL_HUNTER_SHOOT = 
        "The hunter has chosen to shoot {} down with him/herself.";

    public static final String TO_ALL_DAY = 
        "The day is coming, all players open your eyes. Last night, " +
        "the following player(s) has been eliminated: {}.";

    public static final String TO_ALL_PEACE = 
        "The day is coming, all the players open your eyes. Last night is " +
        "peaceful, no player is eliminated.";

    public static final String TO_ALL_DISCUSS = 
        "Now the alive players are {names}. The game goes on, it's time to " +
        "discuss and vote a player to be eliminated. Now you each take turns " +
        "to speak once in the order of {names}.";

    public static final String TO_ALL_VOTE = 
        "Now the discussion is over. Everyone, please vote to eliminate one " +
        "player from the alive players: {}.";

    public static final String TO_ALL_RES = 
        "The voting result is {}. So {} has been voted out.";

    public static final String TO_ALL_WOLF_WIN = 
        "There are {n_alive} players alive, and {n_werewolves} of them are " +
        "werewolves. " +
        "The game is over and werewolves win🐺🎉!" +
        "In this game, the true roles of all players are: {true_roles}";

    public static final String TO_ALL_VILLAGE_WIN = 
        "All the werewolves have been eliminated." +
        "The game is over and villagers win🏘️🎉!" +
        "In this game, the true roles of all players are: {true_roles}";

    public static final String TO_ALL_CONTINUE = "The game goes on.";

    public static final String TO_ALL_REFLECT = 
        "The game is over. Now each player can reflect on their performance. " +
        "Note each player only has one chance to speak and the reflection is " +
        "only visible to themselves.";
}
