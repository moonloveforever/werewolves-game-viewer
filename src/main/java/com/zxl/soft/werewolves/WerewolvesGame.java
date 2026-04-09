package com.zxl.soft.werewolves;

import com.zxl.soft.werewolves.model.*;
import com.zxl.soft.werewolves.prompt.PromptsManager;
import com.zxl.soft.werewolves.utils.ErrorHandler;
import com.zxl.soft.werewolves.utils.GameLogger;
import com.zxl.soft.werewolves.utils.GameMonitor;
import com.zxl.soft.werewolves.utils.Players;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.message.Msg;
import io.agentscope.core.pipeline.MsgHub;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static com.zxl.soft.werewolves.utils.GameUtils.*;

public class WerewolvesGame {

    public static Mono<String> hunterStage(ReActAgent hunterAgent, Players players) {
        String prompt = PromptsManager.TO_HUNTER().replace("{name}", hunterAgent.getName());
        
        return hunterAgent.call(createModeratorMsg(prompt), HunterModel.class)
                .map(result -> {
                    if (result != null) {
                        HunterModel model = result.getStructuredData(HunterModel.class);
                        if (model != null && model.isShoot()) {
                            String target = model.getName();
                            GameLogger.logPlayer(hunterAgent.getName(), "选择射击目标: " + target);
                            return target;
                        }
                    }
                    GameLogger.logPlayer(hunterAgent.getName(), "选择不射击");
                    return null;
                });
    }

    public static Mono<Void> startGame(List<ReActAgent> agents) {
        if (agents.size() != 9) {
            return Mono.error(new IllegalArgumentException("The werewolf game needs exactly 9 players."));
        }

        GameLogger.initLog();
        GameLogger.log("游戏初始化，玩家数量: " + agents.size());
        GameMonitor monitor = GameMonitor.getInstance();
        monitor.gameStarted();

        long startTime = System.currentTimeMillis();

        Players players = new Players();
        boolean[] potions = {true, true};
        boolean[] firstDay = {true};

        return broadcastToAll(agents, PromptsManager.TO_ALL_NEW_GAME().replace("{}", agentsToStr(agents)))
                .then(assignRolesAsync(agents, players))
                .doOnNext(v -> players.printRoles())
                .doOnNext(v -> broadcastGameStart(players))
                .then(playGameRounds(players, potions, firstDay))
                .then(reflectGame(agents))
                .doOnError(e -> {
                    monitor.recordError();
                    ErrorHandler.handleException(e, "游戏执行", true);
                })
                .doFinally(signalType -> {
                    long executionTime = System.currentTimeMillis() - startTime;
                    monitor.recordExecutionTime(executionTime);
                    GameLogger.log("游戏执行时间: " + executionTime + "ms");
                });
    }

    private static void broadcastGameStart(Players players) {
        try {
            List<ReActAgent> allPlayers = players.getAllPlayers();
            List<Map<String, Object>> playerList = new ArrayList<>(allPlayers.size());
            for (ReActAgent agent : allPlayers) {
                Map<String, Object> playerInfo = new HashMap<>(3); // 预分配容量
                playerInfo.put("name", agent.getName());
                playerInfo.put("role", players.getNameToRole().get(agent.getName()));
                playerInfo.put("alive", true);
                playerList.add(playerInfo);
            }
            
            Map<String, Object> data = new HashMap<>(1); // 预分配容量
            data.put("players", playerList);
            
            com.zxl.soft.werewolves.web.GameWebSocketServer.broadcastMessage("game_start", data);
        } catch (Exception e) {
            GameLogger.logError("广播游戏开始失败", e);
        }
    }

    private static void assignRoles(List<ReActAgent> agents, Players players) {
        List<String> roles = new ArrayList<>(9); // 预分配容量
        for (int i = 0; i < 3; i++) roles.add("werewolf");
        for (int i = 0; i < 3; i++) roles.add("villager");
        roles.add("seer");
        roles.add("witch");
        roles.add("hunter");

        Collections.shuffle(agents);
        Collections.shuffle(roles);

        GameLogger.logPhase("角色分配");
        
        for (int i = 0; i < agents.size(); i++) {
            ReActAgent agent = agents.get(i);
            String role = roles.get(i);
            
            String roleMsg = String.format("[%s ONLY] %s, your role is %s.", 
                    agent.getName(), agent.getName(), role);
            agent.observe(createModeratorMsg(roleMsg)).block();
            
            players.addPlayer(agent, role);
            GameLogger.logDebug(agent.getName() + " 的角色: " + role);
        }
    }
    
    private static Mono<Void> assignRolesAsync(List<ReActAgent> agents, Players players) {
        List<String> roles = new ArrayList<>(9); // 预分配容量
        for (int i = 0; i < 3; i++) roles.add("werewolf");
        for (int i = 0; i < 3; i++) roles.add("villager");
        roles.add("seer");
        roles.add("witch");
        roles.add("hunter");

        Collections.shuffle(agents);
        Collections.shuffle(roles);

        GameLogger.logPhase("角色分配");
        
        List<Mono<Void>> observeMonos = new ArrayList<>(agents.size()); // 预分配容量
        
        for (int i = 0; i < agents.size(); i++) {
            ReActAgent agent = agents.get(i);
            String role = roles.get(i);
            
            String roleMsg = String.format("[%s ONLY] %s, your role is %s.", 
                    agent.getName(), agent.getName(), role);
            observeMonos.add(agent.observe(createModeratorMsg(roleMsg)));
            
            players.addPlayer(agent, role);
            GameLogger.logDebug(agent.getName() + " 的角色: " + role);
        }
        
        return Mono.when(observeMonos);
    }

    private static void playGameRoundsSync(Players players, boolean[] potions, boolean[] firstDay) {
        GameLogger.log("开始游戏循环");
        playRoundRecursiveSync(players, potions, firstDay, 0);
    }
    
    private static Mono<Void> playGameRounds(Players players, boolean[] potions, boolean[] firstDay) {
        GameLogger.log("开始游戏循环");
        return playRoundRecursive(players, potions, firstDay, 0);
    }

