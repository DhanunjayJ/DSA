Let's treat your original accepted code (`O(Q · (N + R · α(N)))`) as **Level 0**, and step cleanly into **Level 1**: eliminating the $O(N)$ `par.clone()` and adding Union by Size, dropping time complexity to **$O(Q \cdot R \cdot \alpha(N))$** and auxiliary space to **$O(N)$**.

### Level 1 Optimization: Check Before Merging + Union by Size

**What changes from your accepted code:**

1. **Remove `par.clone()` ($O(N) \to O(1)$):** Instead of tentatively merging `par[px] = py` and rolling back with an array copy, test the restrictions **before** mutating `par`. Since `px` and `py` are the current roots, merging them connects a restriction `(u, v)` if and only if one endpoint is in `px` and the other is in `py`.
2. **Add `size[]` array:** Always attach the smaller tree under the larger tree's root so tree depth stays near-flat.

```java
class Solution {
    int[] par;
    int[] size;

    public boolean[] friendRequests(int n, int[][] restrictions, int[][] requests) {
        par = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
            par[i] = i;
            size[i] = 1;
        }

        boolean[] ans = new boolean[requests.length];

        for (int i = 0; i < requests.length; i++) {
            int px = find(requests[i][0]);
            int py = find(requests[i][1]);

            if (px == py) {
                ans[i] = true;
                continue;
            }

            // Step 1: Test all restrictions BEFORE mutating par[]
            boolean canMerge = true;
            for (int[] r : restrictions) {
                int rx = find(r[0]);
                int ry = find(r[1]);
                if ((rx == px && ry == py) || (rx == py && ry == px)) {
                    canMerge = false;
                    break;
                }
            }

            // Step 2: Only merge if safe (using Union by Size)
            if (canMerge) {
                if (size[px] < size[py]) {
                    par[px] = py;
                    size[py] += size[px];
                } else {
                    par[py] = px;
                    size[px] += size[py];
                }
                ans[i] = true;
            }
        }
        return ans;
    }

    private int find(int x) {
        if (x == par[x]) return x;
        return par[x] = find(par[x]);
    }
}

```

### Bottleneck Remaining in Level 1

Even when `px` and `py` only have 2 nodes each, the inner loop still scans **all `R` restrictions** on every single request ($O(Q \cdot R)$).

---

Let's trace what is happening visually and logically in that loop.

Suppose we want to process a friend request between two people, and their current group leaders (roots) are **`px`** and **`py`**.

* Everyone in Group A has root **`px`**.
* Everyone in Group B has root **`py`**.

If we approve this friend request, **Group A and Group B merge into one giant group**. Everyone in Group A becomes connected to everyone in Group B.

---

### What Makes a Restriction `(r[0], r[1])` Fail?

Take any restriction pair `(r[0], r[1])`—meaning `r[0]` and `r[1]` are enemies and **must never end up in the same group**.

Let `rx = find(r[0])` (the group leader of `r[0]`) and `ry = find(r[1])` (the group leader of `r[1]`).

If we merge Group `px` and Group `py`, when do `r[0]` and `r[1]` end up together? **Only if one of them is currently in Group `px` and the other is currently in Group `py`!**

There are two ways that can happen:

1. `r[0]` is in Group `px` (`rx == px`) **AND** `r[1]` is in Group `py` (`ry == py`).
2. `r[0]` is in Group `py` (`rx == py`) **AND** `r[1]` is in Group `px` (`ry == px`).

That is literally what the `if` condition checks:

```java
if ((rx == px && ry == py) || (rx == py && ry == px))

```

---

### Concrete Example

Imagine we currently have two separate friend groups:

* **Group `px` (Root = 0):** `{0, 2}`
* **Group `py` (Root = 1):** `{1, 3}`

Now a friend request arrives: **`[2, 3]`** (person 2 wants to be friends with person 3).

1. `px = find(2)` $\rightarrow$ **`0`**
2. `py = find(3)` $\rightarrow$ **`1`**

Before we actually connect `0` and `1`, we check a restriction **`[3, 0]`** (person 3 and person 0 hate each other):

