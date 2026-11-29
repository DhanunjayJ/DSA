class Solution {
    int [] par;
    int [][] rest;
    public boolean[] friendRequests(int n, int[][] restrictions, int[][] requests) {
        par = new int[n];
        for(int i=0;i<n;i++){
            par[i] = i;
        }
        rest = restrictions;
        boolean [] ans = new boolean[requests.length];
        for(int i=0;i<requests.length;i++){
            int f1  = requests[i][0];
            int f2 = requests[i][1];
            ans[i] = union(f1,f2);
        }
        return ans;
    }
    public int find(int x){
        if(x==par[x]) return x;
        return par[x] = find(par[x]);
    }
    public boolean union(int x,int y){
        int px = find(x);
        int py = find(y);
        if(px==py) return true;
        int [] tempPar = par.clone();
        if(px!=py){
            par[px] = py;
            if(isRestricted()){
                par = tempPar;
                return false;
            }
        }
        return true;
    }
    public boolean isRestricted(){
        for(int r=0;r<rest.length;r++){
            int f1 = rest[r][0];
            int f2 = rest[r][1];
            if(find(f1)==find(f2)){
                return true;
            }
        }
        return false;
    }
}