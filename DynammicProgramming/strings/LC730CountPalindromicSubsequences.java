class Solution {

    long [][] dp;
    int [] prev;
    int [] next;
    int MOD = 1_000_000_007;

    public int countPalindromicSubsequences(String s) {

        int n = s.length();

        dp = new long[n][n];
        prev = new int[n];
        next = new int[n];

        for(int i=0;i<n;i++) Arrays.fill(dp[i],-1);

        int [] ls = new int[4];

        Arrays.fill(ls,-1);
        for(int i=0;i<n;i++){
            int c = s.charAt(i)-'a';
            prev[i] = ls[c];
            ls[c] = i;
        }

        Arrays.fill(ls,n);
        for(int i=n-1;i>=0;i--){
            int c = s.charAt(i)-'a';
            next[i]=ls[c];
            ls[c] = i;
        }

        return (int)solve(s,0,n-1);
    }

    public long solve(String s,int i,int j){

        if(i>j) return 0;

        if(i==j) return 1;

        if(dp[i][j]!=-1) return dp[i][j];

        long ans = 0;

        if(s.charAt(i)!=s.charAt(j)){
            ans = solve(s,i+1,j) + solve(s,i,j-1) - solve(s,i+1,j-1);
        }else{
            int low = next[i];
            int high = prev[j];
            if(low>high){
                ans = 2*solve(s,i+1,j-1) + 2;
            }else if(low==high){
                ans = 2*solve(s,i+1,j-1)+1;
            }else{
                ans = 2*solve(s,i+1,j-1) - solve(s,low+1,high-1);
            }
        }

        return dp[i][j] = ((ans+MOD)%MOD);
    }
}


//bottom up

class Solution {

    long[][] dp;
    int[] prev;
    int[] next;
    int MOD = 1_000_000_007;

    public int countPalindromicSubsequences(String s) {

        int n = s.length();

        dp = new long[n][n];
        prev = new int[n];
        next = new int[n];

        int[] ls = new int[4];

        Arrays.fill(ls, -1);
        for (int i = 0; i < n; i++) {
            int c = s.charAt(i) - 'a';
            prev[i] = ls[c];
            ls[c] = i;
        }

        Arrays.fill(ls, n);
        for (int i = n - 1; i >= 0; i--) {
            int c = s.charAt(i) - 'a';
            next[i] = ls[c];
            ls[c] = i;
        }

        for (int i = 0; i < n; i++) {
            dp[i][i] = 1;
        }

        for (int len = 2; len <= n; len++) {
            for (int i = 0; i <= n - len; i++) {
                int j = i + len - 1;
                long ans = 0;
                if (s.charAt(i) != s.charAt(j)) {
                    ans = dp[i+1][j] +  dp[i][j-1] - dp[i+1][j-1];
                } else {
                    int low = next[i];
                    int high = prev[j];
                    if (low > high) {
                        ans = 2 *  dp[i+1][j-1] + 2;
                    } else if (low == high) {
                        ans = 2 *  dp[i+1][j-1] + 1;
                    } else {
                        ans = 2 *  dp[i+1][j-1] -  dp[low+1][high-1];
                    }
                }
                dp[i][j] = (ans+MOD)%MOD;
            }
        }
        return (int) dp[0][n-1];
    }
}