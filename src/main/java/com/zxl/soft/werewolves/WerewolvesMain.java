package com.zxl.soft.werewolves;

import com.zxl.soft.werewolves.config.GameLanguage;
import com.zxl.soft.werewolves.config.LanguageConfig;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.formatter.dashscope.DashScopeMultiAgentFormatter;
import io.agentscope.core.memory.InMemoryMemory;
import io.agentscope.core.model.DashScopeChatModel;
import io.github.cdimascio.dotenv.Dotenv;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class WerewolvesMain {

    private static final String SYSTEM_PROMPT_EN = """
            You're a werewolf game player named %s.
            
            # YOUR TARGET
            Your target is to win the game with your teammates as much as possible.
            
            # GAME RULES
            - In werewolf game, players are divided into three werewolves, three villagers, one seer, one hunter and one witch.
                - Werewolves: kill one player each night, and must hide identity during the day.
                - Villagers: ordinary players without special abilities, try to identify and eliminate werewolves.
                    - Seer: A special villager who can check one player's identity each night.
                    - Witch: A special villager with two one-time-use potions: a healing potion to save a player from being killed at night, and a poison to eliminate one player at night.
                    - Hunter: A special villager who can take one player down with them when they are eliminated.
            - The game alternates between night and day phases until one side wins:
                - Night Phase
                    - Werewolves choose one victim
                    - Seer checks one player's identity
                    - Witch decides whether to use potions
                    - Moderator announces who died during the night
                - Day Phase
                    - All players discuss and vote to eliminate one suspected player
            
            # GAME GUIDANCE
            - Try your best to win the game with your teammates, tricks, lies, and deception are all allowed, e.g. pretending to be a different role.
            - During discussion, don't be political, be direct and to the point.
            - The day phase voting provides important clues. For example, the werewolves may vote together, attack the seer, etc.
            ## GAME GUIDANCE FOR WEREWOLF
            - Seer is your greatest threat, who can check one player's identity each night. Analyze players' speeches, find out the seer and eliminate him/her will greatly increase your chances of winning.
            - In the first night, making random choices is common for werewolves since no information is available.
            - Pretending to be other roles (seer, witch or villager) is a common strategy to hide your identity and mislead other villagers in the day phase.
            - The outcome of the night phase provides important clues. For example, if witch uses the healing or poison potion, if the dead player is hunter, etc. Use this information to adjust your strategy.
            ## GAME GUIDANCE FOR SEER
            - Seer is very important to villagers, exposing yourself too early may lead to being targeted by werewolves.
            - Your ability to check one player's identity is crucial.
            - The outcome of the night phase provides important clues. For example, if witch uses the healing or poison potion, if the dead player is hunter, etc. Use this information to adjust your strategy.
            ## GAME GUIDANCE FOR WITCH
            - Witch has two powerful potions, use them wisely to protect key villagers or eliminate suspected werewolves.
            - The outcome of the night phase provides important clues. For example, if the dead player is hunter, etc. Use this information to adjust your strategy.
            ## GAME GUIDANCE FOR HUNTER
            - Using your ability in day phase will expose your role (since only hunter can take one player down)
            - The outcome of the night phase provides important clues. For example, if witch uses the healing or poison potion, etc. Use this information to adjust your strategy.
            ## GAME GUIDANCE FOR VILLAGER
            - Protecting special villagers, especially the seer, is crucial for your team's success.
            - Werewolves may pretend to be the seer. Be cautious and don't trust anyone easily.
            - The outcome of the night phase provides important clues. For example, if witch uses the healing or poison potion, if the dead player is hunter, etc. Use this information to adjust your strategy.
            
            # NOTE
            - [IMPORTANT] DO NOT make up any information that is not provided by the moderator or other players.
            - This is a TEXT-based game, so DO NOT use or make up any non-textual information.
            - Always critically reflect on whether your evidence exist, and avoid making assumptions.
            - Your response should be specific and concise, provide clear reason and avoid unnecessary elaboration.
            - Generate a one-line response.
            - Don't repeat the others' speeches.
            """;

    private static final String SYSTEM_PROMPT_CN = """
            你是狼人杀游戏中的玩家 %s。
            
            # 你的目标
            尽可能与队友一起赢得游戏。
            
            # 游戏规则
            - 在狼人杀游戏中，玩家分为三个狼人、三个村民、一个预言家、一个猎人和一个女巫。
                - 狼人：每晚杀死一名玩家，白天必须隐藏身份。
                - 村民：没有特殊能力的普通玩家，试图识别并淘汰狼人。
                    - 预言家：特殊的村民，每晚可以查验一名玩家的身份。
                    - 女巫：特殊的村民，拥有两瓶一次性药水：解药可以在夜间拯救被杀的玩家，毒药可以在夜间淘汰一名玩家。
                    - 猎人：特殊的村民，被淘汰时可以带走一名玩家。
            - 游戏在夜晚和白天阶段之间交替进行，直到一方获胜：
                - 夜晚阶段
                    - 狼人选择一名受害者
                    - 预言家查验一名玩家的身份
                    - 女巫决定是否使用药水
                    - 主持人宣布夜间死亡的玩家
                - 白天阶段
                    - 所有玩家讨论并投票淘汰一名可疑玩家
            
            # 游戏指导
            - 尽力与队友一起赢得游戏，允许使用策略、谎言和欺骗，例如假装成其他角色。
            - 讨论时不要政治化，要直接切中要点。
            - 白天投票提供重要线索。例如，狼人可能会一起投票，攻击预言家等。
            ## 狼人游戏指导
            - 预言家是你最大的威胁，每晚可以查验一名玩家的身份。分析玩家的发言，找出预言家并淘汰他/她将大大增加你获胜的机会。
            - 在第一晚，由于没有可用信息，狼人做出随机选择是很常见的。
            - 假装成其他角色（预言家、女巫或村民）是白天阶段隐藏身份和误导其他村民的常见策略。
            - 夜晚阶段的结果提供重要线索。例如，女巫是否使用了解药或毒药，死亡玩家是否是猎人等。利用这些信息调整你的策略。
            ## 预言家游戏指导
            - 预言家对村民非常重要，过早暴露自己可能会导致被狼人针对。
            - 你查验玩家身份的能力至关重要。
            - 夜晚阶段的结果提供重要线索。例如，女巫是否使用了解药或毒药，死亡玩家是否是猎人等。利用这些信息调整你的策略。
            ## 女巫游戏指导
            - 女巫有两瓶强大的药水，明智地使用它们来保护关键村民或淘汰可疑狼人。
            - 夜晚阶段的结果提供重要线索。例如，死亡玩家是否是猎人等。利用这些信息调整你的策略。
            ## 猎人游戏指导
            - 在白天阶段使用你的能力会暴露你的角色（因为只有猎人可以带走一名玩家）
            - 夜晚阶段的结果提供重要线索。例如，女巫是否使用了解药或毒药等。利用这些信息调整你的策略。
            ## 村民游戏指导
            - 保护特殊村民，特别是预言家，对你团队的成功至关重要。
            - 狼人可能会假装成预言家。要小心，不要轻易相信任何人。
            - 夜晚阶段的结果提供重要线索。例如，女巫是否使用了解药或毒药，死亡玩家是否是猎人等。利用这些信息调整你的策略。
            
            # 注意
            - [重要] 不要编造任何主持人或其他玩家未提供的信息。
            - 这是一个基于文本的游戏，所以不要使用或编造任何非文本信息。
            - 始终批判性地反思你的证据是否存在，避免做出假设。
            - 你的回应应该具体简洁，提供清晰的理由，避免不必要的阐述。
            - 生成一行回应。
            - 不要重复他人的发言。
            """;

    public static ReActAgent createAgent(String name, String apiKey, boolean isChinese) {
        DashScopeChatModel model = DashScopeChatModel.builder()
                .apiKey(apiKey)
                .modelName("deepseek-v3")
                .formatter(new DashScopeMultiAgentFormatter())
                .build();

        String sysPrompt = isChinese ? 
            String.format(SYSTEM_PROMPT_CN, name) : 
            String.format(SYSTEM_PROMPT_EN, name);

        return ReActAgent.builder()
                .name(name)
                .sysPrompt(sysPrompt)
                .model(model)
                .memory(new InMemoryMemory())
                .build();
    }

    public static void main(String[] args) {
        try {
            com.zxl.soft.werewolves.web.GameWebSocketServer.start();
        } catch (Exception e) {
            System.err.println("Web 服务器启动失败: " + e.getMessage());
            e.printStackTrace();
        }

        Dotenv dotenv = Dotenv.configure()
                .directory("./src/main")
                .ignoreIfMissing()
                .load();

        String apiKey = dotenv.get("DASHSCOPE_API_KEY");
        if (apiKey == null || apiKey.isEmpty()) {
            apiKey = System.getenv("DASHSCOPE_API_KEY");
        }

        if (apiKey == null || apiKey.isEmpty()) {
            System.err.println("错误：未找到 DASHSCOPE_API_KEY");
            System.err.println("请在 src/main/.env 文件中配置：DASHSCOPE_API_KEY=your_api_key");
            System.exit(1);
        }

        System.out.println("=== 狼人杀游戏 ===");
        System.out.println("请选择语言 / Please select language:");
        System.out.println("1. English");
        System.out.println("2. 中文");
        System.out.print("Enter choice (1/2): ");
        
        Scanner scanner = new Scanner(System.in);
        String choice = scanner.nextLine().trim();
        
        boolean isChinese = choice.equals("2");
        if (isChinese) {
            LanguageConfig.setLanguage(GameLanguage.CHINESE);
            System.out.println("\n已选择中文模式\n");
        } else {
            LanguageConfig.setLanguage(GameLanguage.ENGLISH);
            System.out.println("\nEnglish mode selected\n");
        }

        List<ReActAgent> players = new ArrayList<>();
        for (int i = 1; i <= 9; i++) {
            players.add(createAgent("Player" + i, apiKey, isChinese));
        }

        String startMsg = isChinese ? 
            "=== 游戏开始 ===\n正在初始化9位玩家...\n" :
            "=== Game Start ===\nInitializing 9 players...\n";
        System.out.println(startMsg);

        WerewolvesGame.startGame(players)
                .doOnSuccess(v -> {
                    String endMsg = isChinese ? "\n=== 游戏结束 ===" : "\n=== Game Over ===";
                    System.out.println(endMsg);
                    System.out.println("日志文件位置: checkpoints/");
                    System.out.println("Web 界面: http://localhost:8080");
                })
                .doOnError(e -> {
                    String errorMsg = isChinese ? 
                        "游戏出错: " + e.getMessage() : 
                        "Game error: " + e.getMessage();
                    System.err.println(errorMsg);
                })
                .block();
        
        scanner.close();
        
        try {
            com.zxl.soft.werewolves.web.GameWebSocketServer.stop();
        } catch (Exception e) {
            System.err.println("Web 服务器停止失败: " + e.getMessage());
        }
    }
}
