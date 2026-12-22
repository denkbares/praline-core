package de.uniwue.informatik.praline.layouting.layered.algorithm.crossingreduction;

import de.uniwue.informatik.praline.datastructure.graphs.Edge;
import de.uniwue.informatik.praline.datastructure.graphs.Port;
import de.uniwue.informatik.praline.datastructure.graphs.Vertex;
import de.uniwue.informatik.praline.datastructure.utils.PortUtils;
import de.uniwue.informatik.praline.layouting.layered.algorithm.SugiyamaLayouter;
import de.uniwue.informatik.praline.layouting.layered.algorithm.util.SortingOrder;

import java.util.*;

/**
 * Number of crossings between the layers plus the crossings of the arcs within the dummy turning vertices, the
 * latter are not contained in {@link SugiyamaLayouter#countCrossings(SortingOrder)}.
 */
public class CrossingCounter {

    private final SugiyamaLayouter sugy;
    private final SortingOrder orders;

    private CrossingCounter(SugiyamaLayouter sugy, SortingOrder orders) {
        this.sugy = sugy;
        this.orders = orders;
    }

    public static int countAllCrossings(SugiyamaLayouter sugy, SortingOrder orders) {
        CrossingCounter counter = new CrossingCounter(sugy, orders);
        int count = 0;
        for (int rank = 0; rank < orders.getNodeOrder().size(); rank++) {
            count += counter.countAbove(rank);
            for (Vertex vertex : orders.getNodeOrder().get(rank)) {
                count += counter.countWithin(vertex);
            }
        }
        return count;
    }

    private int countAbove(int rank) {
        if (rank < 0 || rank >= orders.getNodeOrder().size() - 1) return 0;
        Map<Port, Integer> positions = new HashMap<>();
        for (Vertex vertex : orders.getNodeOrder().get(rank + 1)) {
            for (Port port : orders.getBottomPortOrder().get(vertex)) {
                positions.put(port, positions.size());
            }
        }
        int[] targets = new int[positions.size() + 16];
        int[] sources = new int[positions.size() + 16];
        int size = 0;
        int source = 0;
        for (Vertex vertex : orders.getNodeOrder().get(rank)) {
            for (Port port : orders.getTopPortOrder().get(vertex)) {
                source++;
                for (Edge edge : port.getEdges()) {
                    Integer target = positions.get(PortUtils.getOtherEndPoint(edge, port));
                    if (target == null) continue;
                    if (size == targets.length) {
                        targets = Arrays.copyOf(targets, 2 * size);
                        sources = Arrays.copyOf(sources, 2 * size);
                    }
                    sources[size] = source;
                    targets[size++] = target;
                }
            }
        }
        int crossings = 0;
        for (int i = 0; i < size; i++) {
            for (int j = i + 1; j < size; j++) {
                if (targets[j] < targets[i] && sources[i] != sources[j]) crossings++;
            }
        }
        return crossings;
    }

    private int countWithin(Vertex vertex) {
        if (!sugy.isDummyTurningNode(vertex)) return 0;
        List<Port> bottom = orders.getBottomPortOrder().get(vertex);
        List<Port> ports = bottom != null && !bottom.isEmpty() ? bottom : orders.getTopPortOrder().get(vertex);
        List<int[]> arcs = new ArrayList<>();
        for (int i = 0; i < ports.size(); i++) {
            int j = ports.indexOf(sugy.getCorrespondingPortAtDummy(ports.get(i)));
            if (j > i) arcs.add(new int[] { i, j });
        }
        int crossings = 0;
        for (int[] a : arcs) {
            for (int[] b : arcs) {
                if (a[0] < b[0] && b[0] < a[1] && a[1] < b[1]) crossings++;
            }
        }
        return crossings;
    }
}
