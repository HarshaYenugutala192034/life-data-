package model;

import util.DynamicArray;
import util.JsonWriter;

public class PipelineGraph {
    public static class EdgeDef {
        public final int from;
        public final int to;
        public final int capacity;
        public final int cost;

        public EdgeDef(int from, int to, int capacity, int cost) {
            this.from = from;
            this.to = to;
            this.capacity = capacity;
            this.cost = cost;
        }

        public String toJson() {
            return "{\"from\":" + from + ",\"to\":" + to
                    + ",\"capacity\":" + capacity + ",\"cost\":" + cost + "}";
        }
    }

    public final int nodeCount;
    public final String[] labels;
    public final int source;
    public final int sink;
    public final DynamicArray<EdgeDef> edges;

    public PipelineGraph(int nodeCount, String[] labels, int source, int sink, DynamicArray<EdgeDef> edges) {
        this.nodeCount = nodeCount;
        this.labels = labels;
        this.source = source;
        this.sink = sink;
        this.edges = edges;
    }

    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"nodeCount\":").append(nodeCount)
          .append(",\"labels\":").append(JsonWriter.stringArray(labels))
          .append(",\"source\":").append(source)
          .append(",\"sink\":").append(sink)
          .append(",\"edges\":[");
        for (int i = 0; i < edges.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(edges.get(i).toJson());
        }
        return sb.append("]}").toString();
    }
}
