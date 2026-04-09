package com.zxl.soft.werewolves.model;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public class WitchResurrectModel {
    
    @JsonProperty("resurrect")
    @JsonPropertyDescription("Whether you want to resurrect the player")
    private boolean resurrect;

    public boolean isResurrect() {
        return resurrect;
    }

    public void setResurrect(boolean resurrect) {
        this.resurrect = resurrect;
    }
}
