
package com.eligibility.factory;

import com.eligibility.config.RuleConfig;
import com.eligibility.rules.*;

import java.util.HashMap;
import java.util.Map;

public class RuleFactory {

    private final Map<String, RuleCreator> registry = new HashMap<>();

    public RuleFactory() {

        register("INCOME_BELOW", config ->
            new IncomeBelowRule(
                getLongParameter(config, "limit")
            )
        );

        register("MINIMUM_MARKS", config ->
            new MinimumMarksRule(
                getDoubleParameter(config, "minimum")
            )
        );

        register("AGE_BETWEEN", config ->
            new AgeBetweenRule(
                getIntParameter(config, "minimum"),
                getIntParameter(config, "maximum")
            )
        );
    }

    public void register(String type, RuleCreator creator) {

        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException(
                "Rule type cannot be null or blank"
            );
        }

        if (creator == null) {
            throw new IllegalArgumentException(
                "Rule creator cannot be null"
            );
        }

        if (registry.containsKey(type)) {
            throw new IllegalArgumentException(
                "Rule type already registered: " + type
            );
        }

        registry.put(type, creator);
    }

    public Rule createRule(RuleConfig config) {

        if (config == null) {
            throw new IllegalArgumentException(
                "Rule configuration cannot be null"
            );
        }

        String type = config.getType();

        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException(
                "Rule type cannot be null or blank"
            );
        }

        RuleCreator creator = registry.get(type);

        if (creator == null) {
            throw new IllegalArgumentException(
                "Unsupported rule type: " + type
            );
        }

        Rule rule = creator.create(config);

        if (rule == null) {
            throw new IllegalArgumentException(
                "Rule creator returned null for type: " + type
            );
        }

        return new NamedRule(type, rule);
    }

    private long getLongParameter(RuleConfig config, String key) {

        Object value = getParameter(config, key);

        if (!(value instanceof Number)) {
            throw new IllegalArgumentException(
                "Parameter '" + key + "' must be a number"
            );
        }

        return ((Number) value).longValue();
    }

    private double getDoubleParameter(RuleConfig config, String key) {

        Object value = getParameter(config, key);

        if (!(value instanceof Number)) {
            throw new IllegalArgumentException(
                "Parameter '" + key + "' must be a number"
            );
        }

        return ((Number) value).doubleValue();
    }

    private int getIntParameter(RuleConfig config, String key) {

        Object value = getParameter(config, key);

        if (!(value instanceof Number)) {
            throw new IllegalArgumentException(
                "Parameter '" + key + "' must be a number"
            );
        }

        return ((Number) value).intValue();
    }

    private Object getParameter(RuleConfig config, String key) {

        if (config.getParameters() == null) {
            throw new IllegalArgumentException(
                "Rule parameters cannot be null"
            );
        }

        if (!config.getParameters().containsKey(key)) {
            throw new IllegalArgumentException(
                "Missing parameter: " + key
            );
        }

        return config.getParameters().get(key);
    }
}
