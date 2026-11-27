
### Step 1: The Basic Building Block of Any Palindrome

Forget about counting duplicates or dynamic programming for a moment. Just look at how **any** palindrome is formed.

Every palindrome falls into one of two groups:

1. **Length 1:** A single character like `"a"` or `"b"`.
2. **Length $\ge 2$:** A matching pair of outer characters wrapping around an inner palindrome (or wrapping around nothing at all, like `"aa"`).

For example, if you already have the palindrome `"c"`, wrapping it with `'b'` on both sides gives `"bcb"`. If you have nothing (`""`), wrapping it with `'b'` gives `"bb"`.

**Key Observation 1:**
Every palindrome of length $\ge 2$ has a **first character** and a **last character** that are identical, and whatever sits strictly between them must *also* be a palindrome.

---

### Step 2: Defining Our Subproblem (`solve(i, j)`)

Since palindromes are built from the **outside in**, we can look at any slice of the string from index `i` to index `j`: **`s[i ... j]`**.

Let's define a function **`solve(i, j)`** = *"the exact number of unique, non-empty palindromic subsequences inside `s[i ... j]`."*

Before we handle complex strings, check the two simplest possible slices (our base cases):

1. **Empty slice (`i > j`):** There are no characters left, so `solve(i, j) = 0`.
2. **Single character (`i == j`):** Like `"a"`. There is only 1 non-empty palindrome (`"a"`), so `solve(i, j) = 1`.

**Key Observation 2:**
To solve the whole string `s[0 ... n-1]`, we just look at the two endpoints `s[i]` and `s[j]`. Those two outer characters either **differ** (`s[i] != s[j]`) or **match** (`s[i] == s[j]`).

---

### Step 3: When the Outer Characters Differ (`s[i] != s[j]`)

Imagine our slice is **`"abc"`** (`i = 0` is `'a'`, `j = 2` is `'c'`).

Can *any* palindrome subsequence in `"abc"` use **both** `'a'` and `'c'` at the same time?
**No** — because a palindrome must start and end with the exact same character, and `'a' != 'c'`.

That means every palindrome in `"abc"` must belong to at least one of two smaller slices:

1. Drop the left character (`"bc"`): gives `{"b", "c"}` $\rightarrow$ `solve(i + 1, j)`
2. Drop the right character (`"ab"`): gives `{"a", "b"}` $\rightarrow$ `solve(i, j - 1)`

Notice what happened when we listed both sets: **`"b"` appeared in both!** That's because `"b"` is the middle slice (`s[i + 1 ... j - 1]`) shared by both sides.

**Key Observation 3:**
When `s[i] != s[j]`, we add the counts from dropping the left character and dropping the right character, then subtract the middle overlap once so nothing gets double-counted:


$$\text{solve}(i, j) = \text{solve}(i + 1, j) + \text{solve}(i, j - 1) - \text{solve}(i + 1, j - 1)$$

---

### Step 4: When the Outer Characters Match — The Doubling Idea (`s[i] == s[j]`)

Now suppose both outer characters are `'a'`, so our slice looks like **`a` [ ... middle ... ] `a**`.

Look at every unique palindrome already sitting inside the `[ ... middle ... ]` slice (`solve(i + 1, j - 1)`). Because our outer characters are both `'a'`, **every single inner palindrome gives us TWO palindromes now**:

1. **Keep it as-is** (unwrapped)
2. **Wrap it in `'a' ... 'a'**`

For example, if the middle is `"bc"`, its unique palindromes are `{"b", "c"}` (count = 2).
With `'a'` on both ends (`"abca"`), those 2 palindromes become **4**:

* Unwrapped: `"b"`, `"c"`
* Wrapped: `"aba"`, `"aca"`

**Key Observation 4:**
Whenever `s[i] == s[j]`, our starting baseline is **`2 * solve(i + 1, j - 1)`**. The only remaining question is: *did wrapping create any brand-new palindromes on its own (like `"a"` or `"aa"`), or did it accidentally recreate palindromes that already existed inside the middle?*

