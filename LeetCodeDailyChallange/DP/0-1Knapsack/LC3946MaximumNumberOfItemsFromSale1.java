class Solution {
    public int maximumSaleItems(int[][] items, int budget) {
        int n = items.length;
        int [] free = new int[n];
        int minPrice = 150001;
        for(int i=0;i<n;i++){
            for(int j=0;j<n;j++){
                if(i!=j && items[j][0]%items[i][0]==0){
                    free[i]++;
                }
            }
            minPrice = Math.min(minPrice,items[i][1]);
        }
        int [] dp = new int[budget+1]; //dp[i] = maximum copies we can get with budget [i];
        dp[0]=0;
        for(int i=0;i<n;i++){
            for(int j=budget;j>=items[i][1];j--){
                dp[j] = Math.max(dp[j-items[i][1]]+free[i]+1,dp[j]);
            }
        }
        int ans = dp[budget];
        //for each budget what is the maximum number of items we can buy. 
        for(int b=minPrice;b<budget;b++){
            int remAmount = budget-b;
            ans = Math.max(ans,dp[b]+remAmount/minPrice);
        }
        return ans;
    }
}