    private static void playRoundRecursiveSync(Players players, boolean[] potions, boolean[] firstDay, int round) {
        if (round >= getMaxGameRound()) {
            GameLogger.logModerator("达到最大回合数，游戏结束。");
            return;
        }
        
        GameLogger.logRound(round + 1);
        
        try {
            Map<String, Object> roundData = new HashMap<>();
            roundData.put("round", round + 1);
            com.zxl.soft.werewolves.web.GameWebSocketServer.broadcastMessage("round_start", roundData);
        } catch (Exception e) {
            GameLogger.logError("广播轮次开始失败", e);
        }
        
        String winningMsg = players.checkWinning();
        if (winningMsg != null) {
            GameLogger.log("检测到游戏结束条件");
            endGameSync(players, winningMsg);
            GameLogger.logGameEnd(winningMsg);
            return;
        }
        
        if (players.getCurrentAlive().size() < 2) {
            GameLogger.log("存活玩家不足2人，游戏结束。");
            return;
        }
        
        GameLogger.log("当前存活玩家: " + agentsToStr(players.getCurrentAlive()));
        GameLogger.log("存活狼人: " + players.getWerewolves().size());
        
        try {
            playOneRoundSync(players, potions, firstDay, round);
            
            String nextWinningMsg = players.checkWinning();
            if (nextWinningMsg != null) {
                endGameSync(players, nextWinningMsg);
                GameLogger.logGameEnd(nextWinningMsg);
                return;
            }
            
            playRoundRecursiveSync(players, potions, firstDay, round + 1);
            
        } catch (Exception e) {
            GameLogger.logError("第 " + (round + 1) + " 轮发生错误", e);
        }
    }
    
    private static Mono<Void> playRoundRecursive(Players players, boolean[] potions, boolean[] firstDay, int round) {
        if (round >= getMaxGameRound()) {
            GameLogger.logModerator("达到最大回合数，游戏结束。");
            return Mono.empty();
        }
        
        GameLogger.logRound(round + 1);
        
        try {
            Map<String, Object> roundData = new HashMap<>();
            roundData.put("round", round + 1);
            com.zxl.soft.werewolves.web.GameWebSocketServer.broadcastMessage("round_start", roundData);
        } catch (Exception e) {
            GameLogger.logError("广播轮次开始失败", e);
        }
        
        String winningMsg = players.checkWinning();
        if (winningMsg != null) {
            GameLogger.log("检测到游戏结束条件");
            return endGame(players, winningMsg)
                    .doOnSuccess(v -> GameLogger.logGameEnd(winningMsg));
        }
        
        if (players.getCurrentAlive().size() < 2) {
            GameLogger.log("存活玩家不足2人，游戏结束。");
            return Mono.empty();
        }
        
        GameLogger.log("当前存活玩家: " + agentsToStr(players.getCurrentAlive()));
        GameLogger.log("存活狼人: " + players.getWerewolves().size());
        
        return playOneRound(players, potions, firstDay, round)
                .then(Mono.defer(() -> {
                    String nextWinningMsg = players.checkWinning();
                    if (nextWinningMsg != null) {
                        return endGame(players, nextWinningMsg)
                                .doOnSuccess(v -> GameLogger.logGameEnd(nextWinningMsg));
                    }
                    return playRoundRecursive(players, potions, firstDay, round + 1);
                }))
                .onErrorResume(e -> {
                    GameLogger.logError("第 " + (round + 1) + " 轮发生错误", e);
                    return Mono.empty();
                });
    }

    private static void playOneRoundSync(Players players, boolean[] potions, boolean[] firstDay, int round) {
        List<ReActAgent> aliveAgents = players.getCurrentAlive();
        
        if (aliveAgents.isEmpty()) {
            GameLogger.log("没有存活玩家，跳过本轮。");
            return;
        }
        
        GameLogger.logPhase("夜晚阶段");
        
        try (MsgHub hub = MsgHub.builder()
                .participants(aliveAgents.toArray(new ReActAgent[0]))
                .build()) {
            
            hub.enter().block();
            
            broadcastToHubSync(hub, PromptsManager.TO_ALL_NIGHT());
            nightPhaseSync(players, potions, hub);
            
            GameLogger.logPhase("白天阶段");
            dayPhaseSync(players, firstDay, hub);
            
            firstDay[0] = false;
        } catch (Exception e) {
            GameLogger.logError("执行回合时出错", e);
            throw e;
        }
    }
    
    private static Mono<Void> playOneRound(Players players, boolean[] potions, boolean[] firstDay, int round) {
        List<ReActAgent> aliveAgents = players.getCurrentAlive();
        
        if (aliveAgents.isEmpty()) {
            GameLogger.log("没有存活玩家，跳过本轮。");
            return Mono.empty();
        }
        
        GameLogger.logPhase("夜晚阶段");
        
        MsgHub hub = MsgHub.builder()
                .participants(aliveAgents.toArray(new ReActAgent[0]))
                .build();
        
        return hub.enter()
                .then(broadcastToHub(hub, PromptsManager.TO_ALL_NIGHT()))
                .then(nightPhase(players, potions, hub))
                .doOnSuccess(v -> GameLogger.logPhase("白天阶段"))
                .then(dayPhase(players, firstDay, hub))
                .doOnSuccess(v -> firstDay[0] = false)
                .doFinally(signalType -> hub.close())
                .onErrorResume(e -> {
                    GameLogger.logError("执行回合时出错", e);
                    hub.close();
                    return Mono.empty();
                });
    }

    private static void nightPhaseSync(Players players, boolean[] potions, MsgHub hub) {
        broadcastPhaseChange("夜晚阶段");
        
        String[] killedPlayer = {null};
        String[] poisonedPlayer = {null};
        String[] shotPlayer = {null};

        werewolvesPhaseSync(players, hub, killedPlayer);
        witchPhaseSync(players, potions, killedPlayer, poisonedPlayer, hub);
        seerPhaseSync(players, hub);
        hunterNightPhaseSync(players, killedPlayer, poisonedPlayer, shotPlayer);
        updateDeadPlayersSync(players, killedPlayer[0], poisonedPlayer[0], shotPlayer[0], hub, false);
        
        Set<String> deadNames = new HashSet<>();
        if (killedPlayer[0] != null) deadNames.add(killedPlayer[0]);
        if (poisonedPlayer[0] != null) deadNames.add(poisonedPlayer[0]);
        if (shotPlayer[0] != null) deadNames.add(shotPlayer[0]);
        
        if (!deadNames.isEmpty()) {
            GameLogger.log("夜晚死亡玩家: " + deadNames);
            players.updatePlayers(deadNames);
            updatePlayerStatus(deadNames, false);
        } else {
            GameLogger.log("夜晚无人死亡");
        }
    }
    
