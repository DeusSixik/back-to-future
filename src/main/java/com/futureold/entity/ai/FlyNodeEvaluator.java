package com.futureold.entity.ai;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityCreature;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * 26.3's FlyNodeEvaluator (with what it takes from WalkNodeEvaluator and NodeEvaluator): the 26 neighbors of a cell,
 * the diagonal ones only past open sides, each cell's type for the mob's size and its malus.
 */
public class FlyNodeEvaluator {

    private final Map<Long, PathType> pathTypeByPosCache = new HashMap<>();
    private final Map<Integer, Node> nodes = new HashMap<>();
    private World world;
    private AiMob owner;
    private EntityCreature mob;
    private int entityWidth;
    private int entityHeight;
    private int entityDepth;
    private int mobX;
    private int mobY;
    private int mobZ;
    boolean canPassDoors = true;
    boolean canOpenDoors;
    boolean canFloat;

    public void prepare(AiMob owner) {
        this.owner = owner;
        this.mob = owner.ai().mob;
        this.world = this.mob.worldObj;
        this.nodes.clear();
        this.pathTypeByPosCache.clear();
        this.entityWidth = MathHelper.floor_float(this.mob.width + 1.0F);
        this.entityHeight = MathHelper.floor_float(this.mob.height + 1.0F);
        this.entityDepth = MathHelper.floor_float(this.mob.width + 1.0F);
        this.mobX = MathHelper.floor_double(this.mob.posX);
        this.mobY = MathHelper.floor_double(this.mob.posY);
        this.mobZ = MathHelper.floor_double(this.mob.posZ);
    }

    public void done() {
        this.pathTypeByPosCache.clear();
        this.owner = null;
        this.mob = null;
        this.world = null;
    }

    private float malus(PathType type) {
        return this.owner.ai()
            .getPathfindingMalus(type);
    }

    private Node getNode(int x, int y, int z) {
        int key = Node.createHash(x, y, z);
        Node node = this.nodes.get(key);
        if (node == null) {
            node = new Node(x, y, z);
            this.nodes.put(key, node);
        }
        return node;
    }

    public Node getStart() {
        int sx = MathHelper.floor_double(this.mob.posX);
        int sz = MathHelper.floor_double(this.mob.posZ);
        int startY;
        if (this.canFloat && this.mob.isInWater()) {
            startY = MathHelper.floor_double(this.mob.posY);
            while (this.world.getBlock(sx, startY, sz)
                .getMaterial() == Material.water) {
                startY++;
            }
        } else {
            startY = MathHelper.floor_double(this.mob.posY + 0.5D);
        }
        if (!canStartAt(sx, startY, sz)) {
            for (int[] p : startCandidates()) {
                if (canStartAt(p[0], p[1], p[2])) {
                    return getStartNode(p[0], p[1], p[2]);
                }
            }
        }
        return getStartNode(sx, startY, sz);
    }

    private Node getStartNode(int x, int y, int z) {
        Node node = getNode(x, y, z);
        node.type = getCachedPathType(x, y, z);
        node.costMalus = malus(node.type);
        return node;
    }

    private boolean canStartAt(int x, int y, int z) {
        return malus(getCachedPathType(x, y, z)) >= 0.0F;
    }

    /** iteratePathfindingStartNodeCandidatePositions: the box's corners, or 10 cells of it grown to 1.1 if small. */
    private List<int[]> startCandidates() {
        AxisAlignedBB bb = this.mob.boundingBox;
        List<int[]> out = new ArrayList<>();
        double sx = bb.maxX - bb.minX;
        double sy = bb.maxY - bb.minY;
        double sz = bb.maxZ - bb.minZ;
        if ((sx + sy + sz) / 3.0D >= 1.0D) {
            out.add(new int[] { MathHelper.floor_double(bb.minX), this.mobY, MathHelper.floor_double(bb.minZ) });
            out.add(new int[] { MathHelper.floor_double(bb.minX), this.mobY, MathHelper.floor_double(bb.maxZ) });
            out.add(new int[] { MathHelper.floor_double(bb.maxX), this.mobY, MathHelper.floor_double(bb.minZ) });
            out.add(new int[] { MathHelper.floor_double(bb.maxX), this.mobY, MathHelper.floor_double(bb.maxZ) });
            return out;
        }
        double px = Math.max(0.0D, 1.1F - sx);
        double py = Math.max(0.0D, 1.1F - sy);
        double pz = Math.max(0.0D, 1.1F - sz);
        int x0 = MathHelper.floor_double(bb.minX - px);
        int y0 = MathHelper.floor_double(bb.minY - py);
        int z0 = MathHelper.floor_double(bb.minZ - pz);
        int x1 = MathHelper.floor_double(bb.maxX + px);
        int y1 = MathHelper.floor_double(bb.maxY + py);
        int z1 = MathHelper.floor_double(bb.maxZ + pz);
        java.util.Random r = this.mob.getRNG();
        for (int i = 0; i < 10; i++) {
            out.add(
                new int[] { x0 + r.nextInt(x1 - x0 + 1), y0 + r.nextInt(y1 - y0 + 1), z0 + r.nextInt(z1 - z0 + 1) });
        }
        return out;
    }