* `rx = find(3)` $\rightarrow$ **`1`** (which equals `py`)
* `ry = find(0)` $\rightarrow$ **`0`** (which equals `px`)

Look at `(rx == py && ry == px)`:

* `1 == 1` (True) **AND** `0 == 0` (True) $\rightarrow$ **Violation!**

Even though the request was `[2, 3]` and the restriction was `[3, 0]`, merging Group `0` and Group `1` would put `3` and `0` in the same component. So we set `canMerge = false` and `break` immediately—without ever touching `par[]`!

---

### What About Other Restrictions?

* If `rx == px` and `ry == 5` (some third group `5`), merging `px` and `py` does **not** connect `px` with `5`. Safe!
* `rx == px` and `ry == px` can never happen, because previous steps already prevented enemies from entering the same group.

---

In **Level 1**, even if two tiny groups of 1 person want to become friends, we still loop through **all $R$ restrictions** ($O(Q \cdot R)$).

In **Level 2**, we eliminate the full restriction scan by storing **each group's enemy list directly on its root node** and using **Small-to-Large Merging**.

---

### The Core Idea: Enemy Sets + Small-to-Large Merging

1. **Track enemies per component:** Give every root `i` a `Set<Integer> enemies` containing the people that group `i` is forbidden from connecting with.
* For each restriction `[u, v]`, add `v` to `enemies[u]` and `u` to `enemies[v]`.


2. **Check only the smaller set:** When a request arrives between root `px` and root `py`, swap them so `px` is the group with **fewer enemies** (`enemies[px].size() <= enemies[py].size()`).
* Loop **only** over `enemy` in `enemies[px]`.
* If `find(enemy) == py`, then someone in `px`'s group hates someone in `py`'s group $\rightarrow$ **reject**!


3. **Merge the smaller enemy set into the larger one:** If the request is valid and `py` becomes the new root, dump all items from `enemies[px]` into `enemies[py]`.

---

### Why Is This So Fast? (The $O(\log R)$ Trick)

Whenever an enemy entry moves from a smaller set into a larger set, **the size of the set containing that enemy at least doubles**.

Since a set can never exceed size $2R$, any individual restriction entry can be moved **at most $\log_2(2R)$ times** across the entire algorithm!

* **Total work across ALL $Q$ requests:** $O\big((Q + R \log R) \cdot \alpha(N)\big)$
* Compare that to Level 1's $O(Q \cdot R \cdot \alpha(N))$—if $Q = 10^5$ and $R = 10^5$, Level 1 takes $10^{10}$ operations (TLE), while Level 2 takes $\approx 10^6$ operations!

---

### Level 2 Code (Java)

```java
import java.util.HashSet;
import java.util.Set;

class Solution {
    int[] par;
    Set<Integer>[] enemies;

    @SuppressWarnings("unchecked")
    public boolean[] friendRequests(int n, int[][] restrictions, int[][] requests) {
        par = new int[n];
        enemies = new HashSet[n];

        for (int i = 0; i < n; i++) {
            par[i] = i;
            enemies[i] = new HashSet<>();
        }

        // Populate initial enemy sets for each node
        for (int[] r : restrictions) {
            enemies[r[0]].add(r[1]);
            enemies[r[1]].add(r[0]);
        }

        boolean[] ans = new boolean[requests.length];

        for (int i = 0; i < requests.length; i++) {
            int px = find(requests[i][0]);
            int py = find(requests[i][1]);

            if (px == py) {
                ans[i] = true;
                continue;
            }

            // Always make px the root with the SMALLER enemy set
            if (enemies[px].size() > enemies[py].size()) {
                int temp = px;
                px = py;
                py = temp;
            }

            // Only iterate over the smaller enemy set!
            boolean canMerge = true;
            for (int enemy : enemies[px]) {
                if (find(enemy) == py) {
                    canMerge = false;
                    break;
                }
            }

            if (canMerge) {
                // Attach smaller enemy-set root (px) under larger root (py)
                par[px] = py;
                enemies[py].addAll(enemies[px]);
                enemies[px].clear(); // Free memory early
                ans[i] = true;
            }
        }
        return ans;
    }

    private int find(int x) {
        if (x == par[x]) return x;
        return par[x] = find(par[x]);
    }
}

```