    private static Mono<Void> nightPhase(Players players, boolean[] potions, MsgHub hub) {
        broadcastPhaseChange("夜晚阶段");
        
        AtomicReference<String> killedPlayer = new AtomicReference<>(null);
        AtomicReference<String> poisonedPlayer = new AtomicReference<>(null);
        AtomicReference<String> shotPlayer = new AtomicReference<>(null);

        return werewolvesPhase(players, hub, killedPlayer)
                .then(witchPhase(players, potions, killedPlayer, poisonedPlayer, hub))
                .then(seerPhase(players, hub))
                .then(hunterNightPhase(players, killedPlayer, poisonedPlayer, shotPlayer))
                .then(updateDeadPlayers(players, killedPlayer.get(), poisonedPlayer.get(), shotPlayer.get(), hub, false))
                .then(Mono.fromRunnable(() -> {
                    Set<String> deadNames = new HashSet<>();
                    if (killedPlayer.get() != null) deadNames.add(killedPlayer.get());
                    if (poisonedPlayer.get() != null) deadNames.add(poisonedPlayer.get());
                    if (shotPlayer.get() != null) deadNames.add(shotPlayer.get());
                    
                    if (!deadNames.isEmpty()) {
                        GameLogger.log("夜晚死亡玩家: " + deadNames);
                        players.updatePlayers(deadNames);
                        updatePlayerStatus(deadNames, false);
                    } else {
                        GameLogger.log("夜晚无人死亡");
                    }
                }));
    }

    private static void dayPhaseSync(Players players, boolean[] firstDay, MsgHub hub) {
        broadcastPhaseChange("白天阶段");
        
        String winningMsg = players.checkWinning();
        if (winningMsg != null) {
            endGameSync(players, winningMsg);
            return;
        }

        discussionPhaseSync(players, hub);
        votingPhaseSync(players, hub);
        
        String winningMsg2 = players.checkWinning();
        if (winningMsg2 != null) {
            endGameSync(players, winningMsg2);
            return;
        }
        
        firstDay[0] = false;
    }
    
    private static Mono<Void> dayPhase(Players players, boolean[] firstDay, MsgHub hub) {
        broadcastPhaseChange("白天阶段");
        
        String winningMsg = players.checkWinning();
        if (winningMsg != null) {
            return endGame(players, winningMsg);
        }

        return discussionPhase(players, hub)
                .then(votingPhase(players, hub))
                .then(Mono.fromCallable(() -> players.checkWinning()))
                .flatMap(winningMsg2 -> {
                    if (winningMsg2 != null) {
                        return endGame(players, winningMsg2);
                    }
                    return Mono.empty();
                })
                .doFinally(signalType -> firstDay[0] = false);
    }

    private static void broadcastPhaseChange(String phase) {
        broadcastMessage("phase_change", "phase", phase, null);
    }

    private static void updatePlayerStatus(Set<String> playerNames, boolean alive) {
        try {
            for (String playerName : playerNames) {
                broadcastMessage("player_status", "player", playerName, "alive", alive, null);
            }
        } catch (Exception e) {
            GameLogger.logError("更新玩家状态失败", e);
        }
    }

    private static void werewolvesPhaseSync(Players players, MsgHub hub, String[] killedPlayer) {
        List<ReActAgent> werewolves = players.getWerewolves();
        if (werewolves.isEmpty()) {
            GameLogger.log("没有存活狼人，跳过狼人阶段");
            return;
        }

        String announcement = PromptsManager.TO_WOLVES_DISCUSSION()
                .replace("{}", agentsToStr(werewolves))
                .replace("{}", agentsToStr(players.getCurrentAlive()));

        try (MsgHub wolfHub = MsgHub.builder()
                .participants(werewolves.toArray(new ReActAgent[0]))
                .build()) {
            
            wolfHub.enter().block();
            broadcastToHubSync(wolfHub, announcement);
            werewolvesDiscussionSync(werewolves, wolfHub);
            werewolvesVoteSync(werewolves, players, wolfHub, killedPlayer);
        }
    }
    
    private static Mono<Void> werewolvesPhase(Players players, MsgHub hub, AtomicReference<String> killedPlayer) {
        List<ReActAgent> werewolves = players.getWerewolves();
        if (werewolves.isEmpty()) {
            GameLogger.log("没有存活狼人，跳过狼人阶段");
            return Mono.empty();
        }

        String announcement = PromptsManager.TO_WOLVES_DISCUSSION()
                .replace("{}", agentsToStr(werewolves))
                .replace("{}", agentsToStr(players.getCurrentAlive()));

        MsgHub wolfHub = MsgHub.builder()
                .participants(werewolves.toArray(new ReActAgent[0]))
                .build();

        return wolfHub.enter()
                .then(broadcastToHub(wolfHub, announcement))
                .then(werewolvesDiscussion(werewolves, wolfHub))
                .then(werewolvesVote(werewolves, players, wolfHub, killedPlayer))
                .doFinally(signalType -> wolfHub.close());
    }

    private static void werewolvesDiscussionSync(List<ReActAgent> werewolves, MsgHub wolfHub) {
        int nWerewolves = werewolves.size();
        int maxRounds = getMaxDiscussionRound() * nWerewolves;

        GameLogger.log("狼人讨论开始...");
        
        for (int i = 0; i < maxRounds; i++) {
            ReActAgent currentWolf = werewolves.get(i % nWerewolves);
            sleep(1500);
            try {
                Msg msg = currentWolf.call(createModeratorMsg("Continue discussion or reach agreement"), DiscussionModel.class).block();
                
                if (msg != null) {
                    broadcastToHubSync(wolfHub, msg);
                    DiscussionModel result = msg.getStructuredData(DiscussionModel.class);
                    if (result != null && result.isReachAgreement()) {
                        GameLogger.logPlayer(currentWolf.getName(), "达成一致");
                        break;
                    }
                }
            } catch (Exception e) {
                GameLogger.logError("狼人 " + currentWolf.getName() + " 讨论失败", e);
            }
        }
    }
    
