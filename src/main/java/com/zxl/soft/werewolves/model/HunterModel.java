package com.zxl.soft.werewolves.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public class HunterModel {
    
    @JsonProperty("shoot")
    @JsonPropertyDescription("Whether you want to use the shooting ability or not")
    private boolean shoot;

    @JsonProperty("name")
    @JsonPropertyDescription("The name of the player you want to shoot, if you don't want to the ability, just leave it empty")
    private String name;

    public boolean isShoot() {
        return shoot;
    }

    public void setShoot(boolean shoot) {
        this.shoot = shoot;
        if (!shoot) {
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
