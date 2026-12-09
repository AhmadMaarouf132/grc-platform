# Release 1 scope

Status: draft, 2026-12-09. Owner: Ahmad.

Release 1 is the first installable version for one bank or finance company, on its own servers.
It covers the risk side of the reference RFP plus the platform basics every later module needs.

## In scope

### Platform basics
| ID | Capability | RFP reference |
| --- | --- | --- |
| P1 | Arabic and English UI, full RTL, switch language at any time without losing work | Usability and language; ع.1–2 |
| P2 | Bilingual data fields (name_ar / name_en) on every configurable object | ع.1 |
| P3 | Login through Keycloak: password policy (length, complexity, expiry, history), lockout, idle timeout, MFA, single session per user | أ.1–15, ب.1–6 |
| P4 | SSO through SAML 2.0, OIDC and LDAP/Active Directory | ش.1, ش.3, ق.1 |
| P5 | Role-based access by group, with separate read / create / update / delete rights per object and by line of defence | ت.1–3, ذ |
| P6 | Organisation structure: business units (tree), processes, products, strategic objectives | Risk register |
| P7 | Tamper-evident audit log of all changes, logins and reads of critical data; view, filter, print, export; 12-month retention; syslog forward to SIEM | ح.1–13 |
| P8 | Four-eyes approval (maker / checker) on critical changes | ج.1 |
| P9 | Email notifications for due dates and assignments (client SMTP) | Workflows and notifications |
| P10 | Import / export CSV, XLSX, JSON for core objects | ش.4 |
| P11 | Offline licence file that switches modules on and off; no calls home | Modular design; س.1 |

### Risk module
| ID | Capability |
| --- | --- |
| R1 | Single risk register: risk, category (configurable taxonomy tree), owner unit(s), process, product, objective links, status |
| R2 | Configurable assessment matrices: dimensions (impact, likelihood, asset type), scales, scores and rating bands, all set by admins without code |
| R3 | Inherent and residual rating per risk, with history |
| R4 | Controls library and many-to-many risk–control mapping; control design and operating effectiveness ratings |
| R5 | RCSA campaigns: templates, scheduling, assignment to unit managers, submission and review |
| R6 | Heat map and risk/control matrix views |
| R7 | Action plans and recommendations: owner, due date, status, reminders for overdue items |
| R8 | Incident and loss portal for all staff: simple form, routing to Risk or Compliance, re-route and share between the two, root cause, impact, recovery actions, convert incident to loss record |
| R9 | Risk appetite statements (record, approve, version) linked to risks |
| R10 | Dashboards: risk profile by unit, ratings, open actions, incidents and losses |

## Out of scope for release 1 (planned later)
- Release 2: KRIs/KCIs with API feeds and thresholds; obligation library (central bank, NCA) and obligation–risk–control mapping; compliance testing and evidence; BPMN workflows (Flowable); control-gap measurement.
- Release 3+: Monte Carlo and scenario analysis, "what-if", AI assistant, regulation import and impact analysis, ERP/DMS adapters, Oracle and SQL Server certification, hosted option.

## Quality bar
- Every API covered by automated tests; build fails under agreed coverage.
- SAST, dependency and container scans plus SBOM on every build.
- OWASP ASVS level 2 checklist tracked from the start.
- Arabic UI reviewed screen by screen before release.

## Open points
- A GRC / operational-risk expert should review R1–R10 defaults (taxonomy, matrices, RCSA template) before beta.
