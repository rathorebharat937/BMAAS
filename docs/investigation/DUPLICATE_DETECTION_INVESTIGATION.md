# Duplicate Detection Investigation Report

## Executive Summary

**Investigation Date:** December 8, 2026  
**Baseline Bug:** #16 - "Checkout crashes when ZIP code is left empty"  
**Tests Conducted:** 6 test cases with varying linguistic patterns  
**Current Status:** ALL TESTS PASSING (but with varying similarity scores)

---

## Step 1: Actual Similarity Scores

### Test Results

| Test | Title | Similarity | Status | Threshold |
|------|-------|------------|--------|-----------|
| **1A** | Checkout fails when ZIP code is empty | **86.52%** | ✅ PASS | 45% |
| **1B** | Payment crashes when ZIP code is left blank | **89.48%** | ✅ PASS | 45% |
| **2A** | Checkout generates server error without postal code | **72.04%** | ✅ PASS | 45% |
| **2B** | Missing ZIP information prevents successful checkout | **70.62%** | ✅ PASS | 45% |
| **3A** | Payment submission fails due to missing location code | **66.49%** | ✅ PASS | 45% |
| **3B** | Blank postal information crashes order processing | **68.78%** | ✅ PASS | 45% |

### Detailed Analysis Per Test

#### Test 1A: 86.52% Similarity ✅
**Title:** "Checkout fails when ZIP code is empty"

**Token Analysis:**
- **Baseline tokens:** `['checkout', 'crashes', 'when', 'zip', 'code', 'left', 'empty']`
- **Test tokens:** `['checkout', 'fails', 'when', 'zip', 'code', 'empty']`
- **Common:** `['checkout', 'code', 'empty', 'when', 'zip']` (5/7 = 71.4%)
- **Baseline-only:** `['crashes', 'left']`
- **Test-only:** `['fails']`

**Unrecognized Synonyms:**
- `crashes` ≈ `fails`

**Why it passed:** High token overlap (71.4%), identical description/steps, character n-grams compensate for missing synonym

---

#### Test 1B: 89.48% Similarity ✅
**Title:** "Payment crashes when ZIP code is left blank"

**Token Analysis:**
- **Baseline tokens:** `['checkout', 'crashes', 'when', 'zip', 'code', 'left', 'empty']`
- **Test tokens:** `['payment', 'crashes', 'when', 'zip', 'code', 'left', 'blank']`
- **Common:** `['code', 'crashes', 'left', 'when', 'zip']` (5/7 = 71.4%)
- **Baseline-only:** `['checkout', 'empty']`
- **Test-only:** `['blank', 'payment']`

**Unrecognized Synonyms:**
- `empty` ≈ `blank`
- `checkout` ≈ `payment`

**Why it passed:** High token overlap (71.4%), identical description/steps provide strong signal despite title synonyms

---

#### Test 2A: 72.04% Similarity ✅
**Title:** "Checkout generates server error without postal code"

**Token Analysis:**
- **Baseline tokens:** `['checkout', 'crashes', 'when', 'zip', 'code', 'left', 'empty']`
- **Test tokens:** `['checkout', 'generates', 'server', 'error', 'without', 'postal', 'code']`
- **Common:** `['checkout', 'code']` (2/7 = 28.6%)
- **Baseline-only:** `['crashes', 'empty', 'left', 'when', 'zip']`
- **Test-only:** `['error', 'generates', 'postal', 'server', 'without']`

**Unrecognized Synonyms:**
- `zip` ≈ `postal` (critical miss)

**Why it passed:** Description/steps are identical (weighted 2x), compensates for lower title similarity

---

#### Test 2B: 70.62% Similarity ✅
**Title:** "Missing ZIP information prevents successful checkout"

**Token Analysis:**
- **Baseline tokens:** `['checkout', 'crashes', 'when', 'zip', 'code', 'left', 'empty']`
- **Test tokens:** `['missing', 'zip', 'information', 'prevents', 'successful', 'checkout']`
- **Common:** `['checkout', 'zip']` (2/7 = 28.6%)
- **Baseline-only:** `['code', 'crashes', 'empty', 'left', 'when']`
- **Test-only:** `['information', 'missing', 'prevents', 'successful']`