### Notice Two Subtle Details

1. **Why we still call `find(enemy)`:** When two enemy groups merge elsewhere, the enemy IDs inside `enemies[px]` aren't automatically updated to their new roots—calling `find(enemy)` resolves their current root on the fly in $O(\alpha(N))$.
2. **Tree height stays bounded too:** Because we attach the smaller `enemies` set to the larger `enemies` set, the union tree still grows logarithmically in the number of restrictions without needing a separate `size[]` array.

----

In **Level 2**, `HashSet<Integer>` gave us great asymptotic complexity, but every `.add()`, `.contains()`, and iterator call incurs pointer chasing, autoboxing (`int` $\to$ `Integer`), and hash collisions.

In **Level 3** (the theoretical & practical ceiling for LeetCode 2076), we replace `HashSet` with Java's **`BitSet`**, turning the conflict check and the merge into **hardware-level 64-bit CPU bitwise instructions** (`AND` and `OR`).

---

### The Core Idea: Tracking Both Members & Enemies as Bitmasks

With `BitSet` (which packs 64 booleans into a single `long` word), each root `i` maintains two compact bitmasks of length $N$:

1. **`members[i]`**: Bit $k$ is `1` if person $k$ belongs to group `i`.
2. **`enemies[i]`**: Bit $k$ is `1` if person $k$ is restricted from connecting with anyone in group `i`.

Now, checking whether group `px` and group `py` can merge reduces to a single hardware question:

> **Does the set of people in `py` (`members[py]`) overlap with the set of enemies of `px` (`enemies[px]`)?**

In `BitSet`, that check is **`enemies[px].intersects(members[py])`**—which loops through 64-bit `long` words checking `(wordA & wordB) != 0` in $O(N / 64)$ CPU cycles with zero object allocations!

---

### Level 3 Code (Java — BitSet + Union by Size)

```java
import java.util.BitSet;

class Solution {
    int[] par;
    int[] size;
    BitSet[] members;
    BitSet[] enemies;

    public boolean[] friendRequests(int n, int[][] restrictions, int[][] requests) {
        par = new int[n];
        size = new int[n];
        members = new BitSet[n];
        enemies = new BitSet[n];

        for (int i = 0; i < n; i++) {
            par[i] = i;
            size[i] = 1;
            members[i] = new BitSet(n);
            members[i].set(i); // Initially, group i contains only person i
            enemies[i] = new BitSet(n);
        }

        // Populate initial enemy bitmasks
        for (int[] r : restrictions) {
            enemies[r[0]].set(r[1]);
            enemies[r[1]].set(r[0]);
        }

        boolean[] ans = new boolean[requests.length];

        for (int i = 0; i < requests.length; i++) {
            int px = find(requests[i][0]);
            int py = find(requests[i][1]);

            if (px == py) {
                ans[i] = true;
                continue;
            }

            // O(N / 64) bitwise AND check: do any enemies of px exist in py?
            if (!enemies[px].intersects(members[py])) {
                // Union by Size
                if (size[px] < size[py]) {
                    int temp = px;
                    px = py;
                    py = temp;
                }

                // Merge py into px using bitwise OR
                par[py] = px;
                size[px] += size[py];
                members[px].or(members[py]);
                enemies[px].or(enemies[py]);

                // Optional: clear absorbed BitSets to minimize memory footprint
                members[py] = null;
                enemies[py] = null;

                ans[i] = true;
            }
        }
        return ans;
    }

    private int find(int x) {
        if (x == par[x]) return x;
        return par[x] = find(par[x]);
    }
}

```

---

### Why We Can't Optimize Further (The Full Progression)