    public Node.Target getTarget(int x, int y, int z) {
        return new Node.Target(getNode(x, y, z));
    }

    public int getNeighbors(Node[] neighbors, Node pos) {
        int count = 0;
        Node south = findAcceptedNode(pos.x, pos.y, pos.z + 1);
        if (isOpen(south)) {
            neighbors[count++] = south;
        }
        Node west = findAcceptedNode(pos.x - 1, pos.y, pos.z);
        if (isOpen(west)) {
            neighbors[count++] = west;
        }
        Node east = findAcceptedNode(pos.x + 1, pos.y, pos.z);
        if (isOpen(east)) {
            neighbors[count++] = east;
        }
        Node north = findAcceptedNode(pos.x, pos.y, pos.z - 1);
        if (isOpen(north)) {
            neighbors[count++] = north;
        }
        Node up = findAcceptedNode(pos.x, pos.y + 1, pos.z);
        if (isOpen(up)) {
            neighbors[count++] = up;
        }
        Node down = findAcceptedNode(pos.x, pos.y - 1, pos.z);
        if (isOpen(down)) {
            neighbors[count++] = down;
        }
        Node southUp = findAcceptedNode(pos.x, pos.y + 1, pos.z + 1);
        if (isOpen(southUp) && hasMalus(south) && hasMalus(up)) {
            neighbors[count++] = southUp;
        }
        Node westUp = findAcceptedNode(pos.x - 1, pos.y + 1, pos.z);
        if (isOpen(westUp) && hasMalus(west) && hasMalus(up)) {
            neighbors[count++] = westUp;
        }
        Node eastUp = findAcceptedNode(pos.x + 1, pos.y + 1, pos.z);
        if (isOpen(eastUp) && hasMalus(east) && hasMalus(up)) {
            neighbors[count++] = eastUp;
        }
        Node northUp = findAcceptedNode(pos.x, pos.y + 1, pos.z - 1);
        if (isOpen(northUp) && hasMalus(north) && hasMalus(up)) {
            neighbors[count++] = northUp;
        }
        Node southDown = findAcceptedNode(pos.x, pos.y - 1, pos.z + 1);
        if (isOpen(southDown) && hasMalus(south) && hasMalus(down)) {
            neighbors[count++] = southDown;
        }
        Node westDown = findAcceptedNode(pos.x - 1, pos.y - 1, pos.z);
        if (isOpen(westDown) && hasMalus(west) && hasMalus(down)) {
            neighbors[count++] = westDown;
        }
        Node eastDown = findAcceptedNode(pos.x + 1, pos.y - 1, pos.z);
        if (isOpen(eastDown) && hasMalus(east) && hasMalus(down)) {
            neighbors[count++] = eastDown;
        }
        Node northDown = findAcceptedNode(pos.x, pos.y - 1, pos.z - 1);
        if (isOpen(northDown) && hasMalus(north) && hasMalus(down)) {
            neighbors[count++] = northDown;
        }
        Node northEast = findAcceptedNode(pos.x + 1, pos.y, pos.z - 1);
        if (isOpen(northEast) && hasMalus(north) && hasMalus(east)) {
            neighbors[count++] = northEast;
        }
        Node southEast = findAcceptedNode(pos.x + 1, pos.y, pos.z + 1);
        if (isOpen(southEast) && hasMalus(south) && hasMalus(east)) {
            neighbors[count++] = southEast;
        }
        Node northWest = findAcceptedNode(pos.x - 1, pos.y, pos.z - 1);
        if (isOpen(northWest) && hasMalus(north) && hasMalus(west)) {
            neighbors[count++] = northWest;
        }
        Node southWest = findAcceptedNode(pos.x - 1, pos.y, pos.z + 1);
        if (isOpen(southWest) && hasMalus(south) && hasMalus(west)) {
            neighbors[count++] = southWest;
        }
        Node northEastUp = findAcceptedNode(pos.x + 1, pos.y + 1, pos.z - 1);
        if (isOpen(northEastUp) && hasMalus(northEast) && hasMalus(north) && hasMalus(east) && hasMalus(up)
            && hasMalus(northUp) && hasMalus(eastUp)) {
            neighbors[count++] = northEastUp;
        }
        Node southEastUp = findAcceptedNode(pos.x + 1, pos.y + 1, pos.z + 1);
        if (isOpen(southEastUp) && hasMalus(southEast) && hasMalus(south) && hasMalus(east) && hasMalus(up)
            && hasMalus(southUp) && hasMalus(eastUp)) {
            neighbors[count++] = southEastUp;
        }
        Node northWestUp = findAcceptedNode(pos.x - 1, pos.y + 1, pos.z - 1);
        if (isOpen(northWestUp) && hasMalus(northWest) && hasMalus(north) && hasMalus(west) && hasMalus(up)
            && hasMalus(northUp) && hasMalus(westUp)) {
            neighbors[count++] = northWestUp;
        }
        Node southWestUp = findAcceptedNode(pos.x - 1, pos.y + 1, pos.z + 1);
        if (isOpen(southWestUp) && hasMalus(southWest) && hasMalus(south) && hasMalus(west) && hasMalus(up)
            && hasMalus(southUp) && hasMalus(westUp)) {
            neighbors[count++] = southWestUp;
        }
        Node northEastDown = findAcceptedNode(pos.x + 1, pos.y - 1, pos.z - 1);
        if (isOpen(northEastDown) && hasMalus(northEast) && hasMalus(north) && hasMalus(east) && hasMalus(down)
            && hasMalus(northDown) && hasMalus(eastDown)) {
            neighbors[count++] = northEastDown;
        }
        Node southEastDown = findAcceptedNode(pos.x + 1, pos.y - 1, pos.z + 1);
        if (isOpen(southEastDown) && hasMalus(southEast) && hasMalus(south) && hasMalus(east) && hasMalus(down)
            && hasMalus(southDown) && hasMalus(eastDown)) {
            neighbors[count++] = southEastDown;
        }
        Node northWestDown = findAcceptedNode(pos.x - 1, pos.y - 1, pos.z - 1);
        if (isOpen(northWestDown) && hasMalus(northWest) && hasMalus(north) && hasMalus(west) && hasMalus(down)
            && hasMalus(northDown) && hasMalus(westDown)) {
            neighbors[count++] = northWestDown;
        }
        Node southWestDown = findAcceptedNode(pos.x - 1, pos.y - 1, pos.z + 1);
        if (isOpen(southWestDown) && hasMalus(southWest) && hasMalus(south) && hasMalus(west) && hasMalus(down)
            && hasMalus(southDown) && hasMalus(westDown)) {
            neighbors[count++] = southWestDown;
        }
        return count;
    }