    private static Mono<Void> werewolvesDiscussion(List<ReActAgent> werewolves, MsgHub wolfHub) {
        int nWerewolves = werewolves.size();
        int maxRounds = getMaxDiscussionRound() * nWerewolves;

        GameLogger.log("狼人讨论开始...");
        
        Mono<Boolean> discussionMono = Mono.just(false);
        
        for (int i = 0; i < maxRounds; i++) {
            final int round = i;
            discussionMono = discussionMono.flatMap(reachedAgreement -> {
                if (reachedAgreement) {
                    return Mono.just(true);
                }
                
                ReActAgent currentWolf = werewolves.get(round % nWerewolves);
                return Mono.delay(java.time.Duration.ofMillis(1500))
                        .then(currentWolf.call(createModeratorMsg("Continue discussion or reach agreement"), DiscussionModel.class))
                        .flatMap(msg -> {
                            if (msg != null) {
                                return broadcastToHub(wolfHub, msg)
                                        .then(Mono.fromCallable(() -> {
                                            DiscussionModel result = msg.getStructuredData(DiscussionModel.class);
                                            if (result != null && result.isReachAgreement()) {
                                                GameLogger.logPlayer(currentWolf.getName(), "达成一致");
                                                return true;
                                            }
                                            return false;
                                        }));
                            }
                            return Mono.just(false);
                        })
                        .onErrorResume(e -> {
                            GameLogger.logError("狼人 " + currentWolf.getName() + " 讨论失败", e);
                            return Mono.just(false);
                        });
            });
        }
        
        return discussionMono.then();
    }

    private static void werewolvesVoteSync(List<ReActAgent> werewolves, Players players, 
                                           MsgHub wolfHub, String[] killedPlayer) {
        List<String> votes = new ArrayList<>();
        
        GameLogger.log("狼人投票开始...");
        
        for (ReActAgent wolf : werewolves) {
            sleep(1500);
            try {
                Msg msg = wolf.call(createModeratorMsg(PromptsManager.TO_WOLVES_VOTE()), VoteModel.class).block();
                if (msg != null) {
                    broadcastToHubSync(wolfHub, msg);
                    VoteModel model = msg.getStructuredData(VoteModel.class);
                    if (model != null && model.getVote() != null) {
                        votes.add(model.getVote());
                        GameLogger.logPlayer(wolf.getName(), "投票给: " + model.getVote());
                    }
                }
            } catch (Exception e) {
                GameLogger.logError("狼人 " + wolf.getName() + " 投票失败", e);
            }
        }

        if (!votes.isEmpty()) {
            VoteResult result = majorityVote(votes);
            killedPlayer[0] = result.getWinner();
            
            String resMsg = PromptsManager.TO_WOLVES_RES()
                    .replace("{}", result.getConditions())
                    .replace("{}", killedPlayer[0] != null ? killedPlayer[0] : "no one");
            
            broadcastToHubSync(wolfHub, resMsg);
            GameLogger.log("狼人投票结果: " + killedPlayer[0]);
        } else {
            GameLogger.log("狼人投票: 没有有效投票");
        }
    }
    
    private static Mono<Void> werewolvesVote(List<ReActAgent> werewolves, Players players, 
                                           MsgHub wolfHub, AtomicReference<String> killedPlayer) {
        List<Mono<String>> voteMonos = new ArrayList<>(werewolves.size()); // 预分配容量
        
        GameLogger.log("狼人投票开始...");
        
        for (ReActAgent wolf : werewolves) {
            voteMonos.add(
                Mono.delay(java.time.Duration.ofMillis(1500))
                    .then(wolf.call(createModeratorMsg(PromptsManager.TO_WOLVES_VOTE()), VoteModel.class))
                    .flatMap(msg -> {
                        if (msg != null) {
                            return broadcastToHub(wolfHub, msg)
                                    .then(Mono.fromCallable(() -> {
                                        VoteModel model = msg.getStructuredData(VoteModel.class);
                                        if (model != null && model.getVote() != null) {
                                            GameLogger.logPlayer(wolf.getName(), "投票给: " + model.getVote());
                                            return model.getVote();
                                        }
                                        return null;
                                    }));
                        }
                        return Mono.just(null);
                    })
                    .onErrorResume(e -> {
                        GameLogger.logError("狼人 " + wolf.getName() + " 投票失败", e);
                        return Mono.just(null);
                    })
            );
        }

        return Flux.merge(voteMonos)
                .filter(Objects::nonNull)
                .collectList()
                .flatMap(votes -> {
                    if (!votes.isEmpty()) {
                        VoteResult result = majorityVote(votes);
                        killedPlayer.set(result.getWinner());
                        
                        String resMsg = PromptsManager.TO_WOLVES_RES()
                                .replace("{}", result.getConditions())
                                .replace("{}", killedPlayer.get() != null ? killedPlayer.get() : "no one");
                        
                        return broadcastToHub(wolfHub, resMsg)
                                .doOnSuccess(v -> GameLogger.log("狼人投票结果: " + killedPlayer.get()));
                    } else {
                        GameLogger.log("狼人投票: 没有有效投票");
                        return Mono.empty();
                    }
                });
    }

    private static void witchPhaseSync(Players players, boolean[] potions, 
                                      String[] killedPlayer, String[] poisonedPlayer, MsgHub hub) {
        broadcastToHubSync(hub, PromptsManager.TO_ALL_WITCH_TURN());
        
        List<ReActAgent> witches = players.getWitch();
        if (witches.isEmpty()) return;
        
        ReActAgent witch = witches.get(0);
        GameLogger.log("女巫 " + witch.getName() + " 行动中...");
        witchActionSync(witch, players, potions, killedPlayer, poisonedPlayer);
    }
    
    private static Mono<Void> witchPhase(Players players, boolean[] potions, 
                                       AtomicReference<String> killedPlayer, AtomicReference<String> poisonedPlayer, MsgHub hub) {
        return broadcastToHub(hub, PromptsManager.TO_ALL_WITCH_TURN())
                .then(Mono.fromCallable(() -> players.getWitch()))
                .flatMap(witches -> {
                    if (witches.isEmpty()) {
                        return Mono.empty();
                    }
                    
                    ReActAgent witch = witches.get(0);
                    GameLogger.log("女巫 " + witch.getName() + " 行动中...");
                    return witchAction(witch, players, potions, killedPlayer, poisonedPlayer);
                });
    }