---

### Step 5: Sub-Case 1 — NO Matching Character Inside (`a [ b c ] a`)

Suppose our outer characters are `'a'`, and **`'a'` does NOT appear anywhere inside the middle**.

Let's test this on **`"abca"`**:

* The middle is `"bc"`, which has 2 palindromes: `{"b", "c"}`.
* Doubling gives us **4** palindromes:
* Unwrapped: `"b"`, `"c"`
* Wrapped: `"aba"`, `"aca"`



Are any of `"aba"` or `"aca"` duplicates of something in the middle? **No**, because the middle had zero `'a'`s!

Did we miss anything? **Yes!** We haven't counted the palindromes made *purely* from the outer `'a'`s themselves:

1. **`"a"`** (picking one `'a'`)
2. **`"aa"`** (picking both `'a'`s)

Neither `"a"` nor `"aa"` existed in `"bc"`, so both are brand new.

**Key Observation 5:**
When `s[i] == s[j]` and that character does **not** appear inside `s[i + 1 ... j - 1]`:


$$\text{solve}(i, j) = 2 \cdot \text{solve}(i + 1, j - 1) + 2$$

---
### Step 6: Sub-Case 2 — EXACTLY ONE Matching Character Inside (`a [ b a c ] a`)

Now suppose our outer characters are `'a'`, and there is **one** `'a'` hiding inside the middle.

Let's test this on **`"abaca"`**:

* The middle is `"bac"`, which has **3** unique palindromes: `{"b", "a", "c"}`.
* Doubling gives us **6** palindromes:
* Unwrapped: `"b"`, `"a"`, `"c"`
* Wrapped: `"aba"`, `"aaa"`, `"aca"`



Check two things:

1. **Did wrapping create any duplicates?** No! Every wrapped palindrome starts and ends with `'a'` (requiring two `'a'`s). Since the middle `"bac"` only had *one* `'a'`, none of `"aba"`, `"aaa"`, or `"aca"` could have existed inside the middle.
2. **What about `"a"` and `"aa"`?** Look at the unwrapped list above: **`"a"` was ALREADY counted** inside the middle! Only **`"aa"`** is brand new.

**Key Observation 6:**
When `s[i] == s[j]` and that character appears **exactly once** inside `s[i + 1 ... j - 1]`, `"a"` is already accounted for, so we only add **1** (for `"aa"`):


$$\text{solve}(i, j) = 2 \cdot \text{solve}(i + 1, j - 1) + 1$$

---

### Step 7: Sub-Case 3 — TWO OR MORE Matching Characters Inside (`a [ ... a (core) a ... ] a`)

Now suppose our outer characters are `'a'`, and there are **at least two `'a'`s** hiding inside the middle.

Let's trace **`"aabaa"`** (`i = 0`, `j = 4`):

* The middle is **`"aba"`** (indices `1` to `3`), which has **3** unique palindromes: `{"a", "b", "aa", "aba"}` — wait: `"a"`, `"b"`, `"aa"`, `"aba"` is **4** palindromes!
* Now watch what happens when we double those 4 palindromes:
* **Unwrapped:** `"a"`, `"b"`, `"aa"`, **`"aba"`**
* **Wrapped in outer `'a'`s:** `"aaa"`, **`"aba"`**, `"aaaa"`, `"aabaa"`



Look closely at those two lists:

1. **Standalone `"a"` and `"aa"`:** Both are *already* in the unwrapped list (made from the inner `'a'`s). So we add **0** new standalone palindromes.
2. **Duplicates created by wrapping:** **`"aba"`** appeared in *both* lists! Why? Because the inner `'a'`s (at indices `1` and `3`) *already* wrapped `"b"` to make `"aba"`. When our outer `'a'`s (at indices `0` and `4`) also wrap `"b"`, they produce `"aba"` a second time.