| Level | Technique | Time Complexity | Space Complexity | Key Bottleneck Removed |
| --- | --- | --- | --- | --- |
| **Level 0** *(Your Code)* | DSU + `par.clone()` rollback | $O(Q \cdot (N + R \cdot \alpha(N)))$ | $O(N)$ | Baseline working solution |
| **Level 1** | Check before merge + Union by Size | $O(Q \cdot R \cdot \alpha(N))$ | $O(N)$ | Eliminated $O(N)$ array cloning |
| **Level 2** | `HashSet` enemies + Small-to-Large | $O((Q + R \log R) \cdot \alpha(N))$ | $O(N + R)$ | Eliminated scanning all $R$ restrictions |
| **Level 3** | `BitSet` members/enemies + Bitwise ops | $O(Q \cdot \frac{N}{64})$ | $O(\frac{N^2}{64})$ | Eliminated `HashSet` boxing, pointer chasing & `find()` loops |

**Why Level 3 is the ceiling for $N \le 1000$:**

* For $N = 1000$, a `BitSet(1000)` is just **16 `long` integers** (`1000 / 64 = 16`).
* Every conflict check (`intersects`) takes at most **16 CPU instructions**, and every merge (`or`) takes at most **32 CPU instructions**, with L1 CPU cache locality and zero garbage collection.
* *(Note: If $N$ were $10^5$, $O(N^2 / 64)$ space would take ~150 MB, making **Level 2** better for huge sparse graphs, whereas **Level 3** is unbeatable for dense graphs or $N \le 5000$.)*

---

When you disable path compression, every `union` operation mutates **at most two values** in the data structure: the parent pointer of the smaller root, and the size of the larger root. Recording those exact changes on a history stack lets you undo any merge in strict $O(1)$ time.

### Why Union by Size Is Mandatory Here

Without path compression, a naive union can degenerate into a linked list of height $O(N)$, making `find` take $O(N)$ time. **Union by Size** (or Rank) guarantees that whenever a smaller tree attaches beneath a larger tree, the merged tree's height increases only if both trees had equal size. This caps the maximum tree height at $\lfloor \log_2 N \rfloor$, guaranteeing $O(\log N)$ per `find` even without path compression.

---

### How the History Stack Works

Each entry on the rollback stack stores the exact state needed to revert a single `union`:

1. **`child`:** The root node whose `par[child]` was overwritten (the root of the smaller component).
2. **`parent`:** The root node whose `size[parent]` increased (the root of the larger component).
3. **`prevSize`:** The original `size[parent]` before the merge (or you can simply subtract `size[child]` from `size[parent]` during rollback).

If `union(x, y)` finds that `x` and `y` are already in the same component (`px == py`), it pushes a dummy marker (e.g., `-1`) onto the stack so that every `union` call corresponds 1-to-1 with a `rollback()` call.

---

### Complete Java Implementation

```java
import java.util.ArrayDeque;
import java.util.Deque;

class RollbackDSU {
    private final int[] par;
    private final int[] size;
    // Each entry stores: {childRoot, parentRoot} (or {-1, -1} if no merge happened)
    private final Deque<int[]> history;

    public RollbackDSU(int n) {
        par = new int[n];
        size = new int[n];
        history = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            par[i] = i;
            size[i] = 1;
        }
    }

    // NO path compression: strictly read-only traversal in O(log N)
    public int find(int x) {
        while (x != par[x]) {
            x = par[x];
        }
        return x;
    }

    // Merges components in O(log N) and records the exact diff
    public boolean union(int x, int y) {
        int px = find(x);
        int py = find(y);

        if (px == py) {
            history.push(new int[]{-1, -1}); // No-op marker
            return false;
        }

        // Ensure px is always the smaller component
        if (size[px] > size[py]) {
            int temp = px;
            px = py;
            py = temp;
        }

        // Record state before mutating
        history.push(new int[]{px, py});

        // Mutate exactly two array slots
        par[px] = py;
        size[py] += size[px];
        return true;
    }

    // Reverts the most recent union() call in O(1)
    public void rollback() {
        if (history.isEmpty()) return;

        int[] last = history.pop();
        int child = last[0];
        int parent = last[1];

        if (child == -1) return; // Last union was a no-op

        // Restore exact prior state
        size[parent] -= size[child];
        par[child] = child;
    }
}

```

---

### Complexity & Use Cases

