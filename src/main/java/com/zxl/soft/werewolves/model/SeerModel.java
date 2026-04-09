package com.zxl.soft.werewolves.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public class SeerModel {
    
    @JsonProperty("name")
    @JsonPropertyDescription("The name of the player you want to check")
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
