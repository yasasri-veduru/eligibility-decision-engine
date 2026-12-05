package com.eligibility.rules;

import com.eligibility.model.Applicant;

import java.util.List;

public class XorRule implements Rule {

    private final List<Rule> children;

    public XorRule(List<Rule> children) {
        if (children == null || children.size() < 2) {
            throw new IllegalArgumentException(
                "XOR requires at least two child rules"
            );
        }

        if (children.stream().anyMatch(child -> child == null)) {
            throw new IllegalArgumentException(
                "XOR cannot contain null child rules"
            );
        }

        this.children = List.copyOf(children);
    }

    @Override
    public boolean evaluate(Applicant applicant) {
        int passingChildren = 0;

        for (Rule child : children) {
            if (child.evaluate(applicant)) {
                passingChildren++;
            }
        }

        return passingChildren == 1;
    }

    @Override
    public String getRuleName() {
        return "XOR";
    }

    @Override
    public String getFailureMessage() {
        return "Exactly one condition must be satisfied";
    }

    @Override
    public String getSuccessMessage() {
        return "Exactly one condition was satisfied";
    }
    @Override
public <R> R accept(RuleVisitor<R> visitor) {
    if (visitor == null) {
        throw new IllegalArgumentException(
            "Rule visitor cannot be null"
        );
    }

    return visitor.visitXor(this);
}
public List<Rule> getChildren() {
    return children;
}
}