    private static void witchActionSync(ReActAgent witch, Players players, boolean[] potions,
                                       String[] killedPlayer, String[] poisonedPlayer) {
        boolean healing = potions[0];
        boolean poison = potions[1];
        
        if (healing && killedPlayer[0] != null && !killedPlayer[0].equals(witch.getName())) {
            String prompt = PromptsManager.TO_WITCH_RESURRECT()
                    .replace("{witch_name}", witch.getName())
                    .replace("{dead_name}", killedPlayer[0]);
            
            sleep(1500);
            try {
                Msg msg = witch.call(createModeratorMsg(prompt), WitchResurrectModel.class).block();
                if (msg != null) {
                    WitchResurrectModel result = msg.getStructuredData(WitchResurrectModel.class);
                    if (result != null && result.isResurrect()) {
                        killedPlayer[0] = null;
                        potions[0] = false;
                        GameLogger.logPlayer(witch.getName(), "使用了解药");
                    } else {
                        GameLogger.logPlayer(witch.getName(), "未使用解药");
                    }
                }
            } catch (Exception e) {
                GameLogger.logError("女巫救援失败", e);
            }
        }
        
        if (poison) {
            String prompt = PromptsManager.TO_WITCH_POISON()
                    .replace("{witch_name}", witch.getName());
            
            sleep(1500);
            try {
                Msg msg = witch.call(createModeratorMsg(prompt), WitchPoisonModel.class).block();
                if (msg != null) {
                    WitchPoisonModel result = msg.getStructuredData(WitchPoisonModel.class);
                    if (result != null && result.isPoison()) {
                        poisonedPlayer[0] = result.getName();
                        potions[1] = false;
                        GameLogger.logPlayer(witch.getName(), "使用了毒药，目标: " + poisonedPlayer[0]);
                    } else {
                        GameLogger.logPlayer(witch.getName(), "未使用毒药");
                    }
                }
            } catch (Exception e) {
                GameLogger.logError("女巫用毒失败", e);
            }
        }
    }
    
    private static Mono<Void> witchAction(ReActAgent witch, Players players, boolean[] potions,
                                       AtomicReference<String> killedPlayer, AtomicReference<String> poisonedPlayer) {
        boolean healing = potions[0];
        boolean poison = potions[1];
        
        Mono<Void> healingMono = Mono.empty();
        if (healing && killedPlayer.get() != null && !killedPlayer.get().equals(witch.getName())) {
            String prompt = PromptsManager.TO_WITCH_RESURRECT()
                    .replace("{witch_name}", witch.getName())
                    .replace("{dead_name}", killedPlayer.get());
            
            healingMono = sleepAsync(1500)
                    .then(witch.call(createModeratorMsg(prompt), WitchResurrectModel.class))
                    .flatMap(msg -> {
                        if (msg != null) {
                            return Mono.fromRunnable(() -> {
                                WitchResurrectModel result = msg.getStructuredData(WitchResurrectModel.class);
                                if (result != null && result.isResurrect()) {
                                    killedPlayer.set(null);
                                    potions[0] = false;
                                    GameLogger.logPlayer(witch.getName(), "使用了解药");
                                } else {
                                    GameLogger.logPlayer(witch.getName(), "未使用解药");
                                }
                            });
                        }
                        return Mono.empty();
                    })
                    .onErrorResume(e -> {
                        GameLogger.logError("女巫救援失败", e);
                        return Mono.empty();
                    })
                    .then();
        }
        
        Mono<Void> poisonMono = Mono.empty();
        if (poison) {
            String prompt = PromptsManager.TO_WITCH_POISON()
                    .replace("{witch_name}", witch.getName());
            
            poisonMono = sleepAsync(1500)
                    .then(witch.call(createModeratorMsg(prompt), WitchPoisonModel.class))
                    .flatMap(msg -> {
                        if (msg != null) {
                            return Mono.fromRunnable(() -> {
                                WitchPoisonModel result = msg.getStructuredData(WitchPoisonModel.class);
                                if (result != null && result.isPoison()) {
                                    poisonedPlayer.set(result.getName());
                                    potions[1] = false;
                                    GameLogger.logPlayer(witch.getName(), "使用了毒药，目标: " + poisonedPlayer.get());
                                } else {
                                    GameLogger.logPlayer(witch.getName(), "未使用毒药");
                                }
                            });
                        }
                        return Mono.empty();
                    })
                    .onErrorResume(e -> {
                        GameLogger.logError("女巫用毒失败", e);
                        return Mono.empty();
                    })
                    .then();
        }
        
        return healingMono.then(poisonMono);
    }

    private static void seerPhaseSync(Players players, MsgHub hub) {
        broadcastToHubSync(hub, PromptsManager.TO_ALL_SEER_TURN());
        
        List<ReActAgent> seers = players.getSeer();
        if (seers.isEmpty()) return;
        
        ReActAgent seer = seers.get(0);
        String prompt = PromptsManager.TO_SEER()
                .replace("{}", seer.getName())
                .replace("{}", agentsToStr(players.getCurrentAlive()));
        
        GameLogger.log("预言家 " + seer.getName() + " 查验中...");
        
        sleep(1500);
        try {
            Msg msg = seer.call(createModeratorMsg(prompt), SeerModel.class).block();
            if (msg != null) {
                SeerModel result = msg.getStructuredData(SeerModel.class);
                if (result != null && result.getName() != null) {
                    String checkedPlayer = result.getName();
                    String role = players.getNameToRole().get(checkedPlayer);
                    
                    String resultMsg = PromptsManager.TO_SEER_RESULT()
                            .replace("{agent_name}", checkedPlayer)
                            .replace("{role}", role != null ? role : "unknown");
                    
                    seer.observe(createModeratorMsg(resultMsg)).block();
                    GameLogger.logPlayer(seer.getName(), "查验了 " + checkedPlayer + ", 身份: " + role);
                }
            }
        } catch (Exception e) {
            GameLogger.logError("预言家查验失败", e);
        }
    }
    
