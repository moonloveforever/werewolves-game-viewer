package com.zxl.soft.werewolves.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public class DiscussionModel {
    
    @JsonProperty("reach_agreement")
    @JsonPropertyDescription("Whether you have reached an agreement or not")
    private boolean reachAgreement;

    public boolean isReachAgreement() {
        return reachAgreement;
    }

    public void setReachAgreement(boolean reachAgreement) {
        this.reachAgreement = reachAgreement;
    }
}
