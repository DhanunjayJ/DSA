Here is the complete breakdown of the **Box Stacking** problem—from intuition to every design decision, followed by the clean Java solution.

---

### 1. Problem Rules & Core Intuition

You are given $N$ types of 3D boxes, each with dimensions `(height, width, length)`.

* **Unlimited supply:** You can use multiple copies of the same box type (even in different orientations).
* **Free rotation:** You can rotate any box so that any of its 3 pairs of faces becomes the base, and the remaining dimension becomes its height.
* **Strict stacking rule:** Box $A$ can be placed on top of Box $B$ **if and only if** both base dimensions of $A$ are **strictly smaller** than the corresponding base dimensions of $B$:

$$w_A < w_B \quad \text{and} \quad l_A < l_B$$



*(Note: We do not rotate boxes during the comparison—we fix each box's base orientation up front).*

**Core Intuition:**
Once we generate all valid base orientations of all boxes, the problem becomes finding the **heaviest strictly-decreasing chain** of boxes—a weighted version of **Longest Increasing Subsequence (LIS)** in 2D.

---

### 2. Every Design Decision Explained

#### Decision 1: Why generate 3 orientations per box (not 6)?

A 3D box with dimensions $(h, w, l)$ technically has **6** ways to sit flat on a table, because you can pick any of the 3 dimensions as height, and then swap the remaining 2 dimensions between width and length:

* Base $(w, l)$ or $(l, w)$ with height $h$
* Base $(h, l)$ or $(l, h)$ with height $w$
* Base $(h, w)$ or $(w, h)$ with height $l$

**Why 3 is enough:** If we standardize every base so that **`width` is always the smaller base side** and **`length` is always the larger base side** (`min(d1, d2)` and `max(d1, d2)`), we never miss a valid stacking!

* *Proof:* Suppose box $A$ has base $(2, 5)$ and box $B$ has base $(6, 3)$.
* Unnormalized, $2 < 6$ is true, but $5 < 3$ is false.
* Once normalized to `(min, max)`, $A$ is $(2, 5)$ and $B$ is $(3, 6)$—now $2 < 3$ and $5 < 6$ both hold!
* Mathematically, if $\{a_1, a_2\}$ can fit inside $\{b_1, b_2\}$ in *any* alignment, then $\min(a_1, a_2) < \min(b_1, b_2)$ and $\max(a_1, a_2) < \max(b_1, b_2)$ is guaranteed to hold.



This cuts the number of items in half—from $6N$ down to **$3N$**—making our $O((3N)^2)$ DP **$4\times$ faster**.

---

#### Decision 2: Why sort by Base Area (`width * length`) Descending?

Dynamic Programming only works if, when we compute `dp[i]` (the maximum height of a stack with box $i$ at the very top), **every box $j$ that could possibly support box $i$ has already been solved**.

* If box $i$ sits on box $j$, then $w_i < w_j$ and $l_i < l_j$.
* Since dimensions are positive, multiplying both sides gives:

$$w_i \times l_i < w_j \times l_j \implies \text{Area}(i) < \text{Area}(j)$$


* By sorting all $3N$ boxes in **descending order of base area**, any valid supporting box $j$ is **guaranteed** to appear at an earlier index ($j < i$) than box $i$.
* **Bonus:** Even though we have unlimited copies of each box type, we never have to worry about using the same box twice in one stack—because $w_i < w_j$ and $l_i < l_j$ are **strict** inequalities, a box can never stack on top of itself!

---

#### Decision 3: Why $O(N^2)$ 2D-LIS DP instead of $O(N \log N)$ 1D-LIS?

In 1D LIS (or 2D Russian Doll Envelopes), sorting by one dimension lets you use binary search on the second dimension. Here, we have **two** independent base constraints ($w_i < w_j$ AND $l_i < l_j$) plus a **custom weight** (`height`) instead of simply counting length $+1$.

* As you saw earlier, a box with smaller area (`9 × 1`, area 9) cannot fit on a box with larger area (`2 × 5`, area 10).
* Therefore, we check all earlier boxes $j < i$ and explicitly verify **both** dimensions:
```java
if (boxes.get(j)[0] > boxes.get(i)[0] && boxes.get(j)[1] > boxes.get(i)[1])

```



---

### 3. Step-by-Step Algorithm & Complexity

1. **Expand orientations:** Create a list of `3 * n` boxes, each stored as `[min_base, max_base, height]`.
2. **Sort:** Sort the list in descending order of `min_base * max_base`.
3. **DP State:** Let `dp[i]` = maximum stack height achievable with `boxes[i]` placed at the **top** of the stack.
* **Base case:** `dp[i] = boxes[i][2]` (a stack consisting solely of box $i$).
* **Transition:** For every $j$ from $0$ to $i - 1$:
If `boxes[j][0] > boxes[i][0]` and `boxes[j][1] > boxes[i][1]`:

$$\text{dp}[i] = \max(\text{dp}[i],\ \text{dp}[j] + \text{boxes}[i][2])$$




4. **Answer:** Track the global maximum across all `dp[i]`.

* **Time Complexity:** $O(N^2)$ — Generating $3N$ boxes takes $O(N)$, sorting takes $O(N \log N)$, and the nested DP loop takes $(3N)^2 / 2 = O(N^2)$ operations.
* **Space Complexity:** $O(N)$ — To store the `3N` box orientations and the `dp` array of size `3N`.

---

### 4. Complete Java Code

```java
import java.util.*;

class Solution {
    public int maxHeight(int[] height, int[] width, int[] length) {
        int n = height.length;
        
        // Step 1: Generate all 3 normalized orientations [minBase, maxBase, height]
        List<int[]> boxes = new ArrayList<>(3 * n);
        for (int i = 0; i < n; i++) {
            int h = height[i];
            int w = width[i];
            int l = length[i];
            
            boxes.add(new int[]{Math.min(w, l), Math.max(w, l), h});
            boxes.add(new int[]{Math.min(h, l), Math.max(h, l), w});
            boxes.add(new int[]{Math.min(h, w), Math.max(h, w), l});
        }
        
        // Step 2: Sort in descending order of base area (width * length)
        boxes.sort((a, b) -> Integer.compare(b[0] * b[1], a[0] * a[1]));
        
        int m = boxes.size();
        int[] dp = new int[m];
        int maxStackHeight = 0;
        
        // Step 3: Weighted LIS DP (dp[i] = max height with boxes[i] on top)
        for (int i = 0; i < m; i++) {
            int currW = boxes.get(i)[0];
            int currL = boxes.get(i)[1];
            int currH = boxes.get(i)[2];
            
            dp[i] = currH; // Base case: stack with only box i
            
            for (int j = 0; j < i; j++) {
                int prevW = boxes.get(j)[0];
                int prevL = boxes.get(j)[1];
                
                // Box i can sit on Box j only if both base dimensions are strictly smaller
                if (prevW > currW && prevL > currL) {
                    dp[i] = Math.max(dp[i], dp[j] + currH);
                }
            }
            
            maxStackHeight = Math.max(maxStackHeight, dp[i]);
        }
        
        return maxStackHeight;
    }
}

```
