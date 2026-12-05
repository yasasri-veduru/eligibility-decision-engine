
package com.eligibility.rules;

public interface RuleVisitor<R> {

    R visitIncomeBelow(IncomeBelowRule rule);

    R visitMinimumMarks(MinimumMarksRule rule);

    R visitCategory(CategoryRule rule);

    R visitAgeBetween(AgeBetweenRule rule);

    R visitAnd(AndRule rule);

    R visitOr(OrRule rule);

    R visitNot(NotRule rule);

    R visitXor(XorRule rule);

    R visitNamed(NamedRule rule);

    default R visitUnknown(Rule rule) {
        throw new UnsupportedOperationException(
            "Visitor does not support rule type: "
                + rule.getRuleName()
        );
    }
}
