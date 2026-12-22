#!/usr/bin/env python3
"""
Detailed analysis of duplicate detection test cases.
Examines preprocessing, tokenization, and similarity scoring.
"""

import json
import os
import sys
import urllib.error
import urllib.request

# Configuration
API_BASE = "http://localhost:8080/api"
TOKEN_FILE = "/tmp/bmas_token.txt"
BASELINE_ID_FILE = "/tmp/baseline_bug_id.txt"

def _post_json(url, payload, token=None):
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = f"Bearer {token}"
    data = json.dumps(payload).encode("utf-8")
    req = urllib.request.Request(url, data=data, headers=headers, method="POST")
    try:
        with urllib.request.urlopen(req, timeout=15) as resp:
            return json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as e:
        body = e.read().decode("utf-8", errors="replace")
        try:
            parsed = json.loads(body)
            if isinstance(parsed, dict) and "success" in parsed:
                return parsed
            return {"success": False, "message": f"HTTP {e.code}: {parsed}"}
        except json.JSONDecodeError:
            return {"success": False, "message": f"HTTP {e.code}: {body or e.reason}"}
    except urllib.error.URLError as e:
        return {"success": False, "message": f"Request failed: {e.reason}"}

def get_token():
    env_token = os.environ.get("BMAS_TOKEN", "").strip()
    if env_token:
        return env_token
    if os.path.exists(TOKEN_FILE):
        with open(TOKEN_FILE) as f:
            token = f.read().strip()
        if token:
            return token
    username = os.environ.get("BMAS_USERNAME", "").strip()
    password = os.environ.get("BMAS_PASSWORD", "")
    if username and password:
        resp = _post_json(
            f"{API_BASE}/auth/login",
            {"usernameOrEmail": username, "password": password},
        )
        token = (resp.get("data") or {}).get("token") if resp.get("success") else None
        if token:
            return token
        raise RuntimeError(f"Login failed: {resp.get('message', 'Unknown error')}")
    raise RuntimeError(
        f"Missing auth token. Create {TOKEN_FILE}, or set BMAS_TOKEN, or set "
        "BMAS_USERNAME and BMAS_PASSWORD."
    )

def get_baseline_id(token=None):
    env_id = os.environ.get("BMAS_BASELINE_BUG_ID", "").strip()
    if env_id:
        return int(env_id)
    if os.path.exists(BASELINE_ID_FILE):
        with open(BASELINE_ID_FILE) as f:
            raw = f.read().strip()
        if raw:
            return int(raw)
    # Fall back to discovering the baseline bug by exact title match.
    resp = check_duplicates(baseline_title, baseline_desc, token=token)
    if resp.get("success"):
        for match in resp.get("data", {}).get("matches", []):
            if match.get("title", "").strip().lower() == baseline_title.strip().lower():
                return int(match["bugId"])
    raise RuntimeError(
        f"Missing baseline bug ID. Create {BASELINE_ID_FILE}, set "
        "BMAS_BASELINE_BUG_ID, or ensure the baseline bug exists."
    )

def check_duplicates(title, description, steps="", expected="", actual="", env="", token=None):
    if token is None:
        token = get_token()
    payload = {
        "title": title,
        "description": description,
        "stepsToReproduce": steps,
        "expectedResult": expected,
        "actualResult": actual,
        "environment": env
    }

    return _post_json(f"{API_BASE}/bugs/check-duplicates", payload, token=token)

def simple_preprocess(text):
    """Mimic TextPreprocessor.normalize() for analysis"""
    import re
    import unicodedata
    
    if not text:
        return ""
    
    # Lowercase
    text = text.lower()
    
    # Remove accents
    text = unicodedata.normalize('NFD', text)
    text = ''.join(c for c in text if unicodedata.category(c) != 'Mn')
    
    # Preserve technical patterns
    text = re.sub(r'[^a-z0-9\s/_.-]', ' ', text)
    
    # Collapse spaces
    text = re.sub(r'\s+', ' ', text).strip()
    
    return text