What if there were 3 or 4 `'a'`s inside? Any palindrome wrapped by *any* pair of inner `'a'`s is also captured between the **first inner `'a'**` (`low`) and the **last inner `'a'**` (`high`). Everything strictly between `low` and `high` (`s[low + 1 ... high - 1]`) gets wrapped twice: once by `low`/`high`, and once by `i`/`j`.

**Key Observation 7:**
When `s[i] == s[j]` and there are **2 or more** matching characters inside (with the first inner one at `low` and the last inner one at `high`), we subtract the palindromes inside `s[low + 1 ... high - 1]` to cancel out every duplicate:


$$\text{solve}(i, j) = 2 \cdot \text{solve}(i + 1, j - 1) - \text{solve}(low + 1, high - 1)$$

---


Let's pause and strip away the math formulas. Let's look at **Sub-Case 3** using a concrete visual example.

Imagine the string is:
**`a` `b` `a` `c` `a` `b` `a**`
(Indices: `0` is `a`, `2` is `a`, `4` is `a`, `6` is `a`)

We are looking at the **outermost** `'a'`s at index `0` and index `6`:
**`[a]`** `b` **`(a)`** `c` **`(a)`** `b` **`[a]`**

Notice there are two inner `'a'`s at index `2` and index `4` (marked with parentheses `(a)`).

### Why does a duplicate happen?

Suppose you want to build the palindrome **`"aca"`** using the `'c'` in the middle:

1. **Way 1 (Using the INNER `'a'`s):**
You take `'c'`, and wrap it with the inner `'a'`s at index 2 and 4:
`a` `b` **`(a)`** **`c`** **`(a)`** `b` `a` $\rightarrow$ makes **`"aca"`**
2. **Way 2 (Using the OUTER `'a'`s):**
You take `'c'`, and wrap it with the outer `'a'`s at index 0 and 6:
**`[a]`** `b` `a` **`c`** `a` `b` **`[a]`** $\rightarrow$ ALSO makes **`"aca"`**!

Look at what happened:

* **Way 1** happened *inside* the middle slice (`s[1...5]`), so it was **already counted** when we didn't use the outer `'a'`s.
* **Way 2** happened when we **wrapped** everything in the middle with the outer `'a'`s.

Because we took **everything** in the middle and wrapped it in `[a] ... [a]`, **`"aca"` got counted twice!**

### Which palindromes get counted twice?

Ask yourself: *Which inner pieces can be wrapped by BOTH the inner `(a)`s and the outer `[a]`s?*

Only the pieces sitting **between the first inner `(a)` and the last inner `(a)**`!

* Can `'b'` (at index 1, outside the inner `(a)`s) be wrapped by the inner `(a)`s? **No**, because `'b'` is to the left of index 2. So `"[a] b [a]"` (`"aba"`) is **not** a duplicate!
* Can `'c'` (at index 3, between index 2 and 4) be wrapped by the inner `(a)`s? **Yes!** So `"[a] c [a]"` (`"aca"`) **is** a duplicate!

### The Simple Rule

If `low` is the **first inner `'a'**` (index 2) and `high` is the **last inner `'a'**` (index 4):

* Every palindrome strictly between `low` and `high` (here, just `'c'`) gets wrapped once by `(a)...(a)` and a second time by `[a]...[a]`.
* So to fix the double-counting, we just **subtract the count of palindromes inside `s[low + 1 ... high - 1]**`.

---

Does that visual of **`[a]`** vs **`(a)`** wrapping `'c'` twice make sense, or should we try an even smaller string like **`"aaaa"`**?
—

Let's trace **`"aaaa"`** — the smallest possible string for Sub-Case 3!

Here is our string of length 4:
**`[a]` `(a)` `(a)` `[a]**`