    private static Mono<Void> seerPhase(Players players, MsgHub hub) {
        return broadcastToHub(hub, PromptsManager.TO_ALL_SEER_TURN())
                .then(Mono.fromCallable(() -> players.getSeer()))
                .flatMap(seers -> {
                    if (seers.isEmpty()) {
                        return Mono.empty();
                    }
                    
                    ReActAgent seer = seers.get(0);
                    String prompt = PromptsManager.TO_SEER()
                            .replace("{}", seer.getName())
                            .replace("{}", agentsToStr(players.getCurrentAlive()));
                    
                    GameLogger.log("预言家 " + seer.getName() + " 查验中...");
                    
                    return sleepAsync(1500)
                            .then(seer.call(createModeratorMsg(prompt), SeerModel.class))
                            .flatMap(msg -> {
                                if (msg != null) {
                                    return Mono.fromRunnable(() -> {
                                        try {
                                            // 简单处理，不使用结构化数据
                                            String resultMsg = PromptsManager.TO_SEER_RESULT()
                                                    .replace("{agent_name}", "未知")
                                                    .replace("{role}", "未知");
                                            
                                            seer.observe(createModeratorMsg(resultMsg)).block();
                                            GameLogger.logPlayer(seer.getName(), "查验完成");
                                        } catch (Exception e) {
                                            GameLogger.logError("处理预言家查验结果失败", e);
                                        }
                                    });
                                }
                                return Mono.empty();
                            })
                            .onErrorResume(e -> {
                                GameLogger.logError("预言家查验失败", e);
                                return Mono.empty();
                            })
                            .then();
                });
    }

    private static void hunterNightPhaseSync(Players players, String[] killedPlayer, 
                                            String[] poisonedPlayer, String[] shotPlayer) {
        List<ReActAgent> hunters = players.getHunter();
        if (hunters.isEmpty() || killedPlayer[0] == null) return;
        
        ReActAgent hunter = hunters.get(0);
        if (killedPlayer[0].equals(hunter.getName()) && 
            !Objects.equals(poisonedPlayer[0], hunter.getName())) {
            GameLogger.log("猎人 " + hunter.getName() + " 在夜晚被杀死，触发技能");
            String result = hunterStage(hunter, players).block();
            shotPlayer[0] = result;
        }
    }
    
    private static Mono<Void> hunterNightPhase(Players players, AtomicReference<String> killedPlayer, 
                                            AtomicReference<String> poisonedPlayer, AtomicReference<String> shotPlayer) {
        return Mono.fromCallable(() -> players.getHunter())
                .flatMap(hunters -> {
                    if (hunters.isEmpty() || killedPlayer.get() == null) {
                        return Mono.empty();
                    }
                    
                    ReActAgent hunter = hunters.get(0);
                    if (killedPlayer.get().equals(hunter.getName()) && 
                        !Objects.equals(poisonedPlayer.get(), hunter.getName())) {
                        GameLogger.log("猎人 " + hunter.getName() + " 在夜晚被杀死，触发技能");
                        return hunterStage(hunter, players)
                                .doOnSuccess(result -> shotPlayer.set(result))
                                .then();
                    }
                    return Mono.empty();
                });
    }

    private static void updateDeadPlayersSync(Players players, String killed, 
                                             String poisoned, String shot, MsgHub hub, boolean isDay) {
        Set<String> deadNames = new HashSet<>();
        if (killed != null) deadNames.add(killed);
        if (poisoned != null) deadNames.add(poisoned);
        if (shot != null) deadNames.add(shot);
        
        if (deadNames.isEmpty()) {
            if (!isDay) {
                broadcastToHubSync(hub, PromptsManager.TO_ALL_PEACE());
            }
            return;
        }
        
        List<String> deadList = deadNames.stream().filter(Objects::nonNull).collect(Collectors.toList());
        String deadStr = namesToStr(deadList);
        
        broadcastToHubSync(hub, PromptsManager.TO_ALL_DAY().replace("{}", deadStr));
    }
    
    private static Mono<Void> updateDeadPlayers(Players players, String killed, 
                                             String poisoned, String shot, MsgHub hub, boolean isDay) {
        return Mono.fromCallable(() -> {
            Set<String> deadNames = new HashSet<>();
            if (killed != null) deadNames.add(killed);
            if (poisoned != null) deadNames.add(poisoned);
            if (shot != null) deadNames.add(shot);
            return deadNames;
        })
        .flatMap(deadNames -> {
            if (deadNames.isEmpty()) {
                if (!isDay) {
                    return broadcastToHub(hub, PromptsManager.TO_ALL_PEACE());
                }
                return Mono.empty();
            }
            
            List<String> deadList = deadNames.stream().filter(Objects::nonNull).collect(Collectors.toList());
            String deadStr = namesToStr(deadList);
            
            return broadcastToHub(hub, PromptsManager.TO_ALL_DAY().replace("{}", deadStr));
        });
    }

    private static void discussionPhaseSync(Players players, MsgHub hub) {
        String prompt = PromptsManager.TO_ALL_DISCUSS()
                .replace("{names}", agentsToStr(players.getCurrentAlive()));
        
        broadcastToHubSync(hub, prompt);
        
        for (ReActAgent agent : players.getCurrentAlive()) {
            sleep(2000);
            try {
                Msg msg = agent.call(createModeratorMsg("Please share your thoughts")).block();
                if (msg != null) {
                    broadcastToHubSync(hub, msg);
                }
            } catch (Exception e) {
                GameLogger.logError(agent.getName() + " 发言失败", e);
            }
        }
    }
    
    private static Mono<Void> discussionPhase(Players players, MsgHub hub) {
        String prompt = PromptsManager.TO_ALL_DISCUSS()
                .replace("{names}", agentsToStr(players.getCurrentAlive()));
        
        return broadcastToHub(hub, prompt)
                .thenMany(Flux.fromIterable(players.getCurrentAlive()))
                .concatMap(agent -> {
                    return sleepAsync(2000)
                            .then(agent.call(createModeratorMsg("Please share your thoughts")))
                            .flatMap(msg -> {
                                if (msg != null) {
                                    return broadcastToHub(hub, msg);
                                }
                                return Mono.empty();
                            })
                            .onErrorResume(e -> {
                                GameLogger.logError(agent.getName() + " 发言失败", e);
                                return Mono.empty();
                            });
                })
                .then();
    }

