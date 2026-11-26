Here is a complete, structured reference guide for **Russian Doll Envelopes (LeetCode 354)**—covering the core intuition, why every decision is necessary, edge-case traps, and clean Java implementations.

---

## 1. Problem & Core Challenge

You are given $N$ envelopes as `[width, height]`. Envelope $A$ fits inside Envelope $B$ **if and only if**:


$$w_A < w_B \quad \text{AND} \quad h_A < h_B$$


*(Rotation is not allowed; inequalities must be strict).*

**The Challenge:** In an unsorted array, you must optimize **two independent variables** (width and height) at the same time. Comparing every pair takes $O(N^2)$ time, which causes Time Limit Exceeded (TLE) when $N \le 10^5$.

---

## 2. Step-by-Step Intuition & Every Decision Explained

### Decision 1: Freeze One Dimension by Sorting Width Ascending

If we sort all envelopes by **width ascending** (`a[0] - b[0]`):

* As we iterate from left to right ($i < j$), we are guaranteed that $w_i \le w_j$.
* Because width order is already handled, we no longer have to worry about widths going backward—we have reduced a 2D problem to a **1D Longest Increasing Subsequence (LIS)** problem on heights.

### Decision 2: Break Width Ties by Sorting Height Descending

What happens when two envelopes have the **exact same width**, such as `[3, 2]`, `[3, 4]`, and `[3, 6]`?

* **Why Ascending Height Fails (The Trap):**
If we sorted ties by height ascending (`[3, 2], [3, 4], [3, 6]`), a 1D LIS on heights sees `2 < 4 < 6` and counts a chain of length **3**. This is invalid because `3 < 3` is false—envelopes of equal width cannot nest inside each other.
* **Why Descending Height Solves It:**
Sorting ties by **height descending** (`b[1] - a[1]`) orders them as `[3, 6], [3, 4], [3, 2]`.
1. **Blocks illegal nesting:** The heights are strictly decreasing (`6 > 4 > 2`), so any strictly increasing subsequence can pick **at most one** envelope from a same-width group.
2. **Leaves the best candidate behind:** Scanning `6 -> 4 -> 2` overwrites `6` with `4` and then `4` with `2` in the LIS `tails` array. By the time the loop finishes width `3`, the smallest height (`2`) sits in the `tails` array—giving subsequent, wider envelopes (`w >= 4`) the lowest possible threshold to nest onto.



### Decision 3: Use Patience Sorting (`tails` Array + Binary Search) for $O(N \log N)$

Standard Dynamic Programming computes `dp[i]` by checking all $j < i$ in $O(N^2)$ time. Instead, we maintain a `tails` array where:

* `tails[k]` = the **minimum possible ending height** of a valid nested chain of length `k + 1`.
* `len` = the maximum chain length discovered so far.

For each envelope's height `h`:

1. **Binary Search (`lower_bound`):** Find the first index `low` in `tails[0 ... len - 1]` where `tails[low] >= h`.
2. **Replace or Extend:**
* If `low < len`: Overwrite `tails[low] = h`. We haven't increased the max length yet, but we lowered the height requirement for chain length `low + 1`, making it easier for future envelopes to build on it.
* If `low == len`: Append `tails[len] = h` and increment `len++`. `h` is strictly taller than all existing chain tails, so it extends our longest chain by 1.



### Decision 4: Use `>=` (Not `>`) in Binary Search

Russian Doll Envelopes requires **strictly** greater height ($h_A < h_B$).

* Using `tails[mid] >= h` finds the first element greater than **or equal to** `h`.
* If `h` equals an existing tail (e.g., `[2, 4]` followed by `[3, 4]`), `>=` forces `h` to overwrite that tail rather than advancing `low` and falsely extending the chain length.

---

## 3. Complete Walkthrough Example

Input: `[[5, 4], [6, 4], [6, 7], [2, 3], [3, 2]]`

1. **Sort** (`width` $\uparrow$, `height` $\downarrow$):
`[2, 3]`, `[3, 2]`, `[5, 4]`, `[6, 7]`, `[6, 4]`
2. **Scan Heights** (`[3, 2, 4, 7, 4]`):

| Envelope | Height `h` | Binary Search (`tails[mid] >= h`) | `tails` State | `len` | Explanation |
| --- | --- | --- | --- | --- | --- |
| `[2, 3]` | `3` | `low = 0 == len` $\rightarrow$ append | `[3]` | **1** | First chain of length 1 ends at height 3. |
| `[3, 2]` | `2` | `low = 0` (`3 >= 2`) $\rightarrow$ replace | `[2]` | **1** | Lowers length-1 threshold from 3 to 2. |
| `[5, 4]` | `4` | `low = 1 == len` $\rightarrow$ append | `[2, 4]` | **2** | Extends `[3, 2]` $\rightarrow$ `[5, 4]`. |
| `[6, 7]` | `7` | `low = 2 == len` $\rightarrow$ append | `[2, 4, 7]` | **3** | Extends `[3, 2]` $\rightarrow$ `[5, 4]` $\rightarrow$ `[6, 7]`. |
| `[6, 4]` | `4` | `low = 1` (`4 >= 4`) $\rightarrow$ replace | `[2, 4, 7]` | **3** | Same width `6`; replaces `4` with `4`, cannot extend `7`. |

**Final Answer:** `len = 3`

---

## 4. Clean Java Implementation (Reference Code)

```java
import java.util.Arrays;

class Solution {
    public int maxEnvelopes(int[][] envelopes) {
        if (envelopes == null || envelopes.length == 0) {
            return 0;
        }

        // Step 1: Sort width ascending; on width tie, sort height descending
        Arrays.sort(envelopes, (a, b) -> {
            if (a[0] == b[0]) {
                return Integer.compare(b[1], a[1]);
            }
            return Integer.compare(a[0], b[0]);
        });

        // Step 2: 1D LIS on heights using Patience Sorting + Binary Search
        int n = envelopes.length;
        int[] tails = new int[n]; // Stores heights directly (no index indirection needed)
        int len = 0;

        for (int[] env : envelopes) {
            int height = env[1];
            int low = 0, high = len;

            // Lower bound: first index where tails[mid] >= height
            while (low < high) {
                int mid = low + (high - low) / 2;
                if (tails[mid] >= height) {
                    high = mid;
                } else {
                    low = mid + 1;
                }
            }

            tails[low] = height;
            if (low == len) {
                len++;
            }
        }

        return len;
    }
}

```

### Complexity Summary

* **Time Complexity:** $O(N \log N)$ — $O(N \log N)$ to sort the array, plus $N$ iterations of $O(\log N)$ binary search.
* **Space Complexity:** $O(N)$ — for the `tails` array (plus $O(\log N)$ stack space used by Java's TimSort/Dual-Pivot Quicksort).

---

## 5. Quick Revision Checklist (Common Mistakes to Avoid)

* **Wrong comparator subtraction:** Always use `Integer.compare(b[1], a[1])` instead of `b[1] - a[1]` to prevent integer overflow on extreme values.
* **Binary search loop bound:** Always use `while (low < high)` with `high = len` (exclusive upper bound) and `high = mid`. Using `low <= high` causes an infinite loop when `low == high`.
* **Strict inequality in LIS:** Always use `tails[mid] >= height` (not `>`), otherwise equal heights get nested inside each other.
* **Confusing `tails` with the actual path:** `tails` only tracks minimum ending heights to compute the **length**; its contents at the end are not necessarily a valid sequence themselves.