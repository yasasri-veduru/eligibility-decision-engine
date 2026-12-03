# Eligibility Decision Engine

[![Java CI](https://github.com/yasasri-veduru/eligibility-decision-engine/actions/workflows/ci.yml/badge.svg)](https://github.com/yasasri-veduru/eligibility-decision-engine/actions/workflows/ci.yml)

A configurable Java-based eligibility evaluation system that determines whether an applicant qualifies for scholarships or government schemes using policy rules defined in JSON configuration files.

## Problem Statement

Eligibility criteria for scholarships and government schemes can change over time. Hardcoding these conditions into application logic makes policy updates difficult to maintain.

This project addresses that problem by separating eligibility policies from the evaluation engine.

Policy administrators can modify supported eligibility criteria through JSON configuration without changing the engine's evaluation logic.

## Key Features

- Configurable eligibility policies using JSON.
- Multiple scholarship schemes with different eligibility criteria.
- Applicant profile validation.
- Rule-based eligibility evaluation.
- Recursive composite conditions using AND, OR and NOT.
- Three possible evaluation outcomes:
  - `ELIGIBLE`
  - `NOT_ELIGIBLE`
  - `NEEDS_REVIEW`
- Contextual, human-readable explanations for failed rules.
- Ordered, hierarchical audit logs containing rule names, outcomes, execution order and nesting depth.
- Policy version tracking.
- Policy linting to detect potentially invalid or redundant conditions.
- Strict validation of rule parameters.
- Registry-based rule creation, allowing additional rule types to be registered.
- Unit and integration testing with JUnit 5.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Core application |
| Maven Wrapper | Build and dependency management |
| Jackson | JSON deserialization |
| JUnit 5 | Unit and integration testing |

## Architecture

The application follows a modular architecture.

### 1. Model Layer

Represents applicant information and final eligibility decisions.

### 2. Rules Layer

Contains individual eligibility rules and composite rules.

**Individual rules:**
- IncomeBelowRule
- MinimumMarksRule
- AgeBetweenRule
- CategoryRule

**Composite rules:**
- AndRule
- OrRule
- NotRule

Composite rules can contain other composite rules, allowing nested eligibility conditions.

### 3. Configuration Layer

Loads and validates policy definitions from JSON files. It also performs policy linting to identify semantic issues such as contradictory or redundant conditions.

### 4. Factory Layer

Converts JSON rule configurations into executable rule objects using a registry-based factory. Rule creators can be registered without modifying the factory's core creation logic.

### 5. Engine Layer

Evaluates configured rules, collects execution traces and produces the final decision using a decision strategy.

### UML Class Diagrams

The following diagrams illustrate the main class relationships in the implemented architecture.

#### 1. Rules

This diagram shows the `Rule` abstraction, its four built-in leaf rules, composite rules, the `NamedRule` decorator and the custom `XorRule`.

```mermaid
classDiagram
    direction TB

    class Rule {
        <<interface>>
        +evaluate(Applicant) boolean
        +evaluateOutcome(Applicant) RuleOutcome
        +getRuleName() String
    }

    class IncomeBelowRule
    class MinimumMarksRule
    class AgeBetweenRule
    class CategoryRule

    class AndRule {
        -List~Rule~ rules
    }

    class OrRule {
        -List~Rule~ rules
    }

    class NotRule {
        -Rule rule
    }

    class NamedRule {
        -String name
        -Rule delegate
    }

    class XorRule {
        -List~Rule~ rules
    }

    Rule <|.. IncomeBelowRule
    Rule <|.. MinimumMarksRule
    Rule <|.. AgeBetweenRule
    Rule <|.. CategoryRule
    Rule <|.. AndRule
    Rule <|.. OrRule
    Rule <|.. NotRule
    Rule <|.. NamedRule
    Rule <|.. XorRule

    AndRule o-- "2..*" Rule : evaluates
    OrRule o-- "2..*" Rule : evaluates
    NotRule o-- "1" Rule : evaluates
    NamedRule o-- "1" Rule : decorates
    XorRule o-- "2..*" Rule : evaluates
```

#### 2. Policy and Evaluation Flow

This diagram shows how policy configuration moves through loading, validation, linting, rule construction and evaluation. It also shows the decision strategy used by the engine.

```mermaid
classDiagram
    direction TB

    class PolicyLoader
    class PolicyValidator
    class PolicyLinter
    class PolicyRuleBuilder
    class RuleFactory
    class RuleEngine
    class DecisionStrategy {
        <<interface>>
        +decide(...)
    }

    class SchemePolicy
    class RuleConfig
    class Applicant
    class EvaluationResult
    class AllMustPassStrategy

    PolicyLoader ..> SchemePolicy : loads
    PolicyValidator ..> SchemePolicy : validates
    PolicyLinter ..> SchemePolicy : lints

    PolicyRuleBuilder ..> SchemePolicy : reads
    PolicyRuleBuilder ..> RuleConfig : processes
    PolicyRuleBuilder --> RuleFactory : uses

    RuleFactory ..> RuleConfig : reads
    RuleFactory ..> Rule : creates

    RuleEngine ..> Applicant : evaluates
    RuleEngine ..> Rule : executes
    RuleEngine ..> DecisionStrategy : delegates decision to
    RuleEngine --> EvaluationResult : produces

    AllMustPassStrategy ..|> DecisionStrategy : implements
```

## Design Patterns

| Pattern | Application |
|---|---|
| Specification | Encapsulates individual eligibility conditions |
| Composite | Combines rules using AND, OR and NOT |
| Strategy | Separates final decision-making logic |
| Factory | Creates rule objects from configuration |
| Registry | Maps configuration rule types to rule creators |
| Decorator | Adds policy-level names to rules |

## Project Structure

```text
eligibility-decision-engine/
│
├── src/
│   ├── main/
│   │   ├── java/com/eligibility/
│   │   │   ├── config/
│   │   │   ├── engine/
│   │   │   ├── factory/
│   │   │   ├── model/
│   │   │   ├── rules/
│   │   │   └── Main.java
│   │   │
│   │   └── resources/
│   │       └── schemes/
│   │           ├── merit-scholarship.json
│   │           ├── relaxed-scholarship.json
│   │           └── lint-test.json        (deliberately invalid, demonstrates linting)
│   │
│   └── test/
│       └── java/com/eligibility/
|           ├── config/
│           ├── engine/
│           ├── factory/
│           ├── model/
│           └── rules
│   
│
├── pom.xml
├── mvnw
├── mvnw.cmd
├── DESIGN.md
└── README.md
```

## Supported Rule Types

The following built-in rule types can be configured through JSON.

| Rule Type | Parameters | Description |
|---|---|---|
| INCOME_BELOW | `limit` | Checks whether annual family income is below the specified limit |
| MINIMUM_MARKS | `minimum` | Checks whether academic percentage meets the minimum requirement |
| AGE_BETWEEN | `minimum`, `maximum` | Checks whether applicant age falls within the permitted range |
| CATEGORY | `allowed` | Checks whether applicant category belongs to the permitted categories |
| AND | `children` | Passes only when every child rule passes |
| OR | `children` | Passes when at least one child rule passes |
| NOT | `children` | Inverts the outcome of its child rule |

### Composite Rule Evaluation

Composite rules support nested configurations.

- **AND:** Evaluates all child rules and passes only when all children pass. Evaluating all children allows the audit log to retain their execution results.
- **OR:** Evaluates children until one passes. Once a successful child is found, remaining children are skipped.
- **NOT:** Inverts the outcome of its child rule. A review-required outcome is not treated as an ordinary pass or failure.

This allows complex eligibility conditions to be represented without hardcoding them into the application.

## Policy Validation and Linting

The project separates structural policy validation from semantic policy linting.

**Policy validation** checks whether the configuration is structurally valid, including registered rule types, required parameters and parameter types.

**Policy linting** identifies potentially problematic combinations of rules, including:

- Non-overlapping age ranges within an AND group.
- Non-overlapping allowed-category sets within an AND group.
- Duplicate sibling rules.
- Multiple income or minimum-marks conditions that may be redundant.
- Double negation, such as `NOT(NOT(...))`.

Findings are classified as:

- `ERROR`: A policy problem that prevents evaluation.
- `WARNING`: A potentially redundant or unnecessarily complex condition.

Unknown parameters are also rejected for built-in rule types, helping catch configuration mistakes such as misspelling `limit`.

## Example Policy Configuration

### 1. Basic Policy

The following JSON defines a sample merit scholarship policy:

```json
{
  "schemeName": "Merit Scholarship",
  "policyVersion": "1.0",
  "rules": [
    {
      "type": "INCOME_BELOW",
      "parameters": {
        "limit": 600000
      }
    },
    {
      "type": "MINIMUM_MARKS",
      "parameters": {
        "minimum": 75
      }
    },
    {
      "type": "AGE_BETWEEN",
      "parameters": {
        "minimum": 18,
        "maximum": 25
      }
    }
  ]
}
```

Each top-level rule must pass for the applicant to satisfy the policy.

### 2. Nested Composite Policy

The following example combines AND and OR conditions:

```json
{
  "schemeName": "Merit Scholarship",
  "policyVersion": "2.0",
  "rules": [
    {
      "type": "AND",
      "children": [
        {
          "type": "INCOME_BELOW",
          "parameters": {
            "limit": 600000
          }
        },
        {
          "type": "OR",
          "children": [
            {
              "type": "MINIMUM_MARKS",
              "parameters": {
                "minimum": 85
              }
            },
            {
              "type": "CATEGORY",
              "parameters": {
                "allowed": ["SC", "ST"]
              }
            }
          ]
        }
      ]
    }
  ]
}
```

This policy requires:

1. Annual family income to be below ₹6,00,000.
2. Either academic percentage to be at least 85%, or applicant category to be SC/ST.

### 3. Multiple Scholarship Schemes

The project includes two configurable schemes:

| Scheme | Policy Version | Eligibility Logic |
|---|---|---|
| Merit Scholarship | 1.0 | Income, minimum marks and age conditions |
| Merit Scholarship (Relaxed) | 2.0 | Income OR category, followed by minimum marks |

The relaxed scholarship demonstrates how different eligibility policies can be introduced through JSON configuration while reusing the same evaluation engine.

## Sample Output

For an applicant with:
- Annual family income: ₹8,00,000
- Academic percentage: 65%
- Age: 21

The engine produces contextual failure explanations:

```text
Policy linting passed. No findings.
================================
     ELIGIBILITY REPORT
================================
Scheme: Merit Scholarship
Policy Version: 1.0
Applicant: Rahul
Applicant ID: APP001
--------------------------------
AUDIT LOG
--------------------------------
[1] [FAIL] INCOME_BELOW
  Annual family income INR 800000 is not below the limit of INR 600000
[2] [FAIL] MINIMUM_MARKS
  Academic percentage 65.0% is below the required 75.0%
[3] [PASS] AGE_BETWEEN
  Condition satisfied: AGE_BETWEEN
--------------------------------
Final Decision: NOT_ELIGIBLE
Reasons:
- Annual family income INR 800000 is not below the limit of INR 600000
- Academic percentage 65.0% is below the required 75.0%
================================
```

Nested policies produce an indented audit tree. Running the relaxed scheme (`OR` of income and category, then minimum marks) for the same applicant:

```text
[1] [FAIL] OR
  None satisfied: Annual family income INR 800000 is not below the limit of INR 600000; Category GENERAL is not among the permitted categories: [ST, SC]
  [2] [FAIL] INCOME_BELOW
    Annual family income INR 800000 is not below the limit of INR 600000
  [3] [FAIL] CATEGORY
    Category GENERAL is not among the permitted categories: [ST, SC]
[4] [FAIL] MINIMUM_MARKS
  Academic percentage 65.0% is below the required 75.0%
```

The explanations include actual applicant values, making it easier to understand why an eligibility condition failed.

## Running the Project

### Prerequisites

- JDK 21
- Maven Wrapper (included in the repository)

### Run Tests

**Windows PowerShell:**

```powershell
.\mvnw.cmd clean test
```

**macOS / Linux:**

```bash
./mvnw clean test
```

### Run the Application

**Windows PowerShell:**

Run the default merit scholarship:

```powershell
.\mvnw.cmd exec:java "-Dexec.mainClass=com.eligibility.Main"
```

Run the relaxed scholarship:

```powershell
.\mvnw.cmd exec:java "-Dexec.mainClass=com.eligibility.Main" "-Dexec.args=schemes/relaxed-scholarship.json"
```

**macOS / Linux:**

Run the default merit scholarship:

```bash
./mvnw exec:java "-Dexec.mainClass=com.eligibility.Main"
```

Run the relaxed scholarship:

```bash
./mvnw exec:java "-Dexec.mainClass=com.eligibility.Main" "-Dexec.args=schemes/relaxed-scholarship.json"
```

The application uses the default merit scholarship when no scheme path is provided.

### Policy Lint Demo

`lint-test.json` contains contradictory age ranges and a duplicated income rule. Running it shows the linter stopping evaluation:

```bash
./mvnw exec:java "-Dexec.mainClass=com.eligibility.Main" "-Dexec.args=schemes/lint-test.json"
```

```text
--------------------------------
POLICY LINT RESULTS
--------------------------------
[WARNING] INCOME_BELOW
  Duplicate sibling rule detected.
[WARNING] INCOME_BELOW
  Multiple income limits exist in the same AND group; the strictest limit wins.
[ERROR] AGE_BETWEEN
  Age ranges do not overlap. No applicant can satisfy all age conditions.
--------------------------------
Policy contains errors. Eligibility evaluation stopped.
```

## Testing

The project includes unit and integration tests covering:

- Applicant and decision validation.
- Individual and composite rule evaluation.
- Three-state evaluation outcomes.
- JSON policy deserialization and validation.
- Rule factory and registry behaviour.
- Recursive rule construction.
- Decision strategy.
- Nested audit-log generation.
- OR short-circuit behaviour.
- Multiple scholarship scheme evaluation.
- Contextual failure explanations.
- Exact audit-log order and nesting depth for composite rules built through the factory.
- Policy linting and strict parameter validation.

Run the complete test suite using:

```powershell
.\mvnw.cmd clean test
```

## Future Improvements

- REST API for external integrations.
- Database-backed policy management.
- Policy administration interface.
- Additional configurable rule types.
- Policy change history and comparison.
- What-if evaluation mode.