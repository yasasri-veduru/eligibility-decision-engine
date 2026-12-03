package com.eligibility.factory;

import com.eligibility.rules.Rule;
import java.util.List;

@FunctionalInterface
public interface CompositeRuleCreator {

    Rule create(List<Rule> children);
}