def tokenize(text):
    """Simple tokenization"""
    return simple_preprocess(text).split()

def remove_stop_words(tokens):
    """Remove common stop words"""
    stop_words = {
        "a", "an", "and", "are", "as", "at", "be", "by", "for", "from",
        "has", "he", "in", "is", "it", "its", "of", "on", "that", "the",
        "to", "was", "will", "with", "i", "me", "my", "myself", "we",
        "our", "ours", "ourselves", "you", "your", "yours", "yourself",
        "yourselves", "him", "his", "himself", "she", "her", "hers",
        "herself", "they", "them", "their", "theirs", "themselves"
    }
    return [t for t in tokens if t not in stop_words]

def analyze_text(text, label):
    """Analyze text preprocessing"""
    print(f"\n{label}:")
    print(f"  Original: {text}")
    
    normalized = simple_preprocess(text)
    print(f"  Normalized: {normalized}")
    
    tokens = tokenize(text)
    print(f"  Tokens: {tokens}")
    
    filtered = remove_stop_words(tokens)
    print(f"  After stop-word removal: {filtered}")
    
    # Bigrams
    bigrams = []
    for i in range(len(filtered) - 1):
        bigrams.append(f"{filtered[i]}_{filtered[i+1]}")
    print(f"  Bigrams: {bigrams[:10]}")  # Show first 10
    
    return filtered, bigrams

def compare_titles(baseline_title, test_title, test_name):
    """Compare baseline and test title tokens"""
    print(f"\n{'='*80}")
    print(f"TEST: {test_name}")
    print(f"{'='*80}")
    
    baseline_tokens, baseline_bigrams = analyze_text(baseline_title, "BASELINE TITLE")
    test_tokens, test_bigrams = analyze_text(test_title, f"TEST TITLE ({test_name})")
    
    # Find common and different tokens
    baseline_set = set(baseline_tokens)
    test_set = set(test_tokens)
    
    common = baseline_set & test_set
    baseline_only = baseline_set - test_set
    test_only = test_set - baseline_set
    
    print(f"\n  Token Analysis:")
    print(f"    Common tokens: {sorted(common)}")
    print(f"    Baseline-only tokens: {sorted(baseline_only)}")
    print(f"    Test-only tokens: {sorted(test_only)}")
    print(f"    Token overlap: {len(common)}/{max(len(baseline_set), len(test_set))} = {len(common)/max(len(baseline_set), len(test_set))*100:.1f}%")
    
    # Identify synonym pairs
    synonyms = []
    if 'zip' in baseline_only and 'postal' in test_only:
        synonyms.append(('zip', 'postal'))
    if 'zip' in baseline_only and 'location' in test_only:
        synonyms.append(('zip', 'location'))
    if 'crashes' in baseline_only and 'fails' in test_only:
        synonyms.append(('crashes', 'fails'))
    if 'empty' in baseline_only and 'blank' in test_only:
        synonyms.append(('empty', 'blank'))
    if 'empty' in baseline_only and 'missing' in test_only:
        synonyms.append(('empty', 'missing'))
    if 'checkout' in baseline_only and 'payment' in test_only:
        synonyms.append(('checkout', 'payment'))
    if 'checkout' in baseline_only and 'order' in test_only:
        synonyms.append(('checkout', 'order'))
    
    if synonyms:
        print(f"\n  Potential Synonyms (not recognized):")
        for baseline_term, test_term in synonyms:
            print(f"    - '{baseline_term}' (baseline) ≈ '{test_term}' (test)")

# Test cases
baseline_title = "Checkout crashes when ZIP code is left empty"
baseline_desc = "Submitting the checkout form without entering a ZIP code causes an internal server error instead of displaying a validation message"