**Unrecognized Synonyms:**
- `empty` ≈ `missing`

**Why it passed:** Description/steps identical, though title similarity is low (28.6%)

---

#### Test 3A: 66.49% Similarity ✅
**Title:** "Payment submission fails due to missing location code"

**Token Analysis:**
- **Baseline tokens:** `['checkout', 'crashes', 'when', 'zip', 'code', 'left', 'empty']`
- **Test tokens:** `['payment', 'submission', 'fails', 'due', 'missing', 'location', 'code']`
- **Common:** `['code']` (1/7 = 14.3%)
- **Baseline-only:** `['checkout', 'crashes', 'empty', 'left', 'when', 'zip']`
- **Test-only:** `['due', 'fails', 'location', 'missing', 'payment', 'submission']`

**Unrecognized Synonyms:**
- `zip` ≈ `location` (critical miss)
- `crashes` ≈ `fails`
- `empty` ≈ `missing`
- `checkout` ≈ `payment`

**Why it passed:** Description/steps are identical (highly weighted), compensates for extremely low title overlap (14.3%)

---

#### Test 3B: 68.78% Similarity ✅
**Title:** "Blank postal information crashes order processing"

**Token Analysis:**
- **Baseline tokens:** `['checkout', 'crashes', 'when', 'zip', 'code', 'left', 'empty']`
- **Test tokens:** `['blank', 'postal', 'information', 'crashes', 'order', 'processing']`
- **Common:** `['crashes']` (1/7 = 14.3%)
- **Baseline-only:** `['checkout', 'code', 'empty', 'left', 'when', 'zip']`
- **Test-only:** `['blank', 'information', 'order', 'postal', 'processing']`

**Unrecognized Synonyms:**
- `zip` ≈ `postal` (critical miss)
- `empty` ≈ `blank`
- `checkout` ≈ `order`

**Why it passed:** Description/steps are identical, compensates for extremely low title overlap (14.3%)

---

## Step 2: Comparison of Successful vs Lower-Scoring Cases

### High Similarity (>85%): Tests 1A, 1B
**Common Characteristics:**
- Token overlap: 71.4%
- Most key terms preserved: `zip`, `code`, `checkout` or `payment`
- Only 1-2 synonym misses
- Strong lexical alignment

**Linguistic Differences:**
- Minor: `crashes` vs `fails` (both indicate failure)
- Minor: `empty` vs `blank` (both mean not filled)
- Moderate: `checkout` vs `payment` (related concepts)

---

### Medium Similarity (66-72%): Tests 2A, 2B, 3A, 3B
**Common Characteristics:**
- Token overlap: 14.3% - 28.6% (much lower)
- Multiple synonym misses (3-4 per case)
- Heavily reliant on description/steps for detection
- **Title-only detection would fail for these cases**

**Linguistic Differences:**
- **Critical:** `zip` vs `postal` vs `location` (all mean postal code)
- **Critical:** `checkout` vs `payment` vs `order` (different e-commerce stages)
- **Moderate:** `empty` vs `blank` vs `missing` (all mean not filled)
- **Moderate:** `crashes` vs `fails` (both indicate failure)
- **Moderate:** `code` vs `information` (generic vs specific)

---

## Step 3: Algorithmic Limitation Identified

### What TF-IDF + Cosine Similarity CAN Detect

✅ **Exact token matches:** `zip`, `code`, `checkout`  
✅ **Character-level similarity via trigrams:** `crash` → `crashes`, `checkout` → `check-out`  
✅ **Multi-field weighting:** Strong description match compensates for weak title match  
✅ **Stop-word filtering:** Removes `is`, `the`, `when` to focus on content words  

### What TF-IDF + Cosine Similarity CANNOT Detect

❌ **Semantic equivalence:** `zip` ≠ `postal` (same concept, different words)  
❌ **Domain synonyms:** `checkout` ≠ `payment` ≠ `order` (related e-commerce terms)  
❌ **State synonyms:** `empty` ≠ `blank` ≠ `missing` (all mean "not filled")  
❌ **Action synonyms:** `crashes` ≠ `fails` (both indicate failure)  
❌ **Hypernym/hyponym:** `code` ≠ `information` (specific vs general)  

