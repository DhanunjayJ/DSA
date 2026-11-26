class Solution {
    public int maxEnvelopes(int[][] envelopes) {
        //we fix one dimension and we do lis on the other dimension. 
        //for the tie to break when the same wdith is there we 
        // sort the height in decending order. 
        Arrays.sort(envelopes,(a,b) -> {
            if(a[0]==b[0]){
                return Integer.compare(b[1],a[1]);
            }
            return Integer.compare(a[0],b[0]);
        });
        int n = envelopes.length;
        int [] lis = new int[n];
        Arrays.fill(lis,1);
        int len = 0;
        for(int i=0;i<n;i++){
            int low = 0;
            int high = len;
            while(low<high){
                int mid = (low+high)/2;
                int val = lis[mid];
                if(envelopes[val][1]>=envelopes[i][1]){
                    high = mid;
                }else{
                    low = mid+1;
                }
            }
            lis[low] = i;
            if(low==len) len++;
        }
        return len;
    }
}