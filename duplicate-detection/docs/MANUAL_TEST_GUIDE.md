# Manual Testing Guide - Duplicate Bug Detection

## Prerequisites

Ensure both services are running:
```bash
# Check backend (should show Spring Boot app)
curl http://localhost:8080/api/projects

# Check frontend (should show HTML)
curl http://localhost:5173
```

## Test Account
- **Username:** bharat200
- **Password:** Bharat2004

---

## Test Case 1: Duplicate Detection with Similar Bug

### Steps

1. **Login to BMAS**
   - Navigate to http://localhost:5173
   - Login with bharat200 / Bharat2004

2. **Navigate to Bug Creation Form**
   - From dashboard or projects page, go to "Core Platform" project
   - Click "Report Bug" or navigate to bug creation form

3. **Fill in a bug report similar to existing Bug #9**
   - **Title:** `Login submit button causes application to crash`
   - **Description:** `When I click the submit button on login page, the app crashes`
   - **Steps to Reproduce:** 
     ```
     1. Go to login page
     2. Enter username and password
     3. Click submit button
     ```
   - **Expected Result:** `Should login successfully`
   - **Actual Result:** `Application crashes with error`
   - **Environment:** `Chrome 120`
   - **Module:** Select any module
   - **Severity:** HIGH
   - **Priority:** HIGH

4. **Submit the form**
   - Click "Submit Bug Report"
   - You should see "Checking for duplicates..." loading state

### Expected Result

**A modal should appear with:**
- Header: "⚠️ Potential Duplicate Bugs Detected"
- Subheader: "Found 1 similar bug already reported (Threshold: 45%)"
- **Your Bug Report** section showing what you just entered
- **Similar Existing Bugs** section showing:
  - Bug #9: "Login page crashes when clicking submit button"
  - Similarity badge: "60% Similar" or similar
  - Status: ASSIGNED
  - Severity/Priority: HIGH/HIGH
  - Project: Core Platform / Auth & Session Engine
  - Assigned to: Aarav Sharma
  - "View →" button to open bug in new tab

**Two buttons at bottom:**
- "Cancel Submission" - Returns to form without creating bug
- "Submit Anyway" - Creates the bug despite similarity

### Pass Criteria
✅ Modal appears with duplicate warning  
✅ Shows Bug #9 as a potential duplicate  
✅ Similarity score displayed  
✅ All bug details visible (project, module, developer)  
✅ Both buttons work correctly  

---

## Test Case 2: No Duplicates Found

### Steps

1. **Create a completely different bug report**
   - **Title:** `User profile image upload fails with 413 error`
   - **Description:** `When uploading profile pictures larger than 5MB, server returns 413 Payload Too Large`
   - **Module:** Any module
   - **Severity:** MEDIUM
   - **Priority:** LOW

2. **Submit the form**
   - Click "Submit Bug Report"
   - You should see "Checking for duplicates..." briefly

### Expected Result

**No duplicate modal should appear**
- Form proceeds directly to bug creation
- Bug is created successfully
- Assignment result modal is shown (normal flow)
- New bug appears in bug list

### Pass Criteria
✅ No duplicate modal shown  
✅ Bug created immediately  
✅ Assignment modal shown with developer assignment  

---

## Test Case 3: Empty Description Handling

### Steps

1. **Create a bug with minimal information**
   - **Title:** `Payment gateway timeout issue`
   - **Description:** *(leave empty)*
   - **Steps to Reproduce:** *(leave empty)*
   - **Expected Result:** *(leave empty)*
   - **Actual Result:** *(leave empty)*
   - **Environment:** *(leave empty)*
   - **Module:** Select any module
   - **Severity:** MEDIUM
   - **Priority:** MEDIUM

2. **Submit the form**
   - Click "Submit Bug Report"

### Expected Result

**Should NOT show validation error**
- Duplicate check should run successfully
- Either shows duplicate modal or proceeds to creation
- No error message like "Description is required"

### Pass Criteria
✅ No validation error on empty description  
✅ Duplicate check completes successfully  
✅ Bug creation flow continues normally  

---

## Test Case 4: Multiple Similar Bugs

### Steps

1. **Create a dashboard-related bug**
   - **Title:** `Analytics dashboard widgets not loading data`
   - **Description:** `The dashboard charts are empty and show no information`
   - **Module:** Any module
   - **Severity:** MEDIUM
   - **Priority:** HIGH

2. **Submit the form**

### Expected Result

**Modal shows 2 similar bugs:**
1. Bug #11: "Analytics dashboard widgets not showing data" (highest similarity)
2. Bug #10: "Dashboard charts not displaying data correctly" (lower similarity)

Both bugs displayed in order of similarity (highest first).

### Pass Criteria
✅ Modal shows 2 matches  
✅ Matches are ranked by similarity score  
✅ All details visible for both bugs  

---

## Test Case 5: Reject Duplicates Flow

### Steps

1. Trigger duplicate detection (use Test Case 1 bug)
2. Modal appears with Bug #9 shown
3. Click **"Cancel Submission"** button

### Expected Result

- Modal closes
- Returns to bug form
- Bug is NOT created
- Form data is still filled in
- User can review the existing bug or modify their report

### Pass Criteria
✅ Modal closes on cancel  
✅ No bug created  
✅ Form data preserved  
✅ Can navigate to existing bug using "View →" button  

