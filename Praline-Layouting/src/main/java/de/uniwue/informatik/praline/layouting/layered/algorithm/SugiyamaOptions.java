package de.uniwue.informatik.praline.layouting.layered.algorithm;

/**
 * Optional improvements of the {@link SugiyamaLayouter}. By default all of them are switched off, use
 * {@link #allImprovements(long)} to switch on all of them.
 */
public class SugiyamaOptions {

    private boolean keepPortOrder;
    private boolean sweepWithGroups;
    private boolean alignMaxStraight;
    private boolean multiEdgePortsFromOnePoint;
    private boolean compactHeight;
    private int finalIterations = 1;
    private long timeLimitMillis = Long.MAX_VALUE;
    private long startNanos = System.nanoTime();

    /**
     * @param timeLimitMillis see {@link #setTimeLimit(long)}
     */
    public static SugiyamaOptions allImprovements(long timeLimitMillis) {
        SugiyamaOptions options = new SugiyamaOptions();
        options.setKeepPortOrder(true);
        options.setSweepWithGroups(true);
        options.setAlignMaxStraight(true);
        options.setMultiEdgePortsFromOnePoint(true);
        options.setCompactHeight(true);
        options.setFinalIterations(5);
        options.setTimeLimit(timeLimitMillis);
        return options;
    }

    public boolean isKeepPortOrder() {
        return keepPortOrder;
    }

    /**
     * Ports of ordered port groups that are replaced or moved to the other side temporarily return to their former
     * position. Otherwise they are appended to the end of their group, which destroys the given order.
     */
    public void setKeepPortOrder(boolean keepPortOrder) {
        this.keepPortOrder = keepPortOrder;
    }

    public boolean isSweepWithGroups() {
        return sweepWithGroups;
    }

    /**
     * The sweeps of the crossing minimization regard port groups and their fixed orders. Otherwise all ports of a
     * vertex are sorted freely during the sweeps and the constraints are only enforced afterwards.
     */
    public void setSweepWithGroups(boolean sweepWithGroups) {
        this.sweepWithGroups = sweepWithGroups;
    }

    public boolean isAlignMaxStraight() {
        return alignMaxStraight;
    }

    /**
     * Align as many edge parts as possible (weighted by the bends they save) instead of taking them first come first
     * served.
     */
    public void setAlignMaxStraight(boolean alignMaxStraight) {
        this.alignMaxStraight = alignMaxStraight;
    }

    public boolean isMultiEdgePortsFromOnePoint() {
        return multiEdgePortsFromOnePoint;
    }

    /**
     * All edges of a port with multiple edges start at the same point of it. One goes straight on, the others leave
     * sideways right there, slightly slanted. The vertex gets wide enough for them.
     */
    public void setMultiEdgePortsFromOnePoint(boolean multiEdgePortsFromOnePoint) {
        this.multiEdgePortsFromOnePoint = multiEdgePortsFromOnePoint;
    }

    public boolean isCompactHeight() {
        return compactHeight;
    }

    /**
     * Removed dummy layers do not leave their space behind, and layers that consist of dummies only (e.g. the junctions
     * of hyperedges) are placed closer to their neighbors.
     */
    public void setCompactHeight(boolean compactHeight) {
        this.compactHeight = compactHeight;
    }

    public int getFinalIterations() {
        return finalIterations;
    }

    /**
     * Number of runs of the final crossing minimization phase, from which the best one is used.
     */
    public void setFinalIterations(int finalIterations) {
        this.finalIterations = finalIterations;
    }

    /**
     * No additional run of the final crossing minimization phase is started once this time has passed since now.
     */
    public void setTimeLimit(long millis) {
        this.startNanos = System.nanoTime();
        this.timeLimitMillis = millis;
    }

    public boolean isTimeLimitReached() {
        return (System.nanoTime() - startNanos) / 1_000_000 >= timeLimitMillis;
    }
}
