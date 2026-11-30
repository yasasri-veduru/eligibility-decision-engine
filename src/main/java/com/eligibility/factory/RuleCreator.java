
package com.eligibility.factory;

import com.eligibility.config.RuleConfig;
import com.eligibility.rules.Rule;

@FunctionalInterface
public interface RuleCreator {

    Rule create(RuleConfig config);
}