test_cases = [
    ("1A", "Checkout fails when ZIP code is empty", baseline_desc),
    ("1B", "Payment crashes when ZIP code is left blank", baseline_desc),
    ("2A", "Checkout generates server error without postal code", baseline_desc),
    ("2B", "Missing ZIP information prevents successful checkout", baseline_desc),
    ("3A", "Payment submission fails due to missing location code", baseline_desc),
    ("3B", "Blank postal information crashes order processing", baseline_desc),
]

# Get token and baseline ID
try:
    auth_token = get_token()
    baseline_id = get_baseline_id(token=auth_token)
except (RuntimeError, ValueError) as exc:
    print(f"Error: {exc}", file=sys.stderr)
    sys.exit(1)

print(f"\nBaseline Bug ID: {baseline_id}")
print(f"Baseline Title: {baseline_title}")
print(f"Threshold: 45%")

# Analyze each test case
results = []
for test_name, test_title, test_desc in test_cases:
    compare_titles(baseline_title, test_title, test_name)
    
    # Get actual similarity score
    response = check_duplicates(test_title, test_desc, token=auth_token)
    
    if response['success']:
        data = response['data']
        matches = data.get('matches', [])
        
        # Find baseline in matches
        baseline_match = None
        for match in matches:
            if match['bugId'] == baseline_id:
                baseline_match = match
                break
        
        if baseline_match:
            similarity = baseline_match['similarityScore'] * 100
            status = "PASS" if similarity >= 45 else "FAIL"
            print(f"\n  Result: {status}")
            print(f"    Similarity to baseline: {similarity:.2f}%")
            print(f"    Rank: #{matches.index(baseline_match) + 1} of {len(matches)}")
        else:
            print(f"\n  Result: FAIL")
            print(f"    Baseline not found in matches")
            if matches:
                print(f"    Top match: Bug #{matches[0]['bugId']} ({matches[0]['similarityScore']*100:.2f}%)")
            similarity = 0
            status = "FAIL"
        
        results.append((test_name, test_title, similarity, status))
    else:
        print(f"\n  Result: ERROR - {response.get('message', 'Unknown error')}")
        results.append((test_name, test_title, 0, "ERROR"))

# Summary
print(f"\n{'='*80}")
print("SUMMARY")
print(f"{'='*80}")
print(f"\n{'Test':<6} {'Status':<8} {'Similarity':<12} {'Title'}")
print("-" * 80)
for test_name, test_title, similarity, status in results:
    print(f"{test_name:<6} {status:<8} {similarity:>6.2f}%      {test_title[:45]}")

print(f"\n{'='*80}")
print("KEY FINDINGS")
print(f"{'='*80}")

# Analyze which tests failed and why
failed_tests = [(name, title, sim) for name, title, sim, status in results if status == "FAIL"]
if failed_tests:
    print("\nFailed Tests:")
    for name, title, sim in failed_tests:
        print(f"  {name}: {title}")
        print(f"       Similarity: {sim:.2f}% (threshold: 45%)")
else:
    print("\nAll tests passed! ✓")
    print("\nHowever, let's analyze the vocabulary gaps:")
    
    # Identify common synonym patterns
    print("\nSynonym pairs that TF-IDF cannot detect:")
    print("  - 'zip' vs 'postal' (both mean postal code)")
    print("  - 'zip' vs 'location' (location code = zip code)")
    print("  - 'crashes' vs 'fails' (both indicate failure)")
    print("  - 'empty' vs 'blank' vs 'missing' (all mean not filled)")
    print("  - 'checkout' vs 'payment' vs 'order' (different stages of same flow)")
    
    # Check similarity scores
    low_scores = [(name, title, sim) for name, title, sim, status in results if 45 <= sim < 75]
    if low_scores:
        print(f"\nTests with lower similarity (45-75%):")
        for name, title, sim in low_scores:
            print(f"  {name}: {sim:.2f}% - {title[:50]}")
        print("\nThese still pass but rely heavily on description/steps similarity.")
        print("Title-only detection would likely fail for these cases.")
