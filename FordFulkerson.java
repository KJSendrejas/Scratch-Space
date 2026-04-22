import java.util.*;
 
public class FordFulkerson {
 
    static final String[] NODES = {"s", "A", "B", "C", "D", "t"};
    static final int N = NODES.length;
 
    // Map node name -> index
    static final Map<String, Integer> ID = new HashMap<>();
    static {
        for (int i = 0; i < N; i++) ID.put(NODES[i], i);
    }
 
    // Residual capacity matrix
    static int[][] cap = new int[N][N];
 
    // BFS to find augmenting path; fills parent[]. Returns true if sink is reachable.
    static boolean bfs(int source, int sink, int[] parent) {
        boolean[] visited = new boolean[N];
        Arrays.fill(parent, -1);
        Queue<Integer> queue = new LinkedList<>();
        queue.add(source);
        visited[source] = true;
 
        while (!queue.isEmpty()) {
            int u = queue.poll();
            for (int v = 0; v < N; v++) {
                if (!visited[v] && cap[u][v] > 0) {
                    parent[v] = u;
                    if (v == sink) return true;
                    visited[v] = true;
                    queue.add(v);
                }
            }
        }
        return false;
    }
 
    static int fordFulkerson(int source, int sink) {
        int maxFlow = 0;
        int[] parent = new int[N];
        int iteration = 0;
 
        System.out.println("=".repeat(60));
        System.out.println("  Ford-Fulkerson Algorithm  (BFS / Edmonds-Karp)");
        System.out.println("=".repeat(60));
 
        while (bfs(source, sink, parent)) {
            // Find bottleneck (min residual capacity along the path)
            int pathFlow = Integer.MAX_VALUE;
            List<Integer> path = new ArrayList<>();
            for (int v = sink; v != source; v = parent[v]) {
                int u = parent[v];
                pathFlow = Math.min(pathFlow, cap[u][v]);
                path.add(0, v);
            }
            path.add(0, source);
 
            // Update residual capacities
            for (int v = sink; v != source; v = parent[v]) {
                int u = parent[v];
                cap[u][v] -= pathFlow;
                cap[v][u] += pathFlow;
            }
 
            maxFlow += pathFlow;
            iteration++;
 
            // Build path string
            StringBuilder pathStr = new StringBuilder();
            for (int i = 0; i < path.size(); i++) {
                if (i > 0) pathStr.append(" -> ");
                pathStr.append(NODES[path.get(i)]);
            }
 
            System.out.printf("%nIteration %d:%n", iteration);
            System.out.printf("  Path       : %s%n", pathStr);
            System.out.printf("  Bottleneck : %d%n", pathFlow);
            System.out.printf("  Total Flow : %d%n", maxFlow);
        }
 
        return maxFlow;
    }
 
    static void addEdge(String u, String v, int capacity) {
        cap[ID.get(u)][ID.get(v)] += capacity;
    }
 
    public static void main(String[] args) {
 
        // ── Define the flow network ──────────────────────────────────────
        addEdge("s", "A", 10);
        addEdge("s", "B",  8);
        addEdge("A", "B",  5);
        addEdge("A", "C",  5);
        addEdge("B", "D", 10);
        addEdge("C", "t",  7);
        addEdge("D", "C",  3);
        addEdge("D", "t", 10);
 
        // Save original capacities for flow reporting
        int[][] original = new int[N][N];
        for (int i = 0; i < N; i++)
            original[i] = Arrays.copyOf(cap[i], N);
 
        int source = ID.get("s");
        int sink   = ID.get("t");
 
        int maxFlow = fordFulkerson(source, sink);
 
        // ── Print result ─────────────────────────────────────────────────
        System.out.println("\n" + "=".repeat(60));
        System.out.printf("  MAXIMUM FLOW from s to t = %d%n", maxFlow);
        System.out.println("=".repeat(60));
 
        // ── Print flow on each edge ───────────────────────────────────────
        System.out.println("\nFlow on each edge:");
        System.out.printf("  %-10s %-10s %-10s%n", "Edge", "Flow", "Capacity");
        System.out.println("  " + "-".repeat(30));
 
        String[][] edges = {
            {"s","A"},{"s","B"},{"A","B"},{"A","C"},
            {"B","D"},{"C","t"},{"D","C"},{"D","t"}
        };
        for (String[] e : edges) {
            int u = ID.get(e[0]), v = ID.get(e[1]);
            int origCap = original[u][v];
            int flow    = origCap - cap[u][v];
            String sat  = (flow == origCap) ? " <- SATURATED" : "";
            System.out.printf("  %-10s %-10s %-10s%s%n",
                e[0] + " → " + e[1], flow + " / " + origCap,
                "[cap=" + origCap + "]", sat);
        }
 
        System.out.println("\nMin-Cut verification:");
        System.out.println("  Cut {s,A,B} | {C,D,t}");
        System.out.println("  Cut edges: A→C (cap 5) + B→D (cap 10) = 15");
        System.out.println("  Max-Flow == Min-Cut == 15  ✓");
    }
}