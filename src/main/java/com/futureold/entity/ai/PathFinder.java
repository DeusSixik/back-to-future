package com.futureold.entity.ai;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.util.ChunkCoordinates;

/** 26.3's PathFinder: A* over the node evaluator's cells, its heuristic weighed 1.5. */
public class PathFinder {

    private final Node[] neighbors = new Node[32];
    private int maxVisitedNodes;
    private final NodeEvaluator nodeEvaluator;
    private final Node.Heap openSet = new Node.Heap();

    public PathFinder(NodeEvaluator nodeEvaluator, int maxVisitedNodes) {
        this.nodeEvaluator = nodeEvaluator;
        this.maxVisitedNodes = maxVisitedNodes;
    }

    /** PathFinder.distance between nodes (the warden's: across only). */
    protected float distance(Node from, Node to) {
        return from.distanceTo(to);
    }

    public void setMaxVisitedNodes(int maxVisitedNodes) {
        this.maxVisitedNodes = maxVisitedNodes;
    }

    public Path findPath(AiMob mob, Set<ChunkCoordinates> targets, float maxPathLength, int reachRange,
        float maxVisitedNodesMultiplier) {
        this.openSet.clear();
        this.nodeEvaluator.prepare(mob);
        Node from = this.nodeEvaluator.getStart();
        if (from == null) {
            return null;
        }
        Map<Node.Target, ChunkCoordinates> tos = new LinkedHashMap<>();
        for (ChunkCoordinates pos : targets) {
            tos.put(this.nodeEvaluator.getTarget(pos.posX, pos.posY, pos.posZ), pos);
        }
        Path path = findPath(from, tos, maxPathLength, reachRange, maxVisitedNodesMultiplier);
        this.nodeEvaluator.done();
        return path;
    }

    private Path findPath(Node from, Map<Node.Target, ChunkCoordinates> targetMap, float maxPathLength, int reachRange,
        float maxVisitedNodesMultiplier) {
        Set<Node.Target> targets = targetMap.keySet();
        from.g = 0.0F;
        from.h = getBestH(from, targets);
        from.f = from.h;
        this.openSet.clear();
        this.openSet.insert(from);
        int count = 0;
        Set<Node.Target> reachedTargets = new HashSet<>();
        int maxVisitedNodesAdjusted = (int) (this.maxVisitedNodes * maxVisitedNodesMultiplier);
        while (!this.openSet.isEmpty()) {
            if (++count >= maxVisitedNodesAdjusted) {
                break;
            }
            Node current = this.openSet.pop();
            current.closed = true;
            for (Node.Target target : targets) {
                if (current.distanceManhattan(target) <= reachRange) {
                    target.setReached();
                    reachedTargets.add(target);
                }
            }
            if (!reachedTargets.isEmpty()) {
                break;
            }
            if (!(current.distanceTo(from) >= maxPathLength)) {
                int neighborCount = this.nodeEvaluator.getNeighbors(this.neighbors, current);
                for (int i = 0; i < neighborCount; i++) {
                    Node neighbor = this.neighbors[i];
                    float distance = distance(current, neighbor);
                    neighbor.walkedDistance = current.walkedDistance + distance;
                    float tentativeGScore = current.g + distance + neighbor.costMalus;
                    if (neighbor.walkedDistance < maxPathLength
                        && (!neighbor.inOpenSet() || tentativeGScore < neighbor.g)) {
                        neighbor.cameFrom = current;
                        neighbor.g = tentativeGScore;
                        neighbor.h = getBestH(neighbor, targets) * 1.5F;
                        if (neighbor.inOpenSet()) {
                            this.openSet.changeCost(neighbor, neighbor.g + neighbor.h);
                        } else {
                            neighbor.f = neighbor.g + neighbor.h;
                            this.openSet.insert(neighbor);
                        }
                    }
                }
            }
        }
        // The shortest path to a reached target, else the one ending nearest a target (then the shortest)
        Path best = null;
        boolean reached = !reachedTargets.isEmpty();
        for (Node.Target t : reached ? reachedTargets : targets) {
            Path p = reconstructPath(t.getBestNode(), targetMap.get(t), reached);
            if (best == null || (reached ? p.getNodeCount() < best.getNodeCount()
                : p.getDistToTarget() < best.getDistToTarget()
                    || p.getDistToTarget() == best.getDistToTarget() && p.getNodeCount() < best.getNodeCount())) {
                best = p;
            }
        }
        return best;
    }

    private float getBestH(Node from, Set<Node.Target> targets) {
        float bestH = Float.MAX_VALUE;
        for (Node.Target target : targets) {
            float h = from.distanceTo(target);
            target.updateBest(h, from);
            bestH = Math.min(h, bestH);
        }
        return bestH;
    }

    private Path reconstructPath(Node closest, ChunkCoordinates target, boolean reached) {
        List<Node> nodes = new ArrayList<>();
        Node node = closest;
        nodes.add(0, closest);
        while (node.cameFrom != null) {
            node = node.cameFrom;
            nodes.add(0, node);
        }
        return new Path(nodes, target, reached);
    }
}
