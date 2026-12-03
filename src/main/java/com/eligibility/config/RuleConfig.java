
package com.eligibility.config;

import java.util.List;
import java.util.Map;

public class RuleConfig {

    private String type;
    private Map<String, Object> parameters;
    private List<RuleConfig> children;
    public RuleConfig() {
}

    public RuleConfig(
    String type,
    Map<String, Object> parameters
) {
    this(type, parameters, null);
}

    public RuleConfig(
        String type,
        Map<String, Object> parameters,
        List<RuleConfig> children
    ) {
        this.type = type;
        this.parameters = parameters;
        this.children = children;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Map<String, Object> getParameters() {
        return parameters;
    }

    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters;
    }

    public List<RuleConfig> getChildren() {
        return children;
    }

    public void setChildren(List<RuleConfig> children) {
        this.children = children;
    }
}
