package com.futureold.entity.ai;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;

/** 26.3's Path: the nodes to follow to a target, and whether it reaches it. */
public final class Path {

    private final List<Node> nodes;
    private int nextNodeIndex;
    private final ChunkCoordinates target;
    private final float distToTarget;
    private final boolean reached;

    public Path(List<Node> nodes, ChunkCoordinates target, boolean reached) {
        this.nodes = nodes;
        this.target = target;
        this.distToTarget = nodes.isEmpty() ? Float.MAX_VALUE
            : nodes.get(nodes.size() - 1)
                .distanceManhattan(target.posX, target.posY, target.posZ);
        this.reached = reached;
    }

    public void advance() {
        this.nextNodeIndex++;
    }

    public boolean isDone() {
        return this.nextNodeIndex >= this.nodes.size();
    }

    public Node getEndNode() {
        return this.nodes.isEmpty() ? null : this.nodes.get(this.nodes.size() - 1);
    }

    public Node getNode(int i) {
        return this.nodes.get(i);
    }

    public void truncateNodes(int index) {
        for (int i = this.nodes.size() - 1; i >= index; i--) {
            this.nodes.remove(i);
        }
    }

    public void replaceNode(int index, Node node) {
        this.nodes.set(index, node);
    }

    public int getNodeCount() {
        return this.nodes.size();
    }

    public int getNextNodeIndex() {
        return this.nextNodeIndex;
    }

    /** Where the entity's feet go at a node: the middle of the cells its width takes. */
    public Vec3 getEntityPosAtNode(Entity entity, int index) {
        Node node = this.nodes.get(index);
        double half = (int) (entity.width + 1.0F) * 0.5D;
        return Vec3.createVectorHelper(node.x + half, node.y, node.z + half);
    }

    public Vec3 getNextEntityPos(Entity entity) {
        return getEntityPosAtNode(entity, this.nextNodeIndex);
    }

    public Node getNextNode() {
        return this.nodes.get(this.nextNodeIndex);
    }

    /** The node it comes from (null before the first). */
    public Node getPreviousNode() {
        return this.nextNodeIndex > 0 ? this.nodes.get(this.nextNodeIndex - 1) : null;
    }

    public boolean notStarted() {
        return this.nextNodeIndex <= 0;
    }

    public boolean sameAs(Path path) {
        return path != null && this.nodes.equals(path.nodes);
    }

    public boolean canReach() {
        return this.reached;
    }

    public ChunkCoordinates getTarget() {
        return this.target;
    }

    public float getDistToTarget() {
        return this.distToTarget;
    }
}
