
package com.eligibility.model;
import java.util.List;

public class Decision {
    private final DecisionStatus status;
    private final List<String> reasons;
    private final String policyVersion;
    public Decision(DecisionStatus status, List<String> reasons, String policyVersion) {
        if (status == null) {
            throw new IllegalArgumentException("Decision status cannot be null");
        }
        if (reasons == null || reasons.isEmpty()) {
            throw new IllegalArgumentException("Reasons cannot be null or empty");
        }
        for (String reason : reasons) {
            if (reason == null || reason.isBlank()) {
                throw new IllegalArgumentException("Reasons cannot contain null or blank values");
            }
        }
        if (policyVersion == null || policyVersion.isBlank()) {
            throw new IllegalArgumentException("Policy version cannot be null or blank");
        }
        this.status = status;
        this.reasons = List.copyOf(reasons);
        this.policyVersion = policyVersion;
    }
    public DecisionStatus getStatus() {
        return status;
    }
    public List<String> getReasons() {
        return reasons;
    }
    public String getPolicyVersion() {
        return policyVersion;
    }
}