* Index `0`: **`[a]`** (outer left)
* Index `1`: **`(a)`** (first inner `'a'`, so `low = 1`)
* Index `2`: **`(a)`** (last inner `'a'`, so `high = 2`)
* Index `3`: **`[a]`** (outer right)

### Step 1: What is the true answer for `"aaaa"`?

By simple inspection, the unique non-empty palindromes in `"aaaa"` are just:

1. `"a"`
2. `"aa"`
3. `"aaa"`
4. `"aaaa"`

The true answer is **4**.

---

### Step 2: Watch what happens when we double the middle (`"aa"`)

The middle slice (between `[a]` and `[a]`) is **`"(a)(a)"`**, which has **2** unique palindromes:

* `"a"`
* `"aa"`

Now we double those 2 palindromes (unwrapped + wrapped in `[a]...[a]`):

* **Unwrapped (from the middle):** `"a"`, `"aa"`
* **Wrapped (with outer `[a]`s):** `"aaa"`, `"aaaa"`

Count them up:
$2 \times 2 = 4$!

Notice that we subtracted `solve(low + 1, high - 1)`:

* `low = 1`, `high = 2`
* `low + 1 = 2`, `high - 1 = 1`
* Since `2 > 1` (empty slice), `solve(2, 1) = 0`.
* Formula: $2 \times 2 - 0 = \mathbf{4}$!

---

### Step 3: Now add ONE character `'b'` in the middle: **`"aabaa"`**

Look at what changes when we put `'b'` between the two inner `(a)`s:
**`[a]` `(a)` `b` `(a)` `[a]**`

* `low = 1`, `high = 3`
* Between `low` and `high` (`s[2...2]`) sits **`"b"`**.

Now check the middle slice **`"(a) b (a)"`** (`"aba"`):
It has **4** unique palindromes: `"a"`, `"b"`, `"aa"`, `"aba"`.

When we double those 4 palindromes:

* **Unwrapped:** `"a"`, `"b"`, `"aa"`, **`"aba"`**
* **Wrapped in `[a]...[a]`:** `"aaa"`, **`"aba"`**, `"aaaa"`, `"aabaa"`

Look at the list of 8 items:
**`"aba"` appears TWICE!**

* Once because `(a)` wrapped `b` $\rightarrow$ `(a)b(a)` = `"aba"`
* A second time because `[a]` wrapped `b` $\rightarrow$ `[a]b[a]` = `"aba"`

Because **`"b"`** sat between `low` and `high`, `"b"` got wrapped by BOTH pairs of `'a'`s!
So how many duplicates happened? Exactly the number of palindromes between `low` and `high` (`solve(2, 2)`, which is `"b"` = **1**).

* Formula: $2 \times 4 - 1 = \mathbf{7}$!
* Let's verify the 7 unique palindromes in `"aabaa"`:
`"a"`, `"b"`, `"aa"`, `"aba"`, `"aaa"`, `"aaaa"`, `"aabaa"` $\rightarrow$ **7**!

---



### Step 8: Finding `low` and `high` Instantly in $O(1)$ Time

Now we know all 3 sub-cases when `s[i] == s[j]`. To pick the right sub-case, we need two positions inside `s[i+1 ... j-1]`:

* **`low`:** The index of the **first** occurrence of `s[i]` strictly to the right of `i`.
* **`high`:** The index of the **last** occurrence of `s[j]` strictly to the left of `j`.

If we used a `while` loop inside `solve(i, j)` to scan for `low` and `high`, each state could take up to $O(N)$ time, making the whole algorithm $O(N^3)$ (too slow for $N = 1000$).

Instead, we **precompute** two helper arrays once before recursion starts:

1. **`next[i]`**: Stores the index of the next identical character to the right of `i` (or `n` if none exists).
2. **`prev[j]`**: Stores the index of the previous identical character to the left of `j` (or `-1` if none exists).

Look how cleanly `low = next[i]` and `high = prev[j]` classify all 3 sub-cases in $O(1)$ time:

