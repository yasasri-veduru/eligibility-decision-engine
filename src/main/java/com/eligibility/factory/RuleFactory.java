
package com.eligibility.factory;

import com.eligibility.config.RuleConfig;
import com.eligibility.rules.AgeBetweenRule;
import com.eligibility.rules.AndRule;
import com.eligibility.rules.CategoryRule;
import com.eligibility.rules.IncomeBelowRule;
import com.eligibility.rules.MinimumMarksRule;
import com.eligibility.rules.NamedRule;
import com.eligibility.rules.NotRule;
import com.eligibility.rules.OrRule;
import com.eligibility.rules.Rule;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class RuleFactory {

    private final Map<String, RuleCreator> registry =
        new HashMap<>();

    private final Map<String, Set<String>> parameterRegistry =
        new HashMap<>();

    private final Map<String, CompositeRegistration> compositeRegistry =
        new HashMap<>();

    public RuleFactory() {

        register("INCOME_BELOW", Set.of("limit"), config ->
            new IncomeBelowRule(
                getLongParameter(config, "limit")
            )
        );

        register("MINIMUM_MARKS", Set.of("minimum"), config ->
            new MinimumMarksRule(
                getDoubleParameter(config, "minimum")
            )
        );

        register("AGE_BETWEEN", Set.of("minimum", "maximum"), config ->
            new AgeBetweenRule(
                getIntegerParameter(config, "minimum"),
                getIntegerParameter(config, "maximum")
            )
        );

        register("CATEGORY", Set.of("allowed"), config ->
            new CategoryRule(
                getStringSetParameter(config, "allowed")
            )
        );

        registerComposite("AND", 2, Integer.MAX_VALUE,
            children -> new AndRule(children));

        registerComposite("OR", 2, Integer.MAX_VALUE,
            children -> new OrRule(children));

        registerComposite("NOT", 1, 1,
            children -> new NotRule(children.get(0)));
    }

    // Existing registration method retained for custom rules.
    public void register(String type, RuleCreator creator) {
        register(type, null, creator);
    }

    // Registration with explicitly permitted parameter names.
    public void register(
        String type,
        Set<String> parameterKeys,
        RuleCreator creator
    ) {

        String normalizedType = normalizeType(type);

        if (creator == null) {
            throw new IllegalArgumentException(
                "Rule creator cannot be null"
            );
        }

        if (isRegisteredType(normalizedType)) {
            throw new IllegalArgumentException(
                "Rule type already registered: " + normalizedType
            );
        }

        registry.put(normalizedType, creator);

        parameterRegistry.put(
            normalizedType,
            parameterKeys == null ? null : Set.copyOf(parameterKeys)
        );
    }

    public void registerComposite(
        String type,
        int minChildren,
        int maxChildren,
        CompositeRuleCreator creator
    ) {

        String normalizedType = normalizeType(type);

        if (creator == null) {
            throw new IllegalArgumentException(
                "Composite rule creator cannot be null"
            );
        }

        if (minChildren < 1 || maxChildren < minChildren) {
            throw new IllegalArgumentException(
                "Invalid composite child limits for: " + normalizedType
            );
        }

        if (isRegisteredType(normalizedType)) {
            throw new IllegalArgumentException(
                "Rule type already registered: " + normalizedType
            );
        }

        compositeRegistry.put(
            normalizedType,
            new CompositeRegistration(
                minChildren,
                maxChildren,
                creator
            )
        );
    }

    public boolean isRegisteredType(String type) {

        if (type == null || type.isBlank()) {
            return false;
        }

        String normalizedType = normalizeType(type);

        return registry.containsKey(normalizedType)
            || compositeRegistry.containsKey(normalizedType);
    }

    public boolean isCompositeType(String type) {

        if (type == null || type.isBlank()) {
            return false;
        }

        return compositeRegistry.containsKey(normalizeType(type));
    }

    public void validateCompositeArity(
        String type,
        int childCount
    ) {

        String normalizedType = normalizeType(type);

        CompositeRegistration registration =
            compositeRegistry.get(normalizedType);

        if (registration == null) {
            throw new IllegalArgumentException(
                "Unknown composite rule type: " + normalizedType
            );
        }

        if (childCount < registration.minChildren()
            || childCount > registration.maxChildren()) {

            throw new IllegalArgumentException(
                normalizedType + " requires "
                + (registration.minChildren() == registration.maxChildren()
                    ? registration.minChildren() + " child rule(s)"
                    : "between " + registration.minChildren()
                        + " and " + registration.maxChildren()
                        + " child rules")
            );
        }
    }

    public Rule createRule(RuleConfig config) {

        if (config == null) {
            throw new IllegalArgumentException(
                "Rule configuration cannot be null"
            );
        }

        String type = normalizeType(config.getType());

        List<RuleConfig> children = config.getChildren();

        Rule rule;

        CompositeRegistration composite =
            compositeRegistry.get(type);

        if (composite != null) {

            if (config.getParameters() != null
                && !config.getParameters().isEmpty()) {
                throw new IllegalArgumentException(
                    "Composite rule cannot contain parameters: " + type
                );
            }

            if (children == null) {
                throw new IllegalArgumentException(
                    "Composite rule must contain child rules: " + type
                );
            }

            validateCompositeArity(type, children.size());

            if (children.stream().anyMatch(child -> child == null)) {
                throw new IllegalArgumentException(
                    "Composite rule cannot contain null children"
                );
            }

            List<Rule> builtChildren = createChildren(children);

            rule = composite.creator().create(builtChildren);

        } else {

            if (children != null && !children.isEmpty()) {
                throw new IllegalArgumentException(
                    "Leaf rule cannot contain children: " + type
                );
            }

            RuleCreator creator = registry.get(type);

            if (creator == null) {
                throw new IllegalArgumentException(
                    "Unsupported rule type: " + type
                );
            }

            validateParameterKeys(type, config);

            rule = creator.create(config);
        }

        if (rule == null) {
            throw new IllegalStateException(
                "Rule creator returned null for: " + type
            );
        }

        return new NamedRule(type, rule);
    }

    private void validateParameterKeys(
        String type,
        RuleConfig config
    ) {

        Set<String> allowedKeys = parameterRegistry.get(type);

        // Custom rules without registered parameter metadata
        // retain responsibility for their own parameter validation.
        if (allowedKeys == null) {
            return;
        }

        Map<String, Object> parameters = config.getParameters();

        if (parameters == null) {
            return;
        }

        for (String key : parameters.keySet()) {

            if (!allowedKeys.contains(key)) {
                throw new IllegalArgumentException(
                    "Unknown parameter '" + key
                    + "' for rule " + type
                    + ". Allowed parameters: " + allowedKeys
                );
            }
        }
    }

    private List<Rule> createChildren(
        List<RuleConfig> children
    ) {

        return children.stream()
            .map(this::createRule)
            .toList();
    }

    private String normalizeType(String type) {

        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException(
                "Rule type cannot be null or blank"
            );
        }

        return type.trim().toUpperCase(Locale.ROOT);
    }

    private long getLongParameter(
        RuleConfig config,
        String key
    ) {

        Object value = getParameter(config, key);

        if (!(value instanceof Number number)) {
            throw new IllegalArgumentException(
                "Parameter '" + key + "' must be numeric"
            );
        }

        try {
            return new BigDecimal(number.toString()).longValueExact();
        } catch (NumberFormatException | ArithmeticException e) {
            throw new IllegalArgumentException(
                "Parameter '" + key + "' must be an integer",
                e
            );
        }
    }

    private int getIntegerParameter(
        RuleConfig config,
        String key
    ) {

        Object value = getParameter(config, key);

        if (!(value instanceof Number number)) {
            throw new IllegalArgumentException(
                "Parameter '" + key + "' must be numeric"
            );
        }

        try {
            return new BigDecimal(number.toString()).intValueExact();
        } catch (NumberFormatException | ArithmeticException e) {
            throw new IllegalArgumentException(
                "Parameter '" + key + "' must be an integer",
                e
            );
        }
    }

    private double getDoubleParameter(
        RuleConfig config,
        String key
    ) {

        Object value = getParameter(config, key);

        if (!(value instanceof Number number)) {
            throw new IllegalArgumentException(
                "Parameter '" + key + "' must be numeric"
            );
        }

        return number.doubleValue();
    }

    private Set<String> getStringSetParameter(
        RuleConfig config,
        String key
    ) {

        Object value = getParameter(config, key);

        if (!(value instanceof List<?> list) ||
            list.isEmpty()) {
            throw new IllegalArgumentException(
                "Parameter '" + key + "' must be a non-empty list"
            );
        }

        if (list.stream().anyMatch(item ->
            !(item instanceof String text) || text.isBlank()
        )) {
            throw new IllegalArgumentException(
                "Parameter '" + key + "' must contain non-blank strings"
            );
        }

        return list.stream()
            .map(item -> ((String) item).trim().toUpperCase(Locale.ROOT))
            .collect(Collectors.toUnmodifiableSet());
    }

    private Object getParameter(
        RuleConfig config,
        String key
    ) {

        if (config.getParameters() == null ||
            !config.getParameters().containsKey(key)) {
            throw new IllegalArgumentException(
                "Missing parameter '" + key
                + "' for rule " + config.getType()
            );
        }

        return config.getParameters().get(key);
    }

    private record CompositeRegistration(
        int minChildren,
        int maxChildren,
        CompositeRuleCreator creator
    ) {}
}