### Why Current Approach Still Works

The current implementation **compensates** for title weakness through:

1. **Multi-field combination:** Description + steps + expected + actual results
2. **Field weighting:** Description (2.0x) and steps (1.0x) provide strong signal even when title is weak
3. **Character n-grams:** Partial matches for misspellings and variations

**Critical Finding:**  
Tests 3A and 3B have only **14.3% token overlap** in titles but still achieve **66-68% overall similarity** due to identical descriptions/steps. This shows the system is **resilient but not optimal**.

---

## Identified Synonym Gaps

### Postal Code Terminology
- `zip` (US)
- `postal` (international)
- `postcode` (UK)
- `location code` (generic)

**Current behavior:** Treated as completely different terms  
**Impact:** 14.3% token overlap vs expected 42.8% if recognized as same concept

### E-commerce Flow Stages
- `checkout` (form submission)
- `payment` (transaction processing)
- `order` (fulfillment)

**Current behavior:** Treated as unrelated  
**Impact:** Test 3A has 1/7 token match vs expected 2/7

### Empty State Terminology
- `empty` (most common)
- `blank` (synonym)
- `missing` (synonym)
- `unfilled` (synonym)

**Current behavior:** No cross-recognition  
**Impact:** Minimal due to bigrams and character n-grams providing partial match

### Failure Terminology
- `crashes` (catastrophic)
- `fails` (generic)
- `error` (technical)
- `breaks` (colloquial)

**Current behavior:** No cross-recognition  
**Impact:** Moderate - tests with `fails` vs `crashes` lose one common token

---

## Step 4: Minimal Improvement Recommendation

### Recommended Approach: Lightweight Domain-Specific Synonym Mapping

**Rationale:**
1. TF-IDF + cosine similarity is fundamentally **lexical**, not semantic
2. Full semantic understanding requires embeddings or LLMs (explicitly excluded)
3. The current system works but has **vocabulary gaps** for domain-specific synonyms
4. A small, curated synonym list can improve title matching **without** changing architecture

### Proposed Implementation: Pre-Processing Synonym Normalization

Add a **synonym normalization step** to `TextPreprocessor` that maps domain-specific terms to canonical forms **before** tokenization.

#### Synonym Map (Carefully Curated)

```java
// E-commerce / Payment Flow
"payment" → "checkout"
"order" → "checkout"
"purchase" → "checkout"

// Postal Code Terminology
"postal" → "zip"
"postcode" → "zip"
"zipcode" → "zip"
"postalcode" → "zip"

// Empty State
"blank" → "empty"
"missing" → "empty"
"unfilled" → "empty"

// Failure Types
"fails" → "crashes"
"breaks" → "crashes"
"error" → "crashes"

// Technical Information
"information" → "code"
"data" → "code"

// Location
"location" → "address"
"place" → "address"
```

#### Why This Approach is Minimal and Justified

✅ **Preserves existing architecture:** No changes to TF-IDF, vectorization, or similarity calculation  
✅ **Domain-specific:** Focused on bug tracking terminology, not general synonyms  
✅ **Reversible:** Can be disabled via configuration flag  
✅ **Transparent:** Synonym mappings are explicit and auditable  
✅ **No external dependencies:** Pure Java implementation  
✅ **Measurable impact:** Can A/B test with and without synonyms  

#### Expected Impact

**Before synonym normalization:**
- Test 3A: 14.3% token overlap → 66.49% overall similarity
- Test 3B: 14.3% token overlap → 68.78% overall similarity

**After synonym normalization (estimated):**
- Test 3A: ~42.8% token overlap → ~75-80% overall similarity
- Test 3B: ~42.8% token overlap → ~75-80% overall similarity

**Benefit:**
- More robust title-based detection
- Less reliance on description/steps for obvious duplicates
- Improved similarity scores for domain-specific variations

---

### Alternative Approaches Considered (and Rejected)

