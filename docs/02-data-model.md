# Shared data model

Status: draft, 2026-12-09.

One model serves Risk and Compliance, so a risk, control, event or indicator exists once and every module links to it.
Release 1 builds the objects marked R1; the rest are reserved so later modules plug in without migrations of existing data.

## Rules for every table
- `id` UUID primary key; `tenant_id` UUID on every business table (one tenant per on-prem install today, shared SaaS possible later).
- Audit columns: `created_at`, `created_by`, `updated_at`, `updated_by`, `version` (optimistic locking).
- Bilingual text: `name_ar`, `name_en`, `description_ar`, `description_en`.
- Soft delete (`deleted_at`) for business records; hard deletes only by retention jobs.
- Portable types only (no JSONB, arrays or DB-specific features in core tables) so Oracle and SQL Server can be supported. Flexible attributes use the `custom_field` tables.
- Every change also writes an `audit_event` row (see below).

## Core diagram

```mermaid
erDiagram
    BUSINESS_UNIT ||--o{ BUSINESS_UNIT : parent
    BUSINESS_UNIT ||--o{ RISK_UNIT : ""
    RISK ||--o{ RISK_UNIT : ""
    RISK ||--o{ RISK_CONTROL : ""
    CONTROL ||--o{ RISK_CONTROL : ""
    RISK }o--|| RISK_CATEGORY : "classified as"
    RISK_CATEGORY ||--o{ RISK_CATEGORY : parent
    RISK ||--o{ RISK_OBJECTIVE : ""
    OBJECTIVE ||--o{ RISK_OBJECTIVE : ""
    RISK ||--o{ RISK_PROCESS : ""
    PROCESS ||--o{ RISK_PROCESS : ""
    RISK ||--o{ RISK_PRODUCT : ""
    PRODUCT ||--o{ RISK_PRODUCT : ""
    RISK ||--o{ ASSESSMENT : "rated by"
    ASSESSMENT }o--|| MATRIX : "uses"
    MATRIX ||--o{ MATRIX_DIMENSION : ""
    MATRIX_DIMENSION ||--o{ SCALE_LEVEL : ""
    MATRIX ||--o{ RATING_BAND : ""
    ASSESSMENT ||--o{ ASSESSMENT_SCORE : ""
    RCSA_CAMPAIGN ||--o{ RCSA_RESPONSE : ""
    RCSA_RESPONSE }o--|| BUSINESS_UNIT : "answered by"
    RCSA_RESPONSE ||--o{ ASSESSMENT : "produces"
    CONTROL ||--o{ CONTROL_TEST : "tested by"
    EVENT ||--o{ EVENT_RISK : ""
    RISK ||--o{ EVENT_RISK : ""
    EVENT ||--o| LOSS : "becomes"
    ACTION ||--o{ ACTION_LINK : ""
    APPETITE_STATEMENT ||--o{ APPETITE_LINK : ""
    OBLIGATION ||--o{ OBLIGATION_CONTROL : "release 2"
    CONTROL ||--o{ OBLIGATION_CONTROL : ""
    INDICATOR ||--o{ INDICATOR_VALUE : "release 2"
```

## Tables

### Organisation (R1)
| Table | Key columns |
| --- | --- |
| business_unit | parent_id, code, names, head_user_id, defence_line (1/2/3), gap_tolerance |
| process | code, names, owner_unit_id |
| product | code, names, owner_unit_id |
| objective | code, names, period, status |
| app_user | keycloak_subject, username, display names, email, unit_id, status (mirrors Keycloak; Keycloak holds credentials) |

### Risk register (R1)
| Table | Key columns |
| --- | --- |
| risk_category | parent_id, code, names, level (taxonomy tree, client-defined) |
| risk | code, names, descriptions, category_id, owner_user_id, status, cause, consequence, inherent_rating_id, residual_rating_id, source (risk/compliance), is_enterprise, parent_risk_id (enterprise ↔ unit risk) |
| risk_unit / risk_process / risk_product / risk_objective | risk_id + linked id (many-to-many) |

### Assessment configuration (R1, all admin-configurable)
| Table | Key columns |
| --- | --- |
| matrix | code, names, method (multiply / max / weighted), active_from |
| matrix_dimension | matrix_id, code (impact, likelihood, asset_type, financial…), names, weight |
| scale_level | dimension_id, value, names, criteria text, min/max amount for financial scales |
| rating_band | matrix_id, min_score, max_score, names, colour, required_action |

### Assessments and RCSA (R1)
| Table | Key columns |
| --- | --- |
| assessment | risk_id, matrix_id, kind (inherent/residual), score, rating_band_id, assessed_by, assessed_at, status (draft/submitted/approved), campaign_response_id |
| assessment_score | assessment_id, dimension_id, scale_level_id, comment |
| rcsa_template | names, matrix_id, question set |
| rcsa_campaign | template_id, period, start, due, status |
| rcsa_response | campaign_id, unit_id, assignee_id, status, submitted_at, reviewed_by |

### Controls (R1)
| Table | Key columns |
| --- | --- |
| control | code, names, owner_unit_id, owner_user_id, type (preventive/detective/corrective), nature (manual/automated), frequency, is_mandatory, design_rating, operating_rating, target_rating |
| risk_control | risk_id, control_id, mitigation_weight |
| control_test | control_id, kind (self/independent), period, result, tester_id, evidence refs (release 2 for full testing) |

### Events, losses, actions (R1)
| Table | Key columns |
| --- | --- |
| event | ref_no, names/description, reported_by, reported_at, occurred_at, discovered_at, unit_id, owning_dept (risk/compliance/shared), status, root_cause, impact, basel_event_type |
| event_risk | event_id, risk_id |
| event_routing | event_id, from_dept, to_dept, reason, at, by (re-route and share history) |
| loss | event_id, gross_amount, currency, recoveries, net_amount, gl_reference, booked_at |
| action | kind (action plan / recommendation / recovery), names, owner_user_id, due_date, status, closed_at |
| action_link | action_id, object_type, object_id (risk, control, event, test) |
| appetite_statement | names, metric, limit_value, approved_by, version, status |
| appetite_link | statement_id, object_type, object_id |

### Platform (R1)
| Table | Key columns |
| --- | --- |
| audit_event | seq (monotonic), at, user_id, session_id, source_ip, event_type, object_type, object_id, outcome, before/after (text), prev_hash, hash (SHA-256 chain) |
| approval_request | object_type, object_id, change payload, maker_id, checker_id, status |
| custom_field / custom_value | client-defined extra fields per object type |
| attachment | object_type, object_id, storage key, sha256, size, mime |
| notification | user_id, channel, template, payload, sent_at, status |
| licence | module, valid_until, signature (offline, verified locally) |

### Reserved for release 2
`obligation`, `regulation`, `regulation_version`, `obligation_risk`, `obligation_control`, `compliance_task`, `indicator`, `indicator_threshold`, `indicator_value`, `evidence`.

## Open points
- Confirm default taxonomy (Basel II event types as the starting tree) with a GRC expert.
- Control-gap formula (target vs actual ratings, per-unit tolerance) is defined in release 2 but uses the `target_rating` and `gap_tolerance` columns above.
