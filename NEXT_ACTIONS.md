# Immediate Actions - High-Value Files

Based on AST analysis, here are the concrete next steps.

## Summary

- **Files Present:** 11/12 (91.7%)
- **Function parity:** 123/142 matched (target 176) — 86.6%
- **Class/type parity:** 33/37 matched (target 46) — 89.2%
- **Combined symbol parity:** 156/179 matched (target 222) — 87.2%
- **Average inline-code cosine:** 0.23 (function body across 11 matched files)
- **Average documentation cosine:** 0.16 (doc text across 11 matched files)
- **Cheat-zeroed Files:** 1
- **Critical Issues:** 11 files with <0.60 function similarity
- **Needs Review:** 0 files with 0.60-0.84 function similarity
- **Excellent:** 0 files with >=0.85 function similarity

## Priority 1: Fix Incomplete High-Dependency Files

No incomplete high-dependency files detected.

## Priority 2: Port Missing High-Value Files

Critical missing files (>10 dependencies):

No missing high-value files detected.

## Detailed Work Items

Every matched file is listed below with function and type symbol parity.

### 1. error

- **Target:** `error.Error`
- **Similarity:** 0.32
- **Dependents:** 3
- **Priority Score:** 3095906.8
- **Functions:** 47/55 matched (target 58)
- **Missing functions:** `is`, `from`, `fmt`, `fmt`, `from`, `from`, `from`, `as_ref`
- **Types:** 3/4 matched (target 9)
- **Missing types:** `Target`
- **Lint issues:** 3

### 2. ptr

- **Target:** `ptr.Ptr`
- **Similarity:** 0.24
- **Dependents:** 2
- **Priority Score:** 2012407.6
- **Functions:** 19/19 matched (target 22)
- **Missing functions:** _none_
- **Types:** 4/5 matched (target 4)
- **Missing types:** `Target`

### 3. backtrace

- **Target:** `backtrace.Backtrace`
- **Similarity:** 0.41
- **Dependents:** 2
- **Priority Score:** 2012305.9
- **Functions:** 14/15 matched (target 38)
- **Missing functions:** `fmt`
- **Types:** 8/8 matched (target 13)
- **Missing types:** _none_

### 4. chain

- **Target:** `chain.Chain`
- **Similarity:** 0.34
- **Dependents:** 2
- **Priority Score:** 2010906.6
- **Functions:** 6/6 matched (target 8)
- **Missing functions:** _none_
- **Types:** 2/3 matched (target 4)
- **Missing types:** `Item`

### 5. fmt

- **Target:** `fmt.Fmt`
- **Similarity:** 0.12
- **Dependents:** 1
- **Priority Score:** 1030708.8
- **Functions:** 3/6 matched (target 3)
- **Missing functions:** `one_digit`, `two_digits`, `no_digits`
- **Types:** 1/1 matched
- **Missing types:** _none_
- **Tests:** 0/3 matched

### 6. context

- **Target:** `context.Context`
- **Similarity:** 0.19
- **Dependents:** 0
- **Priority Score:** 31708.1
- **Functions:** 12/14 matched (target 12)
- **Missing functions:** `ext_context`, `fmt`
- **Types:** 2/3 matched (target 2)
- **Missing types:** `Sealed`

### 7. wrapper

- **Target:** `wrapper.Wrapper`
- **Similarity:** 0.05
- **Dependents:** 0
- **Priority Score:** 31109.5
- **Functions:** 5/8 matched
- **Missing functions:** `fmt`, `fmt`, `fmt`
- **Types:** 3/3 matched
- **Missing types:** _none_

### 8. ensure

- **Target:** `ensure.Ensure`
- **Similarity:** 0.24
- **Dependents:** 0
- **Priority Score:** 10907.6
- **Functions:** 5/6 matched (target 9)
- **Missing functions:** `__dispatch_ensure`
- **Types:** 3/3 matched
- **Missing types:** _none_

### 9. nightly

- **Target:** `nightly.Nightly`
- **Similarity:** 0.41
- **Dependents:** 0
- **Priority Score:** 10805.9
- **Functions:** 6/7 matched
- **Missing functions:** `fmt`
- **Types:** 1/1 matched
- **Missing types:** _none_
- **Lint issues:** 2

### 10. kind

- **Target:** `kind.Kind`
- **Similarity:** 0.24
- **Dependents:** 0
- **Priority Score:** 1207.6
- **Functions:** 6/6 matched (target 7)
- **Missing functions:** _none_
- **Types:** 6/6 matched
- **Missing types:** _none_

### 11. macros

- **Target:** `macros.Macros [ZERO]`
- **Similarity:** 0.00
- **Dependents:** 0
- **Priority Score:** 10.0
- **Functions:** 0/0 matched (target 4)
- **Missing functions:** _none_
- **Types:** 0/0 matched
- **Missing types:** _none_

## Success Criteria

For each file to be considered "complete":
- **Similarity ≥ 0.85** (Excellent threshold)
- All public APIs ported
- All tests ported
- Documentation ported
- port-lint header present

## Reexport / Wiring Modules

These files match `reexport_modules` patterns in `.ast_distance_config.json`. They are filtered out of
normal priority and missing-file ladders because they are wiring
modules, not direct logic ports. Consult them for call-site routing;
do not treat them as the next implementation target by default.

### Missing

| Source | Expected target | Deps | Source path | Expected path |
|--------|-----------------|------|-------------|---------------|
| `lib` | `Lib` | 0 | `lib.rs` | `Lib.kt` |