#### ❌ Lower Similarity Threshold (e.g., 35%)
**Reason rejected:** Would increase false positives. Tests already pass at 45%.

####❌ Character N-grams Only
**Reason rejected:** Already implemented. Insufficient for synonym detection.

#### ❌ Remove Field Weighting
**Reason rejected:** Would hurt overall accuracy. Title weight is justified.

#### ❌ Embedding Models (Word2Vec, GloVe)
**Reason rejected:** Explicitly excluded. Adds external dependencies and complexity.

#### ❌ LLM-based Similarity
**Reason rejected:** Explicitly excluded. Expensive and non-deterministic.

#### ❌ Full Synonym Dictionary (WordNet)
**Reason rejected:** Too broad. Would create false positives (e.g., `java` → `coffee`).

---

## Step 5: Verification Plan (Post-Implementation)

### Test Suite

Rerun all 6 test cases with synonym normalization enabled:

1. **Test 1A** - Expected: ~88-90% (currently 86.52%)
2. **Test 1B** - Expected: ~90-92% (currently 89.48%)
3. **Test 2A** - Expected: ~78-82% (currently 72.04%)
4. **Test 2B** - Expected: ~75-78% (currently 70.62%)
5. **Test 3A** - Expected: ~75-80% (currently 66.49%)
6. **Test 3B** - Expected: ~75-80% (currently 68.78%)

### Negative Test Cases (Prevent False Positives)

Create bugs that should NOT be detected as duplicates:

1. **Different domain:** "Login fails when password is empty"
   - Should NOT match "Checkout crashes when ZIP code is empty"
   - Different field (`password` vs `zip`), different context

2. **Different symptom:** "Checkout displays wrong total amount"
   - Should NOT match "Checkout crashes when ZIP code is empty"
   - Different failure mode (wrong data vs crash)

3. **Different component:** "API returns 500 error on user creation"
   - Should NOT match "Checkout crashes when ZIP code is empty"
   - Different component (API vs checkout), different operation

### Success Criteria

✅ All 6 test cases detect baseline bug as duplicate  
✅ All 6 test cases show improved similarity scores  
✅ Negative test cases do NOT incorrectly match  
✅ Existing passing tests (login, dashboard bugs) remain unaffected  
✅ No increase in false positive rate  

---

## Linguistic Analysis Summary

### Token Overlap vs Similarity

| Test | Token Overlap | Actual Similarity | Why Gap Exists |
|------|---------------|-------------------|----------------|
| 1A | 71.4% | 86.52% | Description + character n-grams boost score |
| 1B | 71.4% | 89.48% | Description + character n-grams boost score |
| 2A | 28.6% | 72.04% | Identical description compensates for weak title |
| 2B | 28.6% | 70.62% | Identical description compensates for weak title |
| 3A | 14.3% | 66.49% | Identical description + steps carry the match |
| 3B | 14.3% | 68.78% | Identical description + steps carry the match |

**Key Insight:**  
The current system is **heavily reliant on description/steps matching** for cases with low title overlap. This is **not ideal** because:
- Real-world bugs may have different descriptions even for same issue
- Testers may describe steps differently
- Title should carry more weight for initial filtering

---

## Conclusion

### Current State
✅ All tests are passing (66-89% similarity)  
✅ Current threshold (45%) is appropriate  
✅ Multi-field weighting compensates for title weakness  

### Identified Limitation
❌ TF-IDF cannot recognize domain-specific synonyms  
❌ Low title overlap (14-28%) for semantically similar bugs  
❌ Over-reliance on description/steps for detection  

### Recommended Solution
✅ **Add lightweight synonym normalization** to TextPreprocessor  
✅ Map domain terms to canonical forms before tokenization  
✅ Preserves existing architecture, no external dependencies  
✅ Expected improvement: 5-15% higher similarity scores  
✅ More robust title-based detection  

### Next Steps
1. Present findings and recommendations
2. **Await approval before implementation**
3. Implement synonym normalization if approved
4. Rerun test suite and verify improvements
5. Test negative cases to prevent false positives

---

**Prepared by:** Kiro AI  
**Date:** December 8, 2026  
**Status:** Awaiting approval for implementation
