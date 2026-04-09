package com.zxl.soft.werewolves.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import java.util.List;

public class VoteModel {
    
    @JsonProperty("vote")
    @JsonPropertyDescription("The name of the player you want to vote for")
    private String vote;

    public String getVote() {
        return vote;
    }

    public void setVote(String vote) {
        this.vote = vote;
    }

    public static Class<VoteModel> getModelClass(List<String> playerNames) {
        return VoteModel.class;
    }
}
