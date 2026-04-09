package com.zxl.soft.werewolves.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public class WitchPoisonModel {
    
    @JsonProperty("poison")
    @JsonPropertyDescription("Do you want to use the poison potion")
    private boolean poison;

    @JsonProperty("name")
    @JsonPropertyDescription("The name of the player you want to poison, if you don't want to poison anyone, just leave it empty")
    private String name;

    public boolean isPoison() {
        return poison;
    }

    public void setPoison(boolean poison) {
        this.poison = poison;
        if (!poison) {
            this.name = null;
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