---

## Test Case 6: Accept Duplicate Warning and Submit Anyway

### Steps

1. Trigger duplicate detection (use Test Case 1 bug)
2. Modal appears with Bug #9 shown
3. Click **"Submit Anyway"** button

### Expected Result

- Modal closes
- Bug IS created despite similarity
- Assignment modal appears (normal flow)
- New bug is assigned to a developer
- Both bugs now exist in system (original + new one)

### Pass Criteria
✅ Bug created after clicking "Submit Anyway"  
✅ Assignment modal shown  
✅ Bug appears in bug list  
✅ No errors during creation  

---

## Test Case 7: Network Error Handling

### Steps

1. **Stop the backend temporarily**
   ```bash
   # Find backend process
   ps aux | grep "spring-boot:run" | grep -v grep
   # Kill it
   kill -9 <PID>
   ```

2. **Try to create a bug in the frontend**
   - Fill in any bug report
   - Click "Submit Bug Report"

### Expected Result

**Error message appears in the form:**
```
"Failed to check for duplicate bugs. Please check your connection 
and try again, or contact support if the problem persists."
```

**Bug should NOT be created silently**
- No automatic progression to creation
- Form remains editable
- User can retry after backend is restarted

### Pass Criteria
✅ Clear error message shown  
✅ Bug NOT created when duplicate check fails  
✅ User can retry after fixing connectivity  

**Cleanup:**
```bash
# Restart backend
cd /Users/bharat/BMAS/BMAS/bmaas-backend
mvn spring-boot:run
```

---

## Test Case 8: View Existing Bug from Modal

### Steps

1. Trigger duplicate detection (use Test Case 1)
2. Modal shows Bug #9
3. Click the **"View →"** button next to Bug #9

### Expected Result

- New browser tab opens
- Shows bug detail page for Bug #9
- All bug information visible (title, description, steps, status, etc.)
- Original tab with modal still open

### Pass Criteria
✅ "View →" button opens bug in new tab  
✅ Bug detail page loads correctly  
✅ User can compare new report with existing bug  

---

## Regression Test: Normal Bug Creation

### Steps

1. Create a unique bug that won't match anything:
   - **Title:** `Mobile app iOS keyboard overlaps input fields on iPhone 14`
   - **Description:** `On iPhone 14 Pro, the keyboard covers text input fields making it impossible to see what you're typing`

2. Submit the bug

### Expected Result

- Duplicate check runs (brief loading state)
- No duplicates found
- Bug created immediately
- Assignment modal shows developer assignment
- Bug appears in list with correct details

### Pass Criteria
✅ Duplicate check doesn't break normal flow  
✅ Unique bugs are created without issues  
✅ Automatic assignment still works  
✅ SLA still calculated  

---

## Browser Console Check

### During any test, open browser Developer Tools (F12):

**Console should NOT show:**
- ❌ Uncaught errors
- ❌ Failed network requests (except Test Case 7)
- ❌ React warnings about missing props
- ❌ CORS errors

**Console MAY show:**
- ✅ Debug logs (if debug mode enabled)
- ✅ Successful API responses
- ✅ React DevTools messages

---

## Summary Checklist

After completing all tests:

- [ ] Duplicate modal appears when similar bugs exist
- [ ] Modal shows up to 3 similar bugs ranked by similarity
- [ ] "Cancel Submission" prevents bug creation
- [ ] "Submit Anyway" creates bug despite similarity
- [ ] Empty description does not cause validation error
- [ ] No duplicates found proceeds to normal creation
- [ ] Network errors show clear error message and block creation
- [ ] "View →" button opens existing bug in new tab
- [ ] All bug relationships load (project, module, developer names)
- [ ] No browser console errors during normal operation
- [ ] Automatic assignment still works after duplicate check
- [ ] SLA tracking still works for created bugs

---

## Troubleshooting

### "Failed to check for duplicate bugs" error
- Check backend is running: `curl http://localhost:8080/api/projects`
- Check you're logged in (token not expired)
- Check browser console for specific error

### Modal not appearing when it should
- Verify similar bug exists in database (use backend API test)
- Check similarity threshold (default 45%)
- Verify bug status is ASSIGNED, IN_PROGRESS, or REOPENED

### "Description is required" validation error
- This should NOT happen after the fix
- If it does, backend fix was not applied correctly
- Check DuplicateCheckRequest.java for @NotBlank on description

### Lazy loading errors ("no Session")
- This should NOT happen after the fix
- If it does, eager fetching was not applied correctly
- Check BugRepository.findByStatusInWithRelations() is being used

---

## Quick Verification Commands

```bash
# Check backend is running
curl -s http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"usernameOrEmail":"bharat200","password":"Bharat2004"}' | grep token

# Check duplicate detection endpoint directly
TOKEN="<paste_token_here>"
curl -s -X POST http://localhost:8080/api/bugs/check-duplicates \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"title":"Login crash","description":""}' | python3 -m json.tool

# Check existing bugs
curl -s "http://localhost:8080/api/projects/2/bugs" \
  -H "Authorization: Bearer $TOKEN" | python3 -m json.tool
```

---

**Manual Testing Completed by:** _______________  
**Date:** _______________  
**All Tests Passed:** [ ] Yes [ ] No  
**Notes:** _______________________________________________
