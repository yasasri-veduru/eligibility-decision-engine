
# Eligibility Decision Engine

A configurable Java-based eligibility evaluation system that determines whether an applicant qualifies for scholarships or government schemes using policy rules defined in JSON configuration files.

## Problem Statement

Eligibility criteria for scholarships and government schemes can change over time. Hardcoding these conditions into application logic makes policy updates difficult to maintain.

This project addresses that problem by separating eligibility policies from the evaluation engine.

Policy administrators can modify supported eligibility criteria through JSON configuration without changing the engine's evaluation logic.

## Key Features

- Configurable eligibility policies using JSON.
- Applicant profile validation.
- Rule-based eligibility evaluation.
- Support for composite conditions using AND, OR and NOT.
- Three possible evaluation outcomes:
  - ELIGIBLE
  - NOT_ELIGIBLE
  - NEEDS_REVIEW
- Human-readable explanations for evaluation results.
- Ordered audit logs containing executed rules, outcomes and timestamps.
- Policy version tracking.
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

Examples:
- IncomeBelowRule
- MinimumMarksRule
- AgeBetweenRule
- CategoryRule
- AndRule
- OrRule
- NotRule

### 3. Configuration Layer
Loads and validates policy definitions from JSON files.

### 4. Factory Layer
Converts JSON rule configurations into executable rule objects using a registry-based factory.

### 5. Engine Layer
Evaluates configured rules, collects execution traces and produces the final decision using a decision strategy.

## Design Patterns

The project uses the following design patterns:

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
│   │           └── merit-scholarship.json
│   │
│   └── test/
│       └── java/com/eligibility/
│
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## Example Policy Configuration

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

The engine loads this configuration and evaluates the applicant against the configured conditions.

## Sample Output

```text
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
[1] INCOME_BELOW
    Status: FAILED
    Message: Annual family income must be below INR600000

[2] MINIMUM_MARKS
    Status: FAILED
    Message: Academic percentage must be at least 75.0%

[3] AGE_BETWEEN
    Status: PASSED
    Message: Condition satisfied: AGE_BETWEEN

--------------------------------
Final Decision: NOT_ELIGIBLE
================================
```

## Running the Project

### Prerequisites

- JDK 21
- Windows PowerShell (commands below use the Maven Wrapper for Windows)

### Run Tests

```powershell
.\mvnw.cmd clean test
```

### Run the Application

```powershell
.\mvnw.cmd exec:java "-Dexec.mainClass=com.eligibility.Main"
```

## Testing

The project includes unit and integration tests covering:

- Applicant and decision validation.
- Individual and composite rule evaluation.
- Three-state evaluation outcomes.
- JSON policy loading and validation.
- Rule factory and registry behaviour.
- Decision strategy.
- Nested audit-log generation.
- Short-circuit evaluation.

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
