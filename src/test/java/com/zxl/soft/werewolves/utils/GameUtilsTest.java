package com.zxl.soft.werewolves.utils;

import io.agentscope.core.ReActAgent;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

class GameUtilsTest {

    @Test
    void testMajorityVote() {
        // 测试多数投票
        List<String> votes = new ArrayList<>();
        votes.add("Player1");
        votes.add("Player1");
        votes.add("Player2");
        votes.add("Player1");
        
        GameUtils.VoteResult result = GameUtils.majorityVote(votes);
        assertEquals("Player1", result.getWinner());
        assertTrue(result.getConditions().contains("Player1: 3"));
        assertTrue(result.getConditions().contains("Player2: 1"));
    }

    @Test
    void testMajorityVoteEmpty() {
        // 测试空投票
        List<String> votes = new ArrayList<>();
        GameUtils.VoteResult result = GameUtils.majorityVote(votes);
        assertNull(result.getWinner());
        assertEquals("", result.getConditions());
    }

    @Test
    void testAgentsToStr() {
        // 测试代理列表转字符串
        List<ReActAgent> agents = new ArrayList<>();
        agents.add(ReActAgent.builder().name("Player1").build());
        agents.add(ReActAgent.builder().name("Player2").build());
        agents.add(ReActAgent.builder().name("Player3").build());
        
        String result = GameUtils.agentsToStr(agents);
        assertEquals("Player1, Player2 and Player3", result);
    }

    @Test
    void testAgentsToStrSingle() {
        // 测试单个代理转字符串
        List<ReActAgent> agents = new ArrayList<>();
        agents.add(ReActAgent.builder().name("Player1").build());
        
        String result = GameUtils.agentsToStr(agents);
        assertEquals("Player1", result);
    }

    @Test
    void testAgentsToStrEmpty() {
        // 测试空代理列表
        List<ReActAgent> agents = new ArrayList<>();
        String result = GameUtils.agentsToStr(agents);
        assertEquals("", result);
    }

    @Test
    void testNamesToStr() {
        // 测试名称列表转字符串
        List<String> names = new ArrayList<>();
        names.add("Player1");
        names.add("Player2");
        names.add("Player3");
        
        String result = GameUtils.namesToStr(names);
        assertEquals("Player1, Player2 and Player3", result);
    }

    @Test
    void testNamesToStrSingle() {
        // 测试单个名称转字符串
        List<String> names = new ArrayList<>();
        names.add("Player1");
        
        String result = GameUtils.namesToStr(names);
        assertEquals("Player1", result);
    }

    @Test
    void testNamesToStrEmpty() {
        // 测试空名称列表
        List<String> names = new ArrayList<>();
        String result = GameUtils.namesToStr(names);
        assertEquals("", result);
    }

    @Test
    void testCreateModeratorMsg() {
        // 测试创建主持人消息
        String content = "Test message";
        var msg = GameUtils.createModeratorMsg(content);
        assertEquals("Moderator", msg.getName());
        assertEquals(content, msg.getTextContent());
    }
}
