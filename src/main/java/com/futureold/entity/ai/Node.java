package com.futureold.entity.ai;

import net.minecraft.util.MathHelper;

/** 26.3's Node: a cell of a path and its A* costs. */
public class Node {

    public final int x;
    public final int y;
    public final int z;
    private final int hash;
    public int heapIdx = -1;
    public float g;
    public float h;
    public float f;
    public Node cameFrom;
    public boolean closed;
    public float walkedDistance;
    public float costMalus;
    public PathType type = PathType.BLOCKED;

    public Node(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.hash = createHash(x, y, z);
    }

    public Node cloneAndMove(int x, int y, int z) {
        Node node = new Node(x, y, z);
        node.heapIdx = this.heapIdx;
        node.g = this.g;
        node.h = this.h;
        node.f = this.f;
        node.cameFrom = this.cameFrom;
        node.closed = this.closed;
        node.walkedDistance = this.walkedDistance;
        node.costMalus = this.costMalus;
        node.type = this.type;
        return node;
    }

    public static int createHash(int x, int y, int z) {
        return y & 0xFF | (x & 32767) << 8 | (z & 32767) << 24 | (x < 0 ? Integer.MIN_VALUE : 0) | (z < 0 ? 32768 : 0);
    }

    public float distanceTo(Node to) {
        float xd = to.x - this.x;
        float yd = to.y - this.y;
        float zd = to.z - this.z;
        return MathHelper.sqrt_float(xd * xd + yd * yd + zd * zd);
    }

    public float distanceToXZ(Node to) {
        float xd = to.x - this.x;
        float zd = to.z - this.z;
        return MathHelper.sqrt_float(xd * xd + zd * zd);
    }

    public float distanceToSqr(Node to) {
        float xd = to.x - this.x;
        float yd = to.y - this.y;
        float zd = to.z - this.z;
        return xd * xd + yd * yd + zd * zd;
    }

    public float distanceManhattan(Node to) {
        return Math.abs(to.x - this.x) + Math.abs(to.y - this.y) + Math.abs(to.z - this.z);
    }

    public float distanceManhattan(int x, int y, int z) {
        return Math.abs(x - this.x) + Math.abs(y - this.y) + Math.abs(z - this.z);
    }

    public boolean inOpenSet() {
        return this.heapIdx >= 0;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Node)) {
            return false;
        }
        Node no = (Node) o;
        return this.hash == no.hash && this.x == no.x && this.y == no.y && this.z == no.z;
    }

    @Override
    public int hashCode() {
        return this.hash;
    }

    /** 26.3's Target: a node to reach, with the closest node the search came to. */
    public static class Target extends Node {

        private float bestHeuristic = Float.MAX_VALUE;
        private Node bestNode;
        private boolean reached;

        public Target(Node node) {
            super(node.x, node.y, node.z);
        }

        public void updateBest(float heuristic, Node node) {
            if (heuristic < this.bestHeuristic) {
                this.bestHeuristic = heuristic;
                this.bestNode = node;
            }
        }

        public Node getBestNode() {
            return this.bestNode;
        }

        public void setReached() {
            this.reached = true;
        }
    }

    /** 26.3's BinaryHeap: the open set, by f. */
    static final class Heap {

        private Node[] heap = new Node[128];
        private int size;

        void insert(Node node) {
            if (node.heapIdx >= 0) {
                throw new IllegalStateException("OW KNOWS!");
            }
            if (this.size == this.heap.length) {
                Node[] grown = new Node[this.size << 1];
                System.arraycopy(this.heap, 0, grown, 0, this.size);
                this.heap = grown;
            }
            this.heap[this.size] = node;
            node.heapIdx = this.size;
            upHeap(this.size++);
        }

        void clear() {
            this.size = 0;
        }

        Node pop() {
            Node popped = this.heap[0];
            this.heap[0] = this.heap[--this.size];
            this.heap[this.size] = null;
            if (this.size > 0) {
                downHeap(0);
            }
            popped.heapIdx = -1;
            return popped;
        }

        void changeCost(Node node, float cost) {
            float old = node.f;
            node.f = cost;
            if (cost < old) {
                upHeap(node.heapIdx);
            } else {
                downHeap(node.heapIdx);
            }
        }

        boolean isEmpty() {
            return this.size == 0;
        }

        private void upHeap(int idx) {
            Node node = this.heap[idx];
            float cost = node.f;
            while (idx > 0) {
                int parentIdx = idx - 1 >> 1;
                Node parent = this.heap[parentIdx];
                if (!(cost < parent.f)) {
                    break;
                }
                this.heap[idx] = parent;
                parent.heapIdx = idx;
                idx = parentIdx;
            }
            this.heap[idx] = node;
            node.heapIdx = idx;
        }

        private void downHeap(int idx) {
            Node node = this.heap[idx];
            float cost = node.f;
            while (true) {
                int leftIdx = 1 + (idx << 1);
                int rightIdx = leftIdx + 1;
                if (leftIdx >= this.size) {
                    break;
                }
                Node left = this.heap[leftIdx];
                Node right = rightIdx >= this.size ? null : this.heap[rightIdx];
                float rightCost = right == null ? Float.POSITIVE_INFINITY : right.f;
                if (left.f < rightCost) {
                    if (!(left.f < cost)) {
                        break;
                    }
                    this.heap[idx] = left;
                    left.heapIdx = idx;
                    idx = leftIdx;
                } else {
                    if (!(rightCost < cost)) {
                        break;
                    }
                    this.heap[idx] = right;
                    right.heapIdx = idx;
                    idx = rightIdx;
                }
            }
            this.heap[idx] = node;
            node.heapIdx = idx;
        }
    }
}