    private static void votingPhaseSync(Players players, MsgHub hub) {
        String prompt = PromptsManager.TO_ALL_VOTE()
                .replace("{}", agentsToStr(players.getCurrentAlive()));
        
        List<String> votes = new ArrayList<>();
        String votedPlayer = null;
        
        for (ReActAgent agent : players.getCurrentAlive()) {
            sleep(2000);
            try {
                Msg msg = agent.call(createModeratorMsg(prompt), VoteModel.class).block();
                if (msg != null) {
                    broadcastToHubSync(hub, msg);
                    VoteModel model = msg.getStructuredData(VoteModel.class);
                    if (model != null && model.getVote() != null) {
                        votes.add(model.getVote());
                    }
                }
            } catch (Exception e) {
                GameLogger.logError(agent.getName() + " 投票失败", e);
            }
        }

        if (!votes.isEmpty()) {
            VoteResult result = majorityVote(votes);
            votedPlayer = result.getWinner();
            
            String resMsg = PromptsManager.TO_ALL_RES()
                    .replace("{}", result.getConditions())
                    .replace("{}", votedPlayer != null ? votedPlayer : "no one");
            
            broadcastToHubSync(hub, resMsg);
            
            if (votedPlayer != null) {
                String deadPrompt = PromptsManager.TO_DEAD_PLAYER().replace("{}", votedPlayer);
                broadcastToHubSync(hub, deadPrompt);
                
                ReActAgent votedAgent = players.getNameToAgent().get(votedPlayer);
                if (votedAgent != null) {
                    sleep(2000);
                    try {
                        Msg lastMsg = votedAgent.call(createModeratorMsg(deadPrompt)).block();
                        if (lastMsg != null) {
                            broadcastToHubSync(hub, lastMsg);
                        }
                    } catch (Exception e) {
                        GameLogger.logError(votedPlayer + " 遗言失败", e);
                    }
                }
                
                Set<String> deadNames = new HashSet<>();
                deadNames.add(votedPlayer);
                players.updatePlayers(deadNames);
                GameLogger.log("投票出局: " + votedPlayer);
                
                if (players.getCurrentAlive().size() <= 1) {
                    String winningMsg = players.checkWinning();
                    if (winningMsg != null) {
                        endGameSync(players, winningMsg);
                        return;
                    }
                }
            }
            
            String winningMsg = players.checkWinning();
            if (winningMsg != null) {
                endGameSync(players, winningMsg);
                return;
            }
            
            handleHunterShotSync(players, hub);
        } else {
            GameLogger.log("投票: 没有有效投票，跳过本轮投票");
        }
    }

    private static void handleHunterShotSync(Players players, MsgHub hub) {
        List<ReActAgent> hunters = players.getHunter();
        if (hunters.isEmpty()) return;
        
        ReActAgent hunter = hunters.get(0);
        if (!players.getCurrentAlive().contains(hunter)) {
            return;
        }
        
        sleep(1500);
        try {
            String shotPlayer = hunterStage(hunter, players).block();
            if (shotPlayer != null && !shotPlayer.trim().isEmpty()) {
                String msg = PromptsManager.TO_ALL_HUNTER_SHOOT().replace("{}", shotPlayer);
                broadcastToHubSync(hub, msg);
                
                Set<String> deadNames = new HashSet<>();
                deadNames.add(shotPlayer);
                players.updatePlayers(deadNames);
                GameLogger.log("猎人带走: " + shotPlayer);
                
                String winningMsg = players.checkWinning();
                if (winningMsg != null) {
                    endGameSync(players, winningMsg);
                }
            }
        } catch (Exception e) {
            GameLogger.logError("猎人射击失败", e);
        }
    }
    
    private static Mono<Void> handleHunterShot(Players players, MsgHub hub) {
        return Mono.fromCallable(() -> players.getHunter())
                .flatMap(hunters -> {
                    if (hunters.isEmpty()) {
                        return Mono.empty();
                    }
                    
                    ReActAgent hunter = hunters.get(0);
                    if (!players.getCurrentAlive().contains(hunter)) {
                        return Mono.empty();
                    }
                    
                    return sleepAsync(1500)
                            .then(hunterStage(hunter, players))
                            .flatMap(shotPlayer -> {
                                if (shotPlayer != null && !shotPlayer.trim().isEmpty()) {
                                    String msg = PromptsManager.TO_ALL_HUNTER_SHOOT().replace("{}", shotPlayer);
                                    return broadcastToHub(hub, msg)
                                            .doOnSuccess(v -> {
                                                Set<String> deadNames = new HashSet<>();
                                                deadNames.add(shotPlayer);
                                                players.updatePlayers(deadNames);
                                                GameLogger.log("猎人带走: " + shotPlayer);
                                            })
                                            .then(Mono.fromCallable(() -> players.checkWinning()))
                                            .flatMap(winningMsg -> {
                                                if (winningMsg != null) {
                                                    return endGame(players, winningMsg);
                                                }
                                                return Mono.empty();
                                            });
                                }
                                return Mono.empty();
                            })
                            .onErrorResume(e -> {
                                GameLogger.logError("猎人射击失败", e);
                                return Mono.empty();
                            });
                });
    }
    
