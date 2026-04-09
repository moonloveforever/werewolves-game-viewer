package com.zxl.soft.werewolves.utils;

import io.agentscope.core.ReActAgent;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.MsgRole;
import io.agentscope.core.message.TextBlock;

import java.util.*;
import java.util.stream.Collectors;

public class GameUtils {

    public static int getMaxGameRound() {
        return GameConfig.getInstance().getMaxGameRound();
    }
    
    public static int getMaxDiscussionRound() {
        return GameConfig.getInstance().getMaxDiscussionRound();
    }

    public static class VoteResult {
        private String winner;
        private String conditions;

        public VoteResult(String winner, String conditions) {
            this.winner = winner;
            this.conditions = conditions;
        }

        public String getWinner() {
            return winner;
        }

        public String getConditions() {
            return conditions;
        }
    }

    public static VoteResult majorityVote(List<String> votes) {
        if (votes == null || votes.isEmpty()) {
            return new VoteResult(null, "");
        }

        Map<String, Long> voteCount = votes.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(v -> v, Collectors.counting()));

        if (voteCount.isEmpty()) {
            return new VoteResult(null, "");
        }

        String winner = Collections.max(voteCount.entrySet(), Map.Entry.comparingByValue()).getKey();
        
        String conditions = voteCount.entrySet().stream()
                .map(entry -> entry.getKey() + ": " + entry.getValue())
                .sorted()
                .collect(Collectors.joining(", "));

        return new VoteResult(winner, conditions);
    }

    public static String agentsToStr(List<ReActAgent> agents) {
        if (agents == null || agents.isEmpty()) {
            return "";
        }

        if (agents.size() == 1) {
            return agents.get(0).getName();
        }

        List<String> names = agents.stream()
                .map(ReActAgent::getName)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (names.isEmpty()) {
            return "";
        }

        String last = names.get(names.size() - 1);
        String others = String.join(", ", names.subList(0, names.size() - 1));
        return others + " and " + last;
    }

    public static String namesToStr(List<String> names) {
        if (names == null || names.isEmpty()) {
            return "";
        }

        if (names.size() == 1) {
            return names.get(0);
        }

        String last = names.get(names.size() - 1);
        String others = String.join(", ", names.subList(0, names.size() - 1));
        return others + " and " + last;
    }

    public static Msg createModeratorMsg(String content) {
        return Msg.builder()
                .name("Moderator")
                .role(MsgRole.ASSISTANT)
                .content(TextBlock.builder().text(content).build())
                .build();
    }
}
