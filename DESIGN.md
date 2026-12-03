# Design Document — Eligibility Decision Engine

## 1. Project Overview

The Eligibility Decision Engine is a configurable Java application that evaluates applicants against scholarship and government scheme eligibility policies.

Policies are defined using JSON configuration rather than hardcoded Java conditions.

The engine produces:
- An eligibility decision: `ELIGIBLE`, `NOT_ELIGIBLE`, or `NEEDS_REVIEW`.
- Human-readable explanations.
- An ordered audit log.
- Policy version information for traceability.

## 2. Architecture and Design Patterns

### 2.1 Specification Pattern

**Where:** `Rule` interface and individual rule implementations.

Examples:
- `IncomeBelowRule`
- `MinimumMarksRule`
- `AgeBetweenRule`
- `CategoryRule`

**Why:** Each eligibility condition is represented as an independent specification. Rules can be evaluated individually and combined without embedding eligibility logic in the applicant or engine classes.

**Alternative rejected:** A single large class containing all eligibility conditions. This would make adding and modifying conditions increasingly difficult.

### 2.2 Composite Pattern

**Where:** `AndRule`, `OrRule`, and `NotRule`.

**Why:** Individual rules and groups of rules can be treated uniformly. Complex eligibility policies can be constructed from simpler conditions.

For example:

- AND: Every child condition must pass.
- OR: At least one child condition must pass.
- NOT: Reverses the result of its child condition.

**Why composition instead of a deep inheritance hierarchy:** Eligibility conditions have different combinations and nesting requirements. Composition allows policies to be assembled dynamically without creating numerous specialized subclasses.

### 2.3 Decorator Pattern

**Where:** `NamedRule`.

**Why:** A rule can be wrapped with a meaningful name while preserving its underlying evaluation behaviour.

This separates rule identity and presentation from the actual eligibility logic.

**Alternative rejected:** Adding naming and presentation responsibilities to every individual rule implementation.

### 2.4 Strategy Pattern

**Where:** `DecisionStrategy` and `AllMustPassStrategy`.

**Why:** The decision-making algorithm is separated from rule evaluation. This allows different decision policies to be introduced without rewriting the rule engine.

**Current limitation:** The implementation currently uses the all-rules-must-pass strategy. Additional strategies and configuration-based selection are planned.

### 2.5 Factory and Registry Pattern

**Where:** `RuleFactory`, `RuleCreator`, and `CompositeRuleCreator`.

**Why:** JSON rule configurations are converted into executable rule objects through a registry of rule creators.

The registry supports:
- Registering leaf rule types.
- Registering composite rule types.
- Validating composite child counts.
- Constructing nested rule structures recursively.

This avoids a large conditional or switch statement whenever a new rule type is introduced.

**Alternative rejected:** Hardcoding every supported rule type inside one large rule-construction method.

### 2.6 Visitor Pattern

**Status:** Not currently implemented.

The Visitor pattern may be considered for future features such as What-if analysis, where different rule types require different analysis operations.

It is intentionally deferred until there is a demonstrated need. Introducing it prematurely would increase complexity without providing a current benefit.

## 3. Configuration and Validation

Policies are stored as JSON files.

The configuration layer includes:
- `SchemePolicy`
- `RuleConfig`
- `PolicyLoader`
- `PolicyValidator`
- `PolicyLinter`

Structural validation checks whether the policy configuration is well-formed.

Semantic linting identifies problems such as:
- Impossible combinations of age ranges.
- Non-overlapping category restrictions.
- Duplicate sibling rules.
- Redundant income and marks conditions.
- Double negation.

Lint findings are classified as `ERROR` or `WARNING`.

Policies containing semantic errors are prevented from proceeding to eligibility evaluation.

## 4. Evaluation and Auditability

The rule engine evaluates configured rules against an applicant profile.

The audit log records:
- Rule name.
- Evaluation outcome.
- Explanation.
- Execution order.
- Evaluation timestamp.
- Nesting depth.

Nesting depth allows composite rule evaluations to be displayed as an indented audit tree.

Policy version information is retained with the final decision.

## 5. Design Principles

The project follows these principles:

- **Single Responsibility:** Rule evaluation, configuration loading, validation, and decision-making are separated.
- **Open/Closed Principle:** New rule types can be registered without modifying the existing rule-construction flow.
- **Composition over inheritance:** Complex policies are assembled from smaller rule objects.
- **Separation of concerns:** The engine evaluates rules while decision strategies determine the final decision.
- **Traceability:** Every evaluation produces explanations and an audit trail.

## 6. Limitations and Future Improvements

The current implementation is a prototype and has several areas for improvement:

1. Additional decision strategies, including threshold-based strategies.
2. More complete handling of missing applicant information and manual review.
3. External applicant input instead of hardcoded sample data.
4. A more unified evaluation and audit model.
5. Improved applicant modelling through immutability, builders, and enums.
6. Better support for policy version management and historical decision reproduction.
7. What-if analysis to explain possible ways an applicant could satisfy a policy.

These improvements can be introduced incrementally without discarding the existing architecture.

## 7. Testing

The project uses JUnit 5 for unit and integration testing.

Tests cover:
- Individual rule behaviour.
- Composite rule evaluation.
- Rule registration and construction.
- Policy validation and linting.
- Decision strategies.
- Audit-log generation.
- End-to-end policy evaluation.

The Maven Wrapper can be used to run the test suite:

```bash
./mvnw test
```
