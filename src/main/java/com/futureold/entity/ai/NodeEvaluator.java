package com.futureold.entity.ai;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.entity.EntityCreature;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/** 26.3's NodeEvaluator: the cells a path finder may step to, for the mob it is prepared for. */
public abstract class NodeEvaluator {

    protected World world;
    protected AiMob owner;
    protected EntityCreature mob;
    protected final Map<Integer, Node> nodes = new HashMap<>();
    protected int entityWidth;
    protected int entityHeight;
    protected int entityDepth;
    boolean canPassDoors = true;
    boolean canOpenDoors;
    boolean canFloat;
    boolean canWalkOverFences;

    public void prepare(AiMob owner) {
        this.owner = owner;
        this.mob = owner.ai().mob;
        this.world = this.mob.worldObj;
        this.nodes.clear();
        this.entityWidth = MathHelper.floor_float(this.mob.width + 1.0F);
        this.entityHeight = MathHelper.floor_float(this.mob.height + 1.0F);
        this.entityDepth = MathHelper.floor_float(this.mob.width + 1.0F);
    }

    public void done() {
        this.owner = null;
        this.mob = null;
        this.world = null;
    }

    protected float malus(PathType type) {
        return this.owner.ai()
            .getPathfindingMalus(type);
    }

    protected Node getNode(int x, int y, int z) {
        int key = Node.createHash(x, y, z);
        Node node = this.nodes.get(key);
        if (node == null) {
            node = new Node(x, y, z);
            this.nodes.put(key, node);
        }
        return node;
    }

    public abstract Node getStart();

    public Node.Target getTarget(int x, int y, int z) {
        return new Node.Target(getNode(x, y, z));
    }

    public abstract int getNeighbors(Node[] neighbors, Node pos);

    /** What a cell is to the mob (outside a search too: MoveControl asks it of the cell ahead). */
    public abstract PathType getPathType(World world, int x, int y, int z);
}