    private static boolean hasMalus(Node node) {
        return node != null && node.costMalus >= 0.0F;
    }

    private static boolean isOpen(Node node) {
        return node != null && !node.closed;
    }

    private Node findAcceptedNode(int x, int y, int z) {
        Node best = null;
        PathType pathType = getCachedPathType(x, y, z);
        float pathCost = malus(pathType);
        if (pathCost >= 0.0F) {
            best = getNode(x, y, z);
            best.type = pathType;
            best.costMalus = Math.max(best.costMalus, pathCost);
            if (pathType == PathType.WALKABLE) {
                best.costMalus++;
            }
        }
        return best;
    }

    private PathType getCachedPathType(int x, int y, int z) {
        long key = (long) x & 0x3FFFFFFL | ((long) z & 0x3FFFFFFL) << 26 | ((long) y & 0xFFFL) << 52;
        PathType t = this.pathTypeByPosCache.get(key);
        if (t == null) {
            t = getPathTypeOfMob(x, y, z);
            this.pathTypeByPosCache.put(key, t);
        }
        return t;
    }

    /** WalkNodeEvaluator.getPathTypeOfMob: the cells the mob's box takes from here, the worst of them. */
    private PathType getPathTypeOfMob(int x, int y, int z) {
        Set<PathType> blockTypes = getPathTypeWithinMobBB(x, y, z);
        if (blockTypes.size() == 1) {
            return blockTypes.iterator()
                .next();
        }
        if (blockTypes.contains(PathType.FENCE)) {
            return PathType.FENCE;
        }
        if (blockTypes.contains(PathType.UNPASSABLE_RAIL)) {
            return PathType.UNPASSABLE_RAIL;
        }
        PathType highest = PathType.BLOCKED;
        float highestMalus = malus(highest);
        for (PathType pathType : blockTypes) {
            float m = malus(pathType);
            if (m < 0.0F) {
                return pathType;
            }
            if (m >= highestMalus) {
                highestMalus = m;
                highest = pathType;
            }
        }
        PathType current = getPathType(x, y, z);
        if (this.entityWidth > 1) {
            boolean cheaper = malus(current) < highestMalus;
            return cheaper && malus(PathType.BIG_MOBS_CLOSE_TO_DANGER) < highestMalus
                ? PathType.BIG_MOBS_CLOSE_TO_DANGER
                : highest;
        }
        return current == PathType.OPEN && highest != PathType.OPEN && highestMalus == 0.0F ? PathType.OPEN : highest;
    }