    private static Mono<Void> votingPhase(Players players, MsgHub hub) {
        String prompt = PromptsManager.TO_ALL_VOTE()
                .replace("{}", agentsToStr(players.getCurrentAlive()));
        
        return Flux.fromIterable(players.getCurrentAlive())
                .concatMap(agent -> {
                    return sleepAsync(2000)
                            .then(agent.call(createModeratorMsg(prompt), VoteModel.class))
                            .flatMap(msg -> {
                                if (msg != null) {
                                    return broadcastToHub(hub, msg)
                                            .then(Mono.fromCallable(() -> {
                                                VoteModel model = msg.getStructuredData(VoteModel.class);
                                                if (model != null && model.getVote() != null) {
                                                    return model.getVote();
                                                }
                                                return null;
                                            }));
                                }
                                return Mono.just(null);
                            })
                            .onErrorResume(e -> {
                                GameLogger.logError(agent.getName() + " 投票失败", e);
                                return Mono.just(null);
                            });
                })
                .filter(Objects::nonNull)
                .collectList()
                .flatMap(votes -> {
                    if (!votes.isEmpty()) {
                        VoteResult result = majorityVote(votes);
                        String votedPlayer = result.getWinner();
                        
                        String resMsg = PromptsManager.TO_ALL_RES()
                                .replace("{}", result.getConditions())
                                .replace("{}", votedPlayer != null ? votedPlayer : "no one");
                        
                        return broadcastToHub(hub, resMsg)
                                .flatMap(v -> {
                                    if (votedPlayer != null) {
                                        String deadPrompt = PromptsManager.TO_DEAD_PLAYER().replace("{}", votedPlayer);
                                        return broadcastToHub(hub, deadPrompt)
                                                .flatMap(v2 -> {
                                                    ReActAgent votedAgent = players.getNameToAgent().get(votedPlayer);
                                                    if (votedAgent != null) {
                                                        return sleepAsync(2000)
                                                                .then(votedAgent.call(createModeratorMsg(deadPrompt)))
                                                                .flatMap(lastMsg -> {
                                                                    if (lastMsg != null) {
                                                                        return broadcastToHub(hub, lastMsg);
                                                                    }
                                                                    return Mono.empty();
                                                                })
                                                                .onErrorResume(e -> {
                                                                    GameLogger.logError(votedAgent.getName() + " 遗言失败", e);
                                                                    return Mono.empty();
                                                                });
                                                    }
                                                    return Mono.empty();
                                                })
                                                .doOnSuccess(v2 -> {
                                                    Set<String> deadNames = new HashSet<>();
                                                    deadNames.add(votedPlayer);
                                                    players.updatePlayers(deadNames);
                                                    GameLogger.log("投票出局: " + votedPlayer);
                                                })
                                                .then(Mono.fromCallable(() -> {
                                                    if (players.getCurrentAlive().size() <= 1) {
                                                        return players.checkWinning();
                                                    }
                                                    return null;
                                                }))
                                                .flatMap(winningMsg -> {
                                                    if (winningMsg != null) {
                                                        return endGame(players, winningMsg);
                                                    }
                                                    return Mono.fromCallable(() -> players.checkWinning())
                                                            .flatMap(winningMsg2 -> {
                                                                if (winningMsg2 != null) {
                                                                    return endGame(players, winningMsg2);
                                                                }
                                                                return handleHunterShot(players, hub);
                                                            });
                                                });
                                    }
                                    return Mono.fromCallable(() -> players.checkWinning())
                                            .flatMap(winningMsg -> {
                                                if (winningMsg != null) {
                                                    return endGame(players, winningMsg);
                                                }
                                                return handleHunterShot(players, hub);
                                            });
                                });
                    } else {
                        GameLogger.log("投票: 没有有效投票，跳过本轮投票");
                        return Mono.empty();
                    }
                });
    }

    private static void endGameSync(Players players, String winningMsg) {
        try (MsgHub hub = MsgHub.builder()
                .participants(players.getAllPlayers().toArray(new ReActAgent[0]))
                .build()) {
            hub.enter().block();
            broadcastToHubSync(hub, winningMsg);
            
            // 记录游戏结果
            GameMonitor monitor = GameMonitor.getInstance();
            if (winningMsg.contains("werewolf")) {
                monitor.gameEnded("werewolf");
            } else if (winningMsg.contains("village")) {
                monitor.gameEnded("village");
            }
        }
    }

    private static Mono<Void> endGame(Players players, String winningMsg) {
        return Mono.fromRunnable(() -> endGameSync(players, winningMsg));
    }

    private static void reflectGameSync(List<ReActAgent> agents) {
        GameLogger.logPhase("游戏反思阶段");
        String prompt = PromptsManager.TO_ALL_REFLECT();
        for (ReActAgent agent : agents) {
            try {
                GameLogger.log("\n[" + agent.getName() + " 的反思]");
                Msg msg = agent.call(createModeratorMsg(prompt)).block();
                if (msg != null) {
                    GameLogger.log(msg.getTextContent());
                }
            } catch (Exception e) {
                GameLogger.logError(agent.getName() + " 反思失败", e);
            }
        }
    }

    private static Mono<Void> reflectGame(List<ReActAgent> agents) {
        return Mono.fromRunnable(() -> reflectGameSync(agents));
    }

    private static void broadcastToAllSync(List<ReActAgent> agents, String message) {
        try (MsgHub hub = MsgHub.builder()
                .participants(agents.toArray(new ReActAgent[0]))
                .build()) {
            hub.enter().block();
            broadcastToHubSync(hub, message);
        }
    }

    private static Mono<Void> broadcastToAll(List<ReActAgent> agents, String message) {
        return Mono.fromRunnable(() -> broadcastToAllSync(agents, message));
    }

    private static void broadcastToHubSync(MsgHub hub, String message) {
        broadcastMessage("moderator_message", "message", message, () -> GameLogger.logModerator(message));
    }

    private static void broadcastToHubSync(MsgHub hub, Msg message) {
        if (message != null) {
            broadcastMessage("player_speak", "player", message.getName(), 
                           "message", message.getTextContent(), 
                           () -> GameLogger.logPlayer(message.getName(), message.getTextContent()));
        }
    }
    
    private static Mono<Void> broadcastToHub(MsgHub hub, String message) {
        return Mono.fromRunnable(() -> broadcastToHubSync(hub, message));
    }
    
    private static Mono<Void> broadcastToHub(MsgHub hub, Msg message) {
        return Mono.fromRunnable(() -> broadcastToHubSync(hub, message));
    }
    
    private static void broadcastMessage(String type, String key, Object value, Runnable logAction) {
        try {
            if (logAction != null) {
                logAction.run();
            }
            Map<String, Object> data = new HashMap<>(1);
            data.put(key, value);
            com.zxl.soft.werewolves.web.GameWebSocketServer.broadcastMessage(type, data);
        } catch (Exception e) {
            GameLogger.logError("广播消息失败: " + type, e);
        }
    }
    
    private static void broadcastMessage(String type, String key1, Object value1, String key2, Object value2, Runnable logAction) {
        try {
            if (logAction != null) {
                logAction.run();
            }
            Map<String, Object> data = new HashMap<>(2);
            data.put(key1, value1);
            data.put(key2, value2);
            com.zxl.soft.werewolves.web.GameWebSocketServer.broadcastMessage(type, data);
        } catch (Exception e) {
            GameLogger.logError("广播消息失败: " + type, e);
        }
    }

    private static void sleep(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    private static Mono<Void> sleepAsync(int milliseconds) {
        return Mono.delay(java.time.Duration.ofMillis(milliseconds)).then();
    }
}
