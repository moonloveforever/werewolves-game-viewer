package com.zxl.soft.werewolves.utils;

import io.agentscope.core.ReActAgent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

class PlayersTest {

    private Players players;

    @BeforeEach
    void setUp() {
        players = new Players();
    }

    @Test
    void testAddPlayer() {
        // 测试添加玩家
        ReActAgent agent = ReActAgent.builder().name("Player1").build();
        players.addPlayer(agent, "werewolf");
        
        assertEquals(1, players.getCurrentAlive().size());
        assertEquals(1, players.getWerewolves().size());
        assertEquals(0, players.getVillagers().size());
        assertEquals(0, players.getSeer().size());
        assertEquals(0, players.getHunter().size());
        assertEquals(0, players.getWitch().size());
    }

    @Test
    void testAddDifferentRoles() {
        // 测试添加不同角色的玩家
        ReActAgent werewolf = ReActAgent.builder().name("Werewolf").build();
        ReActAgent villager = ReActAgent.builder().name("Villager").build();
        ReActAgent seer = ReActAgent.builder().name("Seer").build();
        ReActAgent hunter = ReActAgent.builder().name("Hunter").build();
        ReActAgent witch = ReActAgent.builder().name("Witch").build();
        
        players.addPlayer(werewolf, "werewolf");
        players.addPlayer(villager, "villager");
        players.addPlayer(seer, "seer");
        players.addPlayer(hunter, "hunter");
        players.addPlayer(witch, "witch");
        
        assertEquals(5, players.getCurrentAlive().size());
        assertEquals(1, players.getWerewolves().size());
        assertEquals(1, players.getVillagers().size());
        assertEquals(1, players.getSeer().size());
        assertEquals(1, players.getHunter().size());
        assertEquals(1, players.getWitch().size());
    }

    @Test
    void testUpdatePlayers() {
        // 测试更新玩家状态（标记死亡）
        ReActAgent player1 = ReActAgent.builder().name("Player1").build();
        ReActAgent player2 = ReActAgent.builder().name("Player2").build();
        
        players.addPlayer(player1, "werewolf");
        players.addPlayer(player2, "villager");
        
        assertEquals(2, players.getCurrentAlive().size());
        
        // 标记player1死亡
        java.util.Set<String> deadPlayers = new java.util.HashSet<>();
        deadPlayers.add("Player1");
        players.updatePlayers(deadPlayers);
        
        assertEquals(1, players.getCurrentAlive().size());
        assertEquals(0, players.getWerewolves().size());
        assertEquals(1, players.getVillagers().size());
    }

    @Test
    void testCheckWinning() {
        // 测试胜利条件检查
        // 1. 狼人胜利条件：狼人数量 >= 存活玩家数量的一半
        ReActAgent wolf1 = ReActAgent.builder().name("Wolf1").build();
        ReActAgent wolf2 = ReActAgent.builder().name("Wolf2").build();
        ReActAgent villager = ReActAgent.builder().name("Villager").build();
        
        players.addPlayer(wolf1, "werewolf");
        players.addPlayer(wolf2, "werewolf");
        players.addPlayer(villager, "villager");
        
        String result = players.checkWinning();
        assertNotNull(result);
        assertTrue(result.contains("werewolf"));
        
        // 2. 村民胜利条件：没有狼人存活
        Players players2 = new Players();
        ReActAgent villager1 = ReActAgent.builder().name("Villager1").build();
        ReActAgent villager2 = ReActAgent.builder().name("Villager2").build();
        
        players2.addPlayer(villager1, "villager");
        players2.addPlayer(villager2, "villager");
        
        String result2 = players2.checkWinning();
        assertNotNull(result2);
        assertTrue(result2.contains("village"));
        
        // 3. 游戏继续条件
        Players players3 = new Players();
        ReActAgent wolf = ReActAgent.builder().name("Wolf").build();
        ReActAgent villager3 = ReActAgent.builder().name("Villager3").build();
        ReActAgent villager4 = ReActAgent.builder().name("Villager4").build();
        
        players3.addPlayer(wolf, "werewolf");
        players3.addPlayer(villager3, "villager");
        players3.addPlayer(villager4, "villager");
        
        String result3 = players3.checkWinning();
        assertNull(result3);
    }

    @Test
    void testGetNameToRole() {
        // 测试获取名称到角色的映射
        ReActAgent player = ReActAgent.builder().name("Player1").build();
        players.addPlayer(player, "werewolf");
        
        assertEquals("werewolf", players.getNameToRole().get("Player1"));
    }

    @Test
    void testGetNameToAgent() {
        // 测试获取名称到代理的映射
        ReActAgent player = ReActAgent.builder().name("Player1").build();
        players.addPlayer(player, "werewolf");
        
        assertEquals(player, players.getNameToAgent().get("Player1"));
    }

    @Test
    void testGetAllPlayers() {
        // 测试获取所有玩家
        ReActAgent player1 = ReActAgent.builder().name("Player1").build();
        ReActAgent player2 = ReActAgent.builder().name("Player2").build();
        
        players.addPlayer(player1, "werewolf");
        players.addPlayer(player2, "villager");
        
        List<ReActAgent> allPlayers = players.getAllPlayers();
        assertEquals(2, allPlayers.size());
        assertTrue(allPlayers.contains(player1));
        assertTrue(allPlayers.contains(player2));
    }
}