* **`low > high`**: The pointers crossed each other $\rightarrow$ **0** matching characters inside (Sub-Case 1: `+ 2`).
* **`low == high`**: Both pointers landed on the exact same index $\rightarrow$ **1** matching character inside (Sub-Case 2: `+ 1`).
* **`low < high`**: They point to two distinct indices $\rightarrow$ **2 or more** matching characters inside (Sub-Case 3: `- solve(low + 1, high - 1)`).

**Key Observation 8:**
By precomputing `next[]` and `prev[]` in a single $O(N)$ pass, every recursive state `solve(i, j)` runs in $O(1)$ time.
---

### Step 9: Putting It All Together — Memoization & Modulo Math

Without memoization, `solve(i, j)` would recalculate the same sub-intervals exponentially many times (since `solve(i + 1, j)` and `solve(i, j - 1)` both call `solve(i + 1, j - 1)`).

Adding a `Long[][] memo = new Long[n][n]` cache fixes two things at once:

1. **Speed ($O(N^2)$):** Each `(i, j)` pair is solved at most **once**. With $N \le 1000$, there are at most $1000 \times 1000 = 10^6$ states, and each state does $O(1)$ work.
2. **Safe Negative Modulo:** In the subtraction steps (`- solve(i + 1, j - 1)` and `- solve(low + 1, high - 1)`), subtracting a modulo-reduced number can briefly make `ans` negative. Using `(ans % MOD + MOD) % MOD` converts negative numbers into valid positive remainders before storing them in `memo[i][j]`.

### Final Clean Recursive Java Solution

```java
import java.util.Arrays;

class Solution {
    private static final int MOD = 1_000_000_007;
    private String s;
    private int[] next, prev;
    private Long[][] memo;

    public int countPalindromicSubsequences(String s) {
        this.s = s;
        int n = s.length();
        this.next = new int[n];
        this.prev = new int[n];
        this.memo = new Long[n][n];

        // 1. Precompute prev[] and next[] in O(N)
        int[] lastSeen = new int[4];
        Arrays.fill(lastSeen, -1);
        for (int i = 0; i < n; i++) {
            int c = s.charAt(i) - 'a';
            prev[i] = lastSeen[c];
            lastSeen[c] = i;
        }

        Arrays.fill(lastSeen, n);
        for (int i = n - 1; i >= 0; i--) {
            int c = s.charAt(i) - 'a';
            next[i] = lastSeen[c];
            lastSeen[c] = i;
        }

        // 2. Solve for the entire string s[0 ... n-1]
        return (int) solve(0, n - 1);
    }

    private long solve(int i, int j) {
        if (i > j) return 0;              // Empty slice
        if (i == j) return 1;             // Single character
        if (memo[i][j] != null) return memo[i][j];

        long ans;
        if (s.charAt(i) != s.charAt(j)) {
            // Inclusion-Exclusion when endpoints differ
            ans = solve(i + 1, j) + solve(i, j - 1) - solve(i + 1, j - 1);
        } else {
            // Endpoints match: locate inner occurrences
            int low = next[i];
            int high = prev[j];

            if (low > high) {
                ans = 2 * solve(i + 1, j - 1) + 2; // 0 inner matches
            } else if (low == high) {
                ans = 2 * solve(i + 1, j - 1) + 1; // 1 inner match
            } else {
                ans = 2 * solve(i + 1, j - 1) - solve(low + 1, high - 1); // 2+ inner matches
            }
        }

        // Store non-negative modulo result
        return memo[i][j] = (ans % MOD + MOD) % MOD;
    }
}

```

### Final Complexity

* **Time Complexity:** $O(N^2)$ — $O(N)$ to precompute `next`/`prev`, plus $O(N^2)$ unique `(i, j)` states at $O(1)$ per state.
* **Space Complexity:** $O(N^2)$ — for the `memo` table (plus $O(N)$ call stack depth).