    private Set<PathType> getPathTypeWithinMobBB(int x, int y, int z) {
        EnumSet<PathType> blockTypes = EnumSet.noneOf(PathType.class);
        for (int dx = 0; dx < this.entityWidth; dx++) {
            for (int dy = 0; dy < this.entityHeight; dy++) {
                for (int dz = 0; dz < this.entityDepth; dz++) {
                    PathType blockType = getPathType(dx + x, dy + y, dz + z);
                    if (blockType == PathType.DOOR_WOOD_CLOSED && this.canOpenDoors && this.canPassDoors) {
                        blockType = PathType.WALKABLE_DOOR;
                    }
                    if (blockType == PathType.DOOR_OPEN && !this.canPassDoors) {
                        blockType = PathType.BLOCKED;
                    }
                    if (blockType == PathType.RAIL && getPathType(this.mobX, this.mobY, this.mobZ) != PathType.RAIL
                        && getPathType(this.mobX, this.mobY - 1, this.mobZ) != PathType.RAIL) {
                        blockType = PathType.UNPASSABLE_RAIL;
                    }
                    blockTypes.add(blockType);
                }
            }
        }
        return blockTypes;
    }

    /** The flying getPathType: open air takes the kind of what is under it, and of what is about it. */
    private PathType getPathType(int x, int y, int z) {
        PathType blockPathType = PathTypes.of(this.world, x, y, z);
        if (blockPathType == PathType.OPEN && y >= 1) {
            PathType below = PathTypes.of(this.world, x, y - 1, z);
            if (below == PathType.FIRE || below == PathType.LAVA) {
                blockPathType = PathType.FIRE;
            } else if (below == PathType.DAMAGING) {
                blockPathType = PathType.DAMAGING;
            } else if (below == PathType.COCOA) {
                blockPathType = PathType.COCOA;
            } else if (below == PathType.FENCE) {
                if (x != this.mobX || y - 1 != this.mobY || z != this.mobZ) {
                    blockPathType = PathType.FENCE;
                }
            } else {
                blockPathType = below != PathType.WALKABLE && below != PathType.OPEN && below != PathType.WATER
                    ? PathType.WALKABLE
                    : PathType.OPEN;
            }
        }
        if (blockPathType == PathType.WALKABLE || blockPathType == PathType.OPEN) {
            blockPathType = checkNeighbourBlocks(this.world, x, y, z, blockPathType);
        }
        return blockPathType;
    }

    /** WalkNodeEvaluator.checkNeighbourBlocks: danger or water about a cell (not above or below it). */
    static PathType checkNeighbourBlocks(World world, int x, int y, int z, PathType blockPathType) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx != 0 || dz != 0) {
                        PathType pathType = PathTypes.of(world, x + dx, y + dy, z + dz);
                        if (pathType == PathType.DAMAGING) {
                            return PathType.DAMAGING_IN_NEIGHBOR;
                        }
                        if (pathType == PathType.FIRE || pathType == PathType.LAVA) {
                            return PathType.FIRE_IN_NEIGHBOR;
                        }
                        if (pathType == PathType.WATER) {
                            return PathType.WATER_BORDER;
                        }
                        if (pathType == PathType.DAMAGE_CAUTIOUS) {
                            return PathType.DAMAGE_CAUTIOUS;
                        }
                    }
                }
            }
        }
        return blockPathType;
    }

    /** WalkNodeEvaluator.getPathTypeStatic: a walker's view of a cell (random positions check it). */
    public static PathType getPathTypeStatic(World world, int x, int y, int z) {
        PathType blockPathType = PathTypes.of(world, x, y, z);
        if (blockPathType == PathType.OPEN && y >= 1) {
            switch (PathTypes.of(world, x, y - 1, z)) {
                case OPEN:
                case WATER:
                case LAVA:
                case WALKABLE:
                    return PathType.OPEN;
                case FIRE:
                    return PathType.FIRE;
                case DAMAGING:
                    return PathType.DAMAGING;
                case STICKY_HONEY:
                    return PathType.STICKY_HONEY;
                case POWDER_SNOW:
                    return PathType.ON_TOP_OF_POWDER_SNOW;
                case DAMAGE_CAUTIOUS:
                    return PathType.DAMAGE_CAUTIOUS;
                case TRAPDOOR:
                    return PathType.ON_TOP_OF_TRAPDOOR;
                default:
                    return checkNeighbourBlocks(world, x, y, z, PathType.WALKABLE);
            }
        }
        return blockPathType;
    }
}
