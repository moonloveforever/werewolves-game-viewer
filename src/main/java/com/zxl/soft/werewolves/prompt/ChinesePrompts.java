package com.zxl.soft.werewolves.prompt;


public class ChinesePrompts {
    
    public static final String TO_DEAD_PLAYER = 
        "{}，你已被淘汰。现在你可以向所有存活玩家发表最后的遗言。";

    public static final String TO_ALL_NEW_GAME = 
        "新的一局游戏开始，参与玩家包括：{}。现在为每位玩家重新随机分配身份，并私下告知各自身份。";

    public static final String TO_ALL_NIGHT = 
        "天黑了，请所有人闭眼。狼人请睁眼，选择今晚要淘汰的一名玩家...";

    public static final String TO_WOLVES_DISCUSSION = 
        "[仅狼人可见] {}，你们可以讨论并决定今晚要淘汰的玩家。当前存活玩家有：{}。" +
        "如果达成一致，请将 `reach_agreement` 设为 True。";

    public static final String TO_WOLVES_VOTE = 
        "[仅狼人可见] 你投票要杀死哪位玩家？";

    public static final String TO_WOLVES_RES = 
        "[仅狼人可见] 投票结果为 {}，你们选择淘汰 {}。";

    public static final String TO_ALL_WITCH_TURN = 
        "轮到女巫行动，女巫请睁眼并决定今晚的操作...";

    public static final String TO_WITCH_RESURRECT = 
        "[仅女巫可见] {witch_name}，你是女巫，今晚{dead_name}被淘汰。" +
        "你可以用解药救他/她，注意解药全局只能用一次。你要救{dead_name}吗？" +
        "请给出理由和决定。";

    public static final String TO_WITCH_RESURRECT_NO = 
        "[仅女巫可见] 女巫选择不救该玩家。";

    public static final String TO_WITCH_RESURRECT_YES = 
        "[仅女巫可见] 女巫选择救活该玩家。";

    public static final String TO_WITCH_POISON = 
        "[仅女巫可见] {witch_name}，你有一瓶一次性毒药，今晚要使用吗？请给出理由和决定。";

    public static final String TO_ALL_SEER_TURN = 
        "轮到预言家行动，预言家请睁眼并查验一名玩家身份...";

    public static final String TO_SEER = 
        "[仅预言家可见] {}，你是预言家，今晚可以查验一名玩家身份。你要查谁？请给出理由和决定。";

    public static final String TO_SEER_RESULT = 
        "[仅预言家可见] 你查验了{agent_name}，结果是：{role}。";

    public static final String TO_HUNTER = 
        "[仅猎人可见] {name}，你是猎人，今晚被淘汰。你可以选择带走一名玩家，也可以选择不带走。请给出理由和决定。";

    public static final String TO_ALL_HUNTER_SHOOT = 
        "猎人选择带走 {} 一起出局。";

    public static final String TO_ALL_DAY = 
        "天亮了，请所有玩家睁眼。昨晚被淘汰的玩家有：{}。";

    public static final String TO_ALL_PEACE = 
        "天亮了，请所有玩家睁眼。昨晚平安夜，无人被淘汰。";

    public static final String TO_ALL_DISCUSS = 
        "现在存活玩家有：{names}。游戏继续，大家开始讨论并投票淘汰一名玩家。请按顺序（{names}）依次发言。";

    public static final String TO_ALL_VOTE = 
        "讨论结束。请大家从存活玩家中投票淘汰一人：{}。";

    public static final String TO_ALL_RES = 
        "投票结果为 {}，{} 被淘汰。";

    public static final String TO_ALL_WOLF_WIN = 
        "当前存活玩家共{n_alive}人，其中{n_werewolves}人为狼人。" +
        "游戏结束，狼人获胜🐺🎉！" +
        "本局所有玩家真实身份为：{true_roles}";

    public static final String TO_ALL_VILLAGE_WIN = 
        "所有狼人已被淘汰。游戏结束，村民获胜🏘️🎉！本局所有玩家真实身份为：{true_roles}";

    public static final String TO_ALL_CONTINUE = "游戏继续。";

    public static final String TO_ALL_REFLECT = 
        "游戏结束。现在每位玩家可以对自己的表现进行反思。注意每位玩家只有一次发言机会，且反思内容仅自己可见。";
}