| Operation | Time Complexity | Why |
| --- | --- | --- |
| **`find(x)`** | $O(\log N)$ | Tree height is bounded by $\log_2 N$ via Union by Size. |
| **`union(x, y)`** | $O(\log N)$ | Dominated by two `find` calls; stack push is $O(1)$. |
| **`rollback()`** | $O(1)$ | Restores two array entries (`par[child]` and `size[parent]`). |

This pattern is the backbone of **Offline Dynamic Connectivity** (answering connectivity queries when edges are both added and deleted over time using a Segment Tree over the time axis) and **Bipartite / Odd-Cycle Rollback** problems.

---

To solve LeetCode 2076 using the **Rollback DSU** we built earlier, you combine the two ideas: tentatively execute the `union()`, run your `isRestricted()` check, and if a restriction is violated, call `rollback()` to undo the merge cleanly in $O(1)$ time without cloning `par[]`.

### Why It Works Safely Here

In your very first attempt, calling `find()` inside `isRestricted()` corrupted the DSU because **path compression** rewired child pointers across the temporary merge.

Because **Rollback DSU disables path compression** (`while (x != par[x]) x = par[x];`), `find()` is strictly **read-only**. Nothing in the tree mutates during `isRestricted()`, so a single `rollback()` restores the exact state before the tentative merge.

---

### Complete Java Implementation (Rollback DSU)

```java
import java.util.ArrayDeque;
import java.util.Deque;

class Solution {
    int[] par;
    int[] size;
    Deque<int[]> history;

    public boolean[] friendRequests(int n, int[][] restrictions, int[][] requests) {
        par = new int[n];
        size = new int[n];
        history = new ArrayDeque<>();

        for (int i = 0; i < n; i++) {
            par[i] = i;
            size[i] = 1;
        }

        boolean[] ans = new boolean[requests.length];

        for (int i = 0; i < requests.length; i++) {
            int f1 = requests[i][0];
            int f2 = requests[i][1];

            // 1. Tentatively merge f1 and f2 (pushes diff onto history stack)
            union(f1, f2);

            // 2. Check all restrictions (safe because find() has NO path compression)
            if (isRestricted(restrictions)) {
                rollback(); // Undo the merge in O(1)
                ans[i] = false;
            } else {
                ans[i] = true;
            }
        }

        return ans;
    }

    // Read-only traversal: O(log N) due to Union by Size
    private int find(int x) {
        while (x != par[x]) {
            x = par[x];
        }
        return x;
    }

    private void union(int x, int y) {
        int px = find(x);
        int py = find(y);

        if (px == py) {
            history.push(new int[]{-1, -1}); // No-op marker
            return;
        }

        // Union by Size: attach smaller tree under larger tree
        if (size[px] > size[py]) {
            int temp = px;
            px = py;
            py = temp;
        }

        history.push(new int[]{px, py});
        par[px] = py;
        size[py] += size[px];
    }

    private void rollback() {
        int[] last = history.pop();
        int child = last[0];
        int parent = last[1];

        if (child == -1) return; // Nothing was merged

        size[parent] -= size[child];
        par[child] = child;
    }

    private boolean isRestricted(int[][] restrictions) {
        for (int[] r : restrictions) {
            if (find(r[0]) == find(r[1])) {
                return true;
            }
        }
        return false;
    }
}

```

---

### How It Compares to Your Original Code & Level 1

| Approach | Space Complexity | Time Complexity | Trade-off |
| --- | --- | --- | --- |
| **Your Original (`par.clone()`)** | $O(N)$ (heavy GC churn) | $O(Q \cdot (N + R \cdot \alpha(N)))$ | Clones entire array on every request |
| **Rollback DSU (Above)** | $O(N + Q)$ | $O(Q \cdot R \cdot \log N)$ | Clean tentative merge + $O(1)$ undo, trades $\alpha(N)$ for $\log N$ |
| **Level 1 (Check Before Merge)** | $O(N)$ | $O(Q \cdot R \cdot \alpha(N))$ | Keeps path compression ($\alpha(N)$) and needs zero rollback |

Notice how close this is to your very first intuition—you originally wanted to set `par[px] = py`, check `isRestricted()`, and revert `par[px]` if it failed. With **Union by Size** and **no path compression**, that exact intuition works cleanly and passes with zero array cloning.