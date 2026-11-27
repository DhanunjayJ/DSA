class Solution {
  public int maxHeight(int[] height, int[] width, int[] length) {
    // Code here
    List<int[]> boxes = new ArrayList<>();

    int n = height.length;

    for (int i = 0; i < n; i++) {
      int h = height[i];
      int w = width[i];
      int l = length[i];
      boxes.add(new int[] {Math.min(h, w), Math.max(h, w), l});
      boxes.add(new int[] {Math.min(l, w), Math.max(l, w), h});
      boxes.add(new int[] {Math.min(h, l), Math.max(h, l), w});
    }

    Collections.sort(boxes,
                     (a, b) -> Long.compare((long)b[0] * b[1], (long)a[0] * a[1]));

    int m = boxes.size();
    int[] dp = new int[m];
    int maxStackHeight = 0;

    for (int i = 0; i < m; i++) {
      int currW = boxes.get(i)[0];
      int currL = boxes.get(i)[1];
      int currH = boxes.get(i)[2];

      dp[i] = currH;

      for (int j = i - 1; j >= 0; j--) {
        int prevW = boxes.get(j)[0];
        int prevL = boxes.get(j)[1];
        if(prevW>currW && prevL>currL){
            dp[i] = Math.max(dp[i],dp[j]+currH);
        }
      }
      maxStackHeight = Math.max(dp[i],maxStackHeight);
    }
    
    return maxStackHeight;
  }
}