
package com.eligibility.config;

import java.util.Map;

public class RuleConfig {

    private String type;
    private Map<String, Object> parameters;

    public RuleConfig() {
    }

    public RuleConfig(String type, Map<String, Object> parameters) {
        this.type = type;
        this.parameters = parameters;
    }

    public String getType() {
        return type;
    }

    public Map<String, Object> getParameters() {
        return parameters;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters;
    }
}
