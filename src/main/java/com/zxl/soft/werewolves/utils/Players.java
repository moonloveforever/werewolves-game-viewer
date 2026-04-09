package com.zxl.soft.werewolves.utils;

import com.zxl.soft.werewolves.prompt.EnglishPrompts;
import io.agentscope.core.ReActAgent;

import java.util.*;
import java.util.stream.Collectors;

import static com.zxl.soft.werewolves.utils.GameUtils.namesToStr;

public class Players {
    
    private final Map<String, String> nameToRole = new HashMap<>(9); // 预分配9个玩家的容量
    private final Map<String, ReActAgent> nameToAgent = new HashMap<>(9); // 预分配9个玩家的容量
    private final Map<String, List<String>> roleToNames = new HashMap<>(5); // 预分配5个角色的容量
    
    private final List<ReActAgent> werewolves = new ArrayList<>(3); // 预分配3个狼人的容量
    private final List<ReActAgent> villagers = new ArrayList<>(3); // 预分配3个村民的容量
    private final List<ReActAgent> seer = new ArrayList<>(1); // 预分配1个预言家的容量
    private final List<ReActAgent> hunter = new ArrayList<>(1); // 预分配1个猎人的容量
    private final List<ReActAgent> witch = new ArrayList<>(1); // 预分配1个女巫的容量
    private final List<ReActAgent> currentAlive = new ArrayList<>(9); // 预分配9个玩家的容量
    private final List<ReActAgent> allPlayers = new ArrayList<>(9); // 预分配9个玩家的容量

    public void addPlayer(ReActAgent player, String role) {
        String playerName = player.getName();
        nameToRole.put(playerName, role);
        nameToAgent.put(playerName, player);
        
        roleToNames.computeIfAbsent(role, k -> new ArrayList<>()).add(playerName);
        allPlayers.add(player);
        
        switch (role) {
            case "werewolf":
                werewolves.add(player);
                break;
            case "villager":
                villagers.add(player);
                break;
            case "seer":
                seer.add(player);
                break;
            case "hunter":
                hunter.add(player);
                break;
            case "witch":
                witch.add(player);
                break;
            default:
                throw new IllegalArgumentException("Unknown role: " + role);
        }
        
        currentAlive.add(player);
    }

    public void updatePlayers(Set<String> deadPlayerNames) {
        werewolves.removeIf(p -> deadPlayerNames.contains(p.getName()));
        villagers.removeIf(p -> deadPlayerNames.contains(p.getName()));
        seer.removeIf(p -> deadPlayerNames.contains(p.getName()));
        hunter.removeIf(p -> deadPlayerNames.contains(p.getName()));
        witch.removeIf(p -> deadPlayerNames.contains(p.getName()));
        currentAlive.removeIf(p -> deadPlayerNames.contains(p.getName()));
    }

    public void printRoles() {
        System.out.println("Roles:");
        for (Map.Entry<String, String> entry : nameToRole.entrySet()) {
            System.out.println(" - " + entry.getKey() + ": " + entry.getValue());
        }
    }

    public String checkWinning() {
        if (currentAlive.isEmpty()) {
            System.out.println("[DEBUG] 检查胜负: 存活玩家为空");
            return null;
        }

        System.out.println("[DEBUG] 检查胜负 - 存活玩家: " + currentAlive.size() + 
                          ", 狼人: " + werewolves.size());

        String trueRoles = String.format(
            "%s are werewolves, %s are villagers, %s is the seer, %s is the hunter, and %s is the witch.",
            namesToStr(roleToNames.getOrDefault("werewolf", Collections.emptyList())),
            namesToStr(roleToNames.getOrDefault("villager", Collections.emptyList())),
            namesToStr(roleToNames.getOrDefault("seer", Collections.emptyList())),
            namesToStr(roleToNames.getOrDefault("hunter", Collections.emptyList())),
            namesToStr(roleToNames.getOrDefault("witch", Collections.emptyList()))
        );

        if (werewolves.size() * 2 >= currentAlive.size()) {
            System.out.println("[DEBUG] 狼人胜利条件满足");
            return EnglishPrompts.TO_ALL_WOLF_WIN
                    .replace("{n_alive}", String.valueOf(currentAlive.size()))
                    .replace("{n_werewolves}", String.valueOf(werewolves.size()))
                    .replace("{true_roles}", trueRoles);
        }
        
        if (werewolves.isEmpty()) {
            System.out.println("[DEBUG] 村民胜利条件满足");
            return EnglishPrompts.TO_ALL_VILLAGE_WIN
                    .replace("{true_roles}", trueRoles);
        }
        
        System.out.println("[DEBUG] 游戏继续");
        return null;
    }

    public List<ReActAgent> getWerewolves() {
        return Collections.unmodifiableList(werewolves);
    }

    public List<ReActAgent> getVillagers() {
        return Collections.unmodifiableList(villagers);
    }

    public List<ReActAgent> getSeer() {
        return Collections.unmodifiableList(seer);
    }

    public List<ReActAgent> getHunter() {
        return Collections.unmodifiableList(hunter);
    }

    public List<ReActAgent> getWitch() {
        return Collections.unmodifiableList(witch);
    }

    public List<ReActAgent> getCurrentAlive() {
        return Collections.unmodifiableList(currentAlive);
    }

    public List<ReActAgent> getAllPlayers() {
        return Collections.unmodifiableList(allPlayers);
    }

    public Map<String, String> getNameToRole() {
        return Collections.unmodifiableMap(nameToRole);
    }

    public Map<String, ReActAgent> getNameToAgent() {
        return Collections.unmodifiableMap(nameToAgent);
    }
}
