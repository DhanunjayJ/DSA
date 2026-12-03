class Solution {
    public int[] sortItems(int n, int m, int[] group, List<List<Integer>> beforeItems) {
        int[] ans = new int[n];
        //build group dependency.
        //then do solve the internal group.
        //based on the depenency. 
        //is solvable then got to next.
        //if cycle then return null. 
        //to remove dependency between the -1 group. 
        int nextGroupId = m;
        for (int i = 0; i < group.length; i++) {
            //to elimate the -1 group and easy indexexing. 
            if(group[i]==-1) group[i] = nextGroupId++;
        }
        int maxGroup = nextGroupId-1;
        //  for(int i : group) IO.print(i);
        List<Set<Integer>> groupDependency = new ArrayList<>();
        List<List<Integer>> adj = new ArrayList<>();

        for (int i = 0; i <= maxGroup; i++) {
            groupDependency.add(new HashSet<>());
        }
        for (int i = 0; i < n; i++) {
            adj.add(new ArrayList<>());
        }

        int[] indegree = new int[n];
        int grpIndegree[] = new int[maxGroup + 1];

        for (int i = 0; i < n; i++) {
            for (int bef : beforeItems.get(i)) {
                int groupBef = group[bef];
                int currentGroup = group[i];

                int currEle = i;
                int befEle = bef;

                adj.get(befEle).add(currEle);
                indegree[currEle]++;

                //add only when this is not the same group. 
                if (groupBef != currentGroup && groupDependency.get(groupBef).add(currentGroup))
                grpIndegree[currentGroup]++;
            }
        }

        HashMap<Integer, List<Integer>> grpToItem = new HashMap<>();

        for (int i = 0; i < n; i++) {
            grpToItem.computeIfAbsent(group[i], k -> new ArrayList<>()).add(i);
        }

        //  for(int i=0;i<=maxGroup;i++){
        //     IO.println("group "+i);
        //     IO.println("indegree "+grpIndegree[i]);
        //     for(int j : groupDependency.get(i)){
        //         IO.print(j+" ");
        //     }
        //     IO.println();
        //  }

        //  for(int i=0;i<n;i++){
        //     IO.println("ele "+i);
        //     IO.println("indegree "+indegree[i]);
        //     for(int j : adj.get(i)){
        //         IO.print(j+" ");
        //     }
        //     IO.println();
        //  }

        //  for(int key : grpToItem.keySet()){
        //     IO.println(key+" group");
        //     for(int val : grpToItem.get(key)){
        //         IO.print(val +" ");
        //     }
        //     IO.println();
        //  }

        Queue<Integer> gq = new LinkedList<>();
        for (int i = 0; i <= maxGroup; i++) {
            if (grpIndegree[i] == 0)
                gq.add(i);
        }

        int idx = 0;
        int visGroups = 0;
        while (!gq.isEmpty()) {
            int gRem = gq.remove();
            visGroups++;
            {
                List<Integer> items = grpToItem.getOrDefault(gRem,new ArrayList<>());
                Queue<Integer> iq = new LinkedList<>();
                for (int item : items) {
                    if (indegree[item] == 0)
                        iq.add(item);
                }
                int visNodes = 0;
                while (!iq.isEmpty()) {
                    int iRem = iq.remove();
                    ans[idx++] = iRem;
                    visNodes ++;
                    for(int nbr : adj.get(iRem)){
                        indegree[nbr]--;
                        if(indegree[nbr]==0 && group[nbr]==group[iRem]){
                            iq.add(nbr);
                        }
                    }
                }
                //there is a cycle 
                // IO.println("visited Nodes " +visNodes+" items Size "+items.size());
                if(visNodes!=items.size()) return new int[]{};
            }
            for(int nbr : groupDependency.get(gRem)){
                grpIndegree[nbr]--;
                if(grpIndegree[nbr]==0){
                    gq.add(nbr);
                }
            }
        }
        //there is a cycle betweent the groups. 
        // IO.println("visited Nodes " +visNodes+" items Size "+items.size());
        // IO.println(visGroups);
        // IO.println(maxGroup);
        if(visGroups!=maxGroup+1) return new int[]{};

        return ans;
    }
}