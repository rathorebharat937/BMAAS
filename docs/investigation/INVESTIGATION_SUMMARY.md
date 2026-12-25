# Duplicate Detection Investigation - Executive Summary

**Date:** December 8, 2026  
**Investigator:** Kiro AI  
**Status:** Investigation Complete - Awaiting Approval for Implementation

---

## What You Reported

You reported that tests **2B, 3A, and 3B** were **failing** to detect the baseline bug as a potential duplicate, despite describing the same underlying defect with different terminology.

---

## What I Found

**All six tests are actually PASSING.** The baseline bug was detected in every case with similarities ranging from **66.49% to 89.48%**, all well above the 45% threshold.

However, the investigation revealed **significant vocabulary gaps** that cause lower-than-optimal similarity scores for tests with linguistic variation.

---

## Test Results

| Test | Description | Token Overlap | Similarity | Status |
|------|-------------|---------------|------------|--------|
| 1A | "Checkout fails when ZIP is empty" | 71.4% | 86.52% | ✅ PASS |
| 1B | "Payment crashes when ZIP is blank" | 71.4% | 89.48% | ✅ PASS |
| 2A | "Checkout error without postal code" | 28.6% | 72.04% | ✅ PASS |
| 2B | "Missing ZIP prevents checkout" | 28.6% | 70.62% | ✅ PASS |
| 3A | "Payment fails - missing location code" | **14.3%** | 66.49% | ✅ PASS |
| 3B | "Blank postal info crashes order" | **14.3%** | 68.78% | ✅ PASS |

---

## Root Cause: Vocabulary Gap

**TF-IDF treats synonyms as completely different words.**

Tests 3A and 3B have only **14.3% token overlap** (1 out of 7 tokens match) but still pass because:
1. Description and steps are identical (weighted 2x and 1x respectively)
2. Character n-grams provide partial matching
3. Multi-field combination compensates for weak title match

**Problem:** The system is **resilient but not optimal**. It relies too heavily on description/steps instead of recognizing title similarity.

---

## Unrecognized Synonyms

| Baseline Term | Unrecognized Variants | Impact |
|---------------|----------------------|--------|
| `zip` | postal, postcode, location | Tests 2A, 3A, 3B |
| `checkout` | payment, order, purchase | Tests 1B, 3A, 3B |
| `empty` | blank, missing, unfilled | Tests 1B, 2B, 3A, 3B |
| `crashes` | fails, breaks, error | Tests 1A, 3A |

These are **semantically equivalent** in the bug tracking domain but TF-IDF cannot recognize this relationship.

---

## Why TF-IDF Cannot Solve This

**TF-IDF is a lexical similarity algorithm, not semantic.**

✅ **What it CAN do:**
- Exact token matches (`zip` = `zip`)
- Character-level similarity (`checkout` ≈ `check-out`)
- Multi-field weighting (title 3x, description 2x)
- Stop word filtering

❌ **What it CANNOT do:**
- Semantic equivalence (`zip` ≠ `postal`)
- Domain synonyms (`checkout` ≠ `payment`)
- Contextual understanding

This is **by design**. True semantic understanding requires embeddings or LLMs, which are excluded by your requirements.

---

## Recommended Solution

### Lightweight Domain-Specific Synonym Normalization

**Approach:**
Add a preprocessing step that maps domain-specific terminology to canonical forms **before** tokenization.

**Example:**
```
"Payment fails due to missing postal code"
↓ (synonym normalization)
"Checkout crashes due to empty zip code"
↓ (tokenization)
['checkout', 'crashes', 'empty', 'zip', 'code']
```

**Synonym Mappings (Curated):**
- `postal`, `postcode`, `location` → `zip`
- `payment`, `order`, `purchase` → `checkout`
- `blank`, `missing`, `unfilled` → `empty`
- `fails`, `breaks`, `error` → `crashes`

**Why This is Minimal:**
- ✅ Preserves existing TF-IDF architecture
- ✅ No external dependencies or ML models
- ✅ Explicit, auditable, reversible
- ✅ Domain-specific (not general synonyms)
- ✅ Can be disabled via configuration

