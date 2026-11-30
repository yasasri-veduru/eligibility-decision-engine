
package com.eligibility.config;

import java.util.List;

public class SchemePolicy {

    private String schemeName;
    private String policyVersion;
    private List<RuleConfig> rules;

    public SchemePolicy() {
    }

    public SchemePolicy(
            String schemeName,
            String policyVersion,
            List<RuleConfig> rules) {

        this.schemeName = schemeName;
        this.policyVersion = policyVersion;
        this.rules = rules;
    }

    public String getSchemeName() {
        return schemeName;
    }

    public String getPolicyVersion() {
        return policyVersion;
    }

    public List<RuleConfig> getRules() {
        return rules;
    }

    public void setSchemeName(String schemeName) {
        this.schemeName = schemeName;
    }

    public void setPolicyVersion(String policyVersion) {
        this.policyVersion = policyVersion;
    }

    public void setRules(List<RuleConfig> rules) {
        this.rules = rules;
    }
}