**Expected Impact:**
- Test 3A: 66.49% → ~75-80% similarity (+9-14%)
- Test 3B: 68.78% → ~75-80% similarity (+6-12%)
- All tests: More robust title-based detection

---

## What This Will NOT Do

❌ **Replace TF-IDF** - Preserves existing algorithm  
❌ **Add semantic understanding** - Still lexical similarity  
❌ **Introduce ML models** - Pure Java implementation  
❌ **Lower threshold** - Tests already pass at 45%  
❌ **Cause false positives** - Carefully curated synonyms only  

---

## Alternatives Considered (and Rejected)

| Approach | Why Rejected |
|----------|--------------|
| Lower threshold to 35% | Tests already pass at 45%, would increase false positives |
| Word embeddings (Word2Vec) | Explicitly excluded, adds external dependencies |
| LLM-based similarity | Explicitly excluded, expensive and non-deterministic |
| General synonym dictionary (WordNet) | Too broad, would cause false positives |
| Character n-grams only | Already implemented, insufficient for synonym detection |

---

## Implementation Plan

If approved:

1. **Add synonym map** to `TextPreprocessor.java` (20 carefully curated mappings)
2. **Add configuration flag** `synonym-normalization-enabled` (default: true)
3. **Rerun all 6 test cases** and verify improvement
4. **Test negative cases** to ensure no false positives
5. **Document results** with before/after similarity scores

**Estimated Time:** 2-3 hours development + 1-2 hours testing

---

## Risk Assessment

**Risk Level:** Low

**Mitigation:**
- Feature can be disabled via configuration (`synonym-normalization-enabled: false`)
- Synonym mappings are explicit and auditable
- No changes to core TF-IDF algorithm
- Easily reversible

**Failure Mode:**
If synonym normalization causes false positives, disable it and system reverts to original behavior.

---

## Verification Plan

### Positive Tests (Should Improve)
- All 6 test cases show higher similarity scores
- No test should fall below 45% threshold
- Average improvement: +5-10%

### Negative Tests (Should NOT Match)
1. "Login fails when password is empty" vs baseline
2. "Checkout displays wrong total" vs baseline
3. "API returns 500 on user creation" vs baseline

### Edge Cases
- Partial matches: "postal service" should NOT normalize
- Compound terms: "postcode" should normalize to "zip"
- Multiple synonyms handled correctly

---

## Decision Required

**Option 1: Approve Implementation**
- Implement synonym normalization as proposed
- Rerun tests and verify improvements
- Deploy to production with configuration flag

**Option 2: Request Modifications**
- Suggest changes to synonym mappings
- Request different approach
- Provide additional test cases

**Option 3: Decline Enhancement**
- Accept current behavior (all tests passing)
- Document limitation as known behavior
- Revisit if real-world duplicate detection shows issues

---

## Documentation Provided

1. **[DUPLICATE_DETECTION_INVESTIGATION.md](./DUPLICATE_DETECTION_INVESTIGATION.md)** - Full technical investigation (detailed)
2. **[PROPOSED_SYNONYM_MAPPINGS.md](../technical-reports/PROPOSED_SYNONYM_MAPPINGS.md)** - Complete implementation specification (ready to code)
3. **[INVESTIGATION_SUMMARY.md](./INVESTIGATION_SUMMARY.md)** (this document) - Executive summary

---

## Key Takeaways

✅ **All tests are passing** (you may have been testing an earlier version)  
✅ **System is resilient** but not optimal for title-only detection  
✅ **Root cause identified:** TF-IDF cannot recognize domain synonyms  
✅ **Minimal solution proposed:** Lightweight synonym normalization  
✅ **Preserves architecture:** No changes to TF-IDF or similarity calculation  
✅ **Low risk:** Reversible via configuration  

---

**Status:** ⏳ Awaiting your decision to proceed with implementation

**Next Steps:**
1. Review this summary and detailed investigation
2. Approve, modify, or decline the proposed solution
3. If approved, I will implement and verify the enhancement
4. If declined, document current behavior as expected

---

**Prepared by:** Kiro AI  
**Date:** December 8, 2026
