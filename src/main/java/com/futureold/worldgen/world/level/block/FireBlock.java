// Ported from Minecraft 26.3: net.minecraft.world.level.block.FireBlock (tools/worldgen/port.py). Edits for 1.7.10 are marked "futureold:".
package com.futureold.worldgen.world.level.block;

import com.futureold.worldgen.fastutil.objects.Object2IntMap;
import com.futureold.worldgen.fastutil.objects.Object2IntOpenHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import com.futureold.worldgen.core.BlockPos;
import com.futureold.worldgen.core.Direction;
import com.futureold.worldgen.util.RandomSource;
import com.futureold.worldgen.util.Util;
import com.futureold.worldgen.world.level.BlockGetter;
import com.futureold.worldgen.world.level.LevelReader;
import com.futureold.worldgen.world.level.ScheduledTickAccess;
import com.futureold.worldgen.world.level.block.state.BlockBehaviour;
import com.futureold.worldgen.world.level.block.state.BlockState;
import com.futureold.worldgen.world.level.block.state.StateDefinition;
import com.futureold.worldgen.world.level.block.state.properties.BlockStateProperties;
import com.futureold.worldgen.world.level.block.state.properties.BooleanProperty;
import com.futureold.worldgen.world.level.block.state.properties.IntegerProperty;
import com.futureold.worldgen.world.phys.shapes.CollisionContext;
import com.futureold.worldgen.world.phys.shapes.Shapes;
import com.futureold.worldgen.world.phys.shapes.VoxelShape;

public class FireBlock extends BaseFireBlock {
   public static final int MAX_AGE = 15;
   public static final IntegerProperty AGE = BlockStateProperties.AGE_15;
   public static final BooleanProperty NORTH = PipeBlock.NORTH;
   public static final BooleanProperty EAST = PipeBlock.EAST;
   public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
   public static final BooleanProperty WEST = PipeBlock.WEST;
   public static final BooleanProperty UP = PipeBlock.UP;
   public static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION = PipeBlock.PROPERTY_BY_DIRECTION
      .entrySet()
      .stream()
      .filter(e -> e.getKey() != Direction.DOWN)
      .collect(Util.toMap());
   private final Function<BlockState, VoxelShape> shapes;
   private static final int IGNITE_INSTANT = 60;
   private static final int IGNITE_EASY = 30;
   private static final int IGNITE_MEDIUM = 15;
   private static final int IGNITE_HARD = 5;
   private static final int BURN_INSTANT = 100;
   private static final int BURN_EASY = 60;
   private static final int BURN_MEDIUM = 20;
   private static final int BURN_HARD = 5;
   private final Object2IntMap<Block> igniteOdds = new Object2IntOpenHashMap();
   private final Object2IntMap<Block> burnOdds = new Object2IntOpenHashMap();

   public FireBlock(final BlockBehaviour.Properties properties) {
      super(properties, 1.0F);
      this.registerDefaultState(
         this.stateDefinition
            .any()
            .setValue(AGE, 0)
            .setValue(NORTH, false)
            .setValue(EAST, false)
            .setValue(SOUTH, false)
            .setValue(WEST, false)
            .setValue(UP, false)
      );
      this.shapes = this.makeShapes();
   }

   private Function<BlockState, VoxelShape> makeShapes() {
      Map<Direction, VoxelShape> shapes = Shapes.rotateAll(Block.boxZ(16.0, 0.0, 1.0));
      return this.getShapeForEachState(state -> {
         VoxelShape shape = Shapes.empty();

         for (Entry<Direction, BooleanProperty> entry : PROPERTY_BY_DIRECTION.entrySet()) {
            if (state.getValue(entry.getValue())) {
               shape = Shapes.or(shape, shapes.get(entry.getKey()));
            }
         }

         return shape.isEmpty() ? SHAPE : shape;
      }, AGE);
   }

   @Override
   protected BlockState updateShape(
      final BlockState state,
      final LevelReader level,
      final ScheduledTickAccess ticks,
      final BlockPos pos,
      final Direction directionToNeighbour,
      final BlockPos neighbourPos,
      final BlockState neighbourState,
      final RandomSource random
   ) {
      return this.canSurvive(state, level, pos) ? this.getStateWithAge(level, pos, state.getValue(AGE)) : Blocks.AIR.defaultBlockState();
   }

   @Override
   protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
      return this.shapes.apply(state);
   }

   protected BlockState getStateForPlacement(final BlockGetter level, final BlockPos pos) {
      BlockPos below = pos.below();
      BlockState belowState = level.getBlockState(below);
      if (!this.canBurn(belowState) && !belowState.isFaceSturdy(level, below, Direction.UP)) {
         BlockState result = this.defaultBlockState();

         for (Direction direction : Direction.values()) {
            BooleanProperty property = PROPERTY_BY_DIRECTION.get(direction);
            if (property != null) {
               result = result.setValue(property, this.canBurn(level.getBlockState(pos.relative(direction))));
            }
         }

         return result;
      } else {
         return this.defaultBlockState();
      }
   }

   @Override
   protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
      BlockPos below = pos.below();
      return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP) || this.isValidFireLocation(level, pos);
   }

   private int getBurnOdds(final BlockState state) {
      return state.hasProperty(BlockStateProperties.WATERLOGGED) && state.getValue(BlockStateProperties.WATERLOGGED)
         ? 0
         : this.burnOdds.getInt(state.getBlock());
   }

   private int getIgniteOdds(final BlockState state) {
      return state.hasProperty(BlockStateProperties.WATERLOGGED) && state.getValue(BlockStateProperties.WATERLOGGED)
         ? 0
         : this.igniteOdds.getInt(state.getBlock());
   }

   private BlockState getStateWithAge(final LevelReader level, final BlockPos pos, final int age) {
      BlockState stateForPlacement = getState(level, pos);
      return stateForPlacement.is(Blocks.FIRE) ? stateForPlacement.setValue(AGE, age) : stateForPlacement;
   }

   private boolean isValidFireLocation(final BlockGetter level, final BlockPos pos) {
      for (Direction direction : Direction.values()) {
         if (this.canBurn(level.getBlockState(pos.relative(direction)))) {
            return true;
         }
      }

      return false;
   }

   private int getIgniteOdds(final LevelReader level, final BlockPos pos) {
      if (!level.isEmptyBlock(pos)) {
         return 0;
      }

      int odds = 0;

      for (Direction direction : Direction.values()) {
         BlockState blockState = level.getBlockState(pos.relative(direction));
         odds = Math.max(this.getIgniteOdds(blockState), odds);
      }

      return odds;
   }

   @Override
   protected boolean canBurn(final BlockState state) {
      return this.getIgniteOdds(state) > 0;
   }

   private static int getFireTickDelay(final RandomSource random) {
      return 30 + random.nextInt(10);
   }

   @Override
   protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(AGE, NORTH, EAST, SOUTH, WEST, UP);
   }

   private void setFlammable(final Block block, final int igniteOdds, final int burnOdds) {
      this.igniteOdds.put(block, igniteOdds);
      this.burnOdds.put(block, burnOdds);
   }

   public static void bootStrap() {
      FireBlock fire = (FireBlock)Blocks.FIRE;
      fire.setFlammable(Blocks.OAK_PLANKS, 5, 20);
      fire.setFlammable(Blocks.SPRUCE_PLANKS, 5, 20);
      fire.setFlammable(Blocks.BIRCH_PLANKS, 5, 20);
      fire.setFlammable(Blocks.JUNGLE_PLANKS, 5, 20);
      fire.setFlammable(Blocks.ACACIA_PLANKS, 5, 20);
      fire.setFlammable(Blocks.CHERRY_PLANKS, 5, 20);
      fire.setFlammable(Blocks.DARK_OAK_PLANKS, 5, 20);
      fire.setFlammable(Blocks.PALE_OAK_PLANKS, 5, 20);
      fire.setFlammable(Blocks.POPLAR_PLANKS, 5, 20);
      fire.setFlammable(Blocks.MANGROVE_PLANKS, 5, 20);
      fire.setFlammable(Blocks.BAMBOO_PLANKS, 5, 20);
      fire.setFlammable(Blocks.BAMBOO_MOSAIC, 5, 20);
      fire.setFlammable(Blocks.OAK_SLAB, 5, 20);
      fire.setFlammable(Blocks.SPRUCE_SLAB, 5, 20);
      fire.setFlammable(Blocks.BIRCH_SLAB, 5, 20);
      fire.setFlammable(Blocks.JUNGLE_SLAB, 5, 20);
      fire.setFlammable(Blocks.ACACIA_SLAB, 5, 20);
      fire.setFlammable(Blocks.CHERRY_SLAB, 5, 20);
      fire.setFlammable(Blocks.DARK_OAK_SLAB, 5, 20);
      fire.setFlammable(Blocks.PALE_OAK_SLAB, 5, 20);
      fire.setFlammable(Blocks.POPLAR_SLAB, 5, 20);
      fire.setFlammable(Blocks.MANGROVE_SLAB, 5, 20);
      fire.setFlammable(Blocks.BAMBOO_SLAB, 5, 20);
      fire.setFlammable(Blocks.BAMBOO_MOSAIC_SLAB, 5, 20);
      fire.setFlammable(Blocks.OAK_FENCE_GATE, 5, 20);
      fire.setFlammable(Blocks.SPRUCE_FENCE_GATE, 5, 20);
      fire.setFlammable(Blocks.BIRCH_FENCE_GATE, 5, 20);
      fire.setFlammable(Blocks.JUNGLE_FENCE_GATE, 5, 20);
      fire.setFlammable(Blocks.ACACIA_FENCE_GATE, 5, 20);
      fire.setFlammable(Blocks.CHERRY_FENCE_GATE, 5, 20);
      fire.setFlammable(Blocks.DARK_OAK_FENCE_GATE, 5, 20);
      fire.setFlammable(Blocks.PALE_OAK_FENCE_GATE, 5, 20);
      fire.setFlammable(Blocks.POPLAR_FENCE_GATE, 5, 20);
      fire.setFlammable(Blocks.MANGROVE_FENCE_GATE, 5, 20);
      fire.setFlammable(Blocks.BAMBOO_FENCE_GATE, 5, 20);
      fire.setFlammable(Blocks.OAK_FENCE, 5, 20);
      fire.setFlammable(Blocks.SPRUCE_FENCE, 5, 20);
      fire.setFlammable(Blocks.BIRCH_FENCE, 5, 20);
      fire.setFlammable(Blocks.JUNGLE_FENCE, 5, 20);
      fire.setFlammable(Blocks.ACACIA_FENCE, 5, 20);
      fire.setFlammable(Blocks.CHERRY_FENCE, 5, 20);
      fire.setFlammable(Blocks.DARK_OAK_FENCE, 5, 20);
      fire.setFlammable(Blocks.PALE_OAK_FENCE, 5, 20);
      fire.setFlammable(Blocks.POPLAR_FENCE, 5, 20);
      fire.setFlammable(Blocks.MANGROVE_FENCE, 5, 20);
      fire.setFlammable(Blocks.BAMBOO_FENCE, 5, 20);
      fire.setFlammable(Blocks.OAK_STAIRS, 5, 20);
      fire.setFlammable(Blocks.BIRCH_STAIRS, 5, 20);
      fire.setFlammable(Blocks.SPRUCE_STAIRS, 5, 20);
      fire.setFlammable(Blocks.JUNGLE_STAIRS, 5, 20);
      fire.setFlammable(Blocks.ACACIA_STAIRS, 5, 20);
      fire.setFlammable(Blocks.CHERRY_STAIRS, 5, 20);
      fire.setFlammable(Blocks.DARK_OAK_STAIRS, 5, 20);
      fire.setFlammable(Blocks.PALE_OAK_STAIRS, 5, 20);
      fire.setFlammable(Blocks.POPLAR_STAIRS, 5, 20);
      fire.setFlammable(Blocks.MANGROVE_STAIRS, 5, 20);
      fire.setFlammable(Blocks.BAMBOO_STAIRS, 5, 20);
      fire.setFlammable(Blocks.BAMBOO_MOSAIC_STAIRS, 5, 20);
      fire.setFlammable(Blocks.OAK_LOG, 5, 5);
      fire.setFlammable(Blocks.SPRUCE_LOG, 5, 5);
      fire.setFlammable(Blocks.BIRCH_LOG, 5, 5);
      fire.setFlammable(Blocks.JUNGLE_LOG, 5, 5);
      fire.setFlammable(Blocks.ACACIA_LOG, 5, 5);
      fire.setFlammable(Blocks.CHERRY_LOG, 5, 5);
      fire.setFlammable(Blocks.PALE_OAK_LOG, 5, 5);
      fire.setFlammable(Blocks.POPLAR_LOG, 5, 5);
      fire.setFlammable(Blocks.DARK_OAK_LOG, 5, 5);
      fire.setFlammable(Blocks.MANGROVE_LOG, 5, 5);
      fire.setFlammable(Blocks.BAMBOO_BLOCK, 5, 5);
      fire.setFlammable(Blocks.STRIPPED_OAK_LOG, 5, 5);
      fire.setFlammable(Blocks.STRIPPED_SPRUCE_LOG, 5, 5);
      fire.setFlammable(Blocks.STRIPPED_BIRCH_LOG, 5, 5);
      fire.setFlammable(Blocks.STRIPPED_JUNGLE_LOG, 5, 5);
      fire.setFlammable(Blocks.STRIPPED_ACACIA_LOG, 5, 5);
      fire.setFlammable(Blocks.STRIPPED_CHERRY_LOG, 5, 5);
      fire.setFlammable(Blocks.STRIPPED_DARK_OAK_LOG, 5, 5);
      fire.setFlammable(Blocks.STRIPPED_PALE_OAK_LOG, 5, 5);
      fire.setFlammable(Blocks.STRIPPED_POPLAR_LOG, 5, 5);
      fire.setFlammable(Blocks.STRIPPED_MANGROVE_LOG, 5, 5);
      fire.setFlammable(Blocks.STRIPPED_BAMBOO_BLOCK, 5, 5);
      fire.setFlammable(Blocks.STRIPPED_OAK_WOOD, 5, 5);
      fire.setFlammable(Blocks.STRIPPED_SPRUCE_WOOD, 5, 5);
      fire.setFlammable(Blocks.STRIPPED_BIRCH_WOOD, 5, 5);
      fire.setFlammable(Blocks.STRIPPED_JUNGLE_WOOD, 5, 5);
      fire.setFlammable(Blocks.STRIPPED_ACACIA_WOOD, 5, 5);
      fire.setFlammable(Blocks.STRIPPED_CHERRY_WOOD, 5, 5);
      fire.setFlammable(Blocks.STRIPPED_DARK_OAK_WOOD, 5, 5);
      fire.setFlammable(Blocks.STRIPPED_PALE_OAK_WOOD, 5, 5);
      fire.setFlammable(Blocks.STRIPPED_POPLAR_WOOD, 5, 5);
      fire.setFlammable(Blocks.STRIPPED_MANGROVE_WOOD, 5, 5);
      fire.setFlammable(Blocks.OAK_WOOD, 5, 5);
      fire.setFlammable(Blocks.SPRUCE_WOOD, 5, 5);
      fire.setFlammable(Blocks.BIRCH_WOOD, 5, 5);
      fire.setFlammable(Blocks.JUNGLE_WOOD, 5, 5);
      fire.setFlammable(Blocks.ACACIA_WOOD, 5, 5);
      fire.setFlammable(Blocks.CHERRY_WOOD, 5, 5);
      fire.setFlammable(Blocks.PALE_OAK_WOOD, 5, 5);
      fire.setFlammable(Blocks.POPLAR_WOOD, 5, 5);
      fire.setFlammable(Blocks.DARK_OAK_WOOD, 5, 5);
      fire.setFlammable(Blocks.MANGROVE_WOOD, 5, 5);
      fire.setFlammable(Blocks.MANGROVE_ROOTS, 5, 20);
      fire.setFlammable(Blocks.OAK_LEAVES, 30, 60);
      fire.setFlammable(Blocks.SPRUCE_LEAVES, 30, 60);
      fire.setFlammable(Blocks.BIRCH_LEAVES, 30, 60);
      fire.setFlammable(Blocks.JUNGLE_LEAVES, 30, 60);
      fire.setFlammable(Blocks.ACACIA_LEAVES, 30, 60);
      fire.setFlammable(Blocks.CHERRY_LEAVES, 30, 60);
      fire.setFlammable(Blocks.DARK_OAK_LEAVES, 30, 60);
      fire.setFlammable(Blocks.PALE_OAK_LEAVES, 30, 60);
      fire.setFlammable(Blocks.MANGROVE_LEAVES, 30, 60);
      fire.setFlammable(Blocks.RED_POPLAR_LEAVES, 30, 60);
      fire.setFlammable(Blocks.ORANGE_POPLAR_LEAVES, 30, 60);
      fire.setFlammable(Blocks.YELLOW_POPLAR_LEAVES, 30, 60);
      fire.setFlammable(Blocks.BOOKSHELF, 30, 20);
      fire.setFlammable(Blocks.TNT, 15, 100);
      fire.setFlammable(Blocks.SHORT_GRASS, 60, 100);
      fire.setFlammable(Blocks.FERN, 60, 100);
      fire.setFlammable(Blocks.DEAD_BUSH, 60, 100);
      fire.setFlammable(Blocks.SHORT_DRY_GRASS, 60, 100);
      fire.setFlammable(Blocks.TALL_DRY_GRASS, 60, 100);
      fire.setFlammable(Blocks.SUNFLOWER, 60, 100);
      fire.setFlammable(Blocks.LILAC, 60, 100);
      fire.setFlammable(Blocks.ROSE_BUSH, 60, 100);
      fire.setFlammable(Blocks.PEONY, 60, 100);
      fire.setFlammable(Blocks.RED_SHRUB, 60, 100);
      fire.setFlammable(Blocks.TALL_GRASS, 60, 100);
      fire.setFlammable(Blocks.LARGE_FERN, 60, 100);
      fire.setFlammable(Blocks.DANDELION, 60, 100);
      fire.setFlammable(Blocks.GOLDEN_DANDELION, 60, 100);
      fire.setFlammable(Blocks.POPPY, 60, 100);
      fire.setFlammable(Blocks.OPEN_EYEBLOSSOM, 60, 100);
      fire.setFlammable(Blocks.CLOSED_EYEBLOSSOM, 60, 100);
      fire.setFlammable(Blocks.BLUE_ORCHID, 60, 100);
      fire.setFlammable(Blocks.ALLIUM, 60, 100);
      fire.setFlammable(Blocks.AZURE_BLUET, 60, 100);
      fire.setFlammable(Blocks.RED_TULIP, 60, 100);
      fire.setFlammable(Blocks.ORANGE_TULIP, 60, 100);
      fire.setFlammable(Blocks.WHITE_TULIP, 60, 100);
      fire.setFlammable(Blocks.PINK_TULIP, 60, 100);
      fire.setFlammable(Blocks.OXEYE_DAISY, 60, 100);
      fire.setFlammable(Blocks.CORNFLOWER, 60, 100);
      fire.setFlammable(Blocks.LILY_OF_THE_VALLEY, 60, 100);
      fire.setFlammable(Blocks.TORCHFLOWER, 60, 100);
      fire.setFlammable(Blocks.PITCHER_PLANT, 60, 100);
      fire.setFlammable(Blocks.WITHER_ROSE, 60, 100);
      fire.setFlammable(Blocks.PINK_PETALS, 60, 100);
      fire.setFlammable(Blocks.WILDFLOWERS, 60, 100);
      fire.setFlammable(Blocks.LEAF_LITTER, 60, 100);
      fire.setFlammable(Blocks.CACTUS_FLOWER, 60, 100);
      Blocks.WOOL.forEach(block -> fire.setFlammable(block, 30, 60));
      Blocks.WOOL_STAIRS.forEach(block -> fire.setFlammable(block, 30, 60));
      Blocks.WOOL_SLAB.forEach(block -> fire.setFlammable(block, 30, 60));
      fire.setFlammable(Blocks.VINE, 15, 100);
      fire.setFlammable(Blocks.COAL_BLOCK, 5, 5);
      fire.setFlammable(Blocks.HAY_BLOCK, 60, 20);
      fire.setFlammable(Blocks.TARGET, 15, 20);
      Blocks.CARPET.forEach(block -> fire.setFlammable(block, 60, 20));
      fire.setFlammable(Blocks.PALE_MOSS_BLOCK, 5, 100);
      fire.setFlammable(Blocks.PALE_MOSS_CARPET, 5, 100);
      fire.setFlammable(Blocks.PALE_HANGING_MOSS, 5, 100);
      fire.setFlammable(Blocks.DRIED_KELP_BLOCK, 30, 60);
      fire.setFlammable(Blocks.BAMBOO, 60, 60);
      fire.setFlammable(Blocks.SCAFFOLDING, 60, 60);
      fire.setFlammable(Blocks.LECTERN, 30, 20);
      fire.setFlammable(Blocks.COMPOSTER, 5, 20);
      fire.setFlammable(Blocks.SWEET_BERRY_BUSH, 60, 100);
      fire.setFlammable(Blocks.BEEHIVE, 5, 20);
      fire.setFlammable(Blocks.BEE_NEST, 30, 20);
      fire.setFlammable(Blocks.AZALEA_LEAVES, 30, 60);
      fire.setFlammable(Blocks.FLOWERING_AZALEA_LEAVES, 30, 60);
      fire.setFlammable(Blocks.CAVE_VINES, 15, 60);
      fire.setFlammable(Blocks.CAVE_VINES_PLANT, 15, 60);
      fire.setFlammable(Blocks.SPORE_BLOSSOM, 60, 100);
      fire.setFlammable(Blocks.AZALEA, 30, 60);
      fire.setFlammable(Blocks.FLOWERING_AZALEA, 30, 60);
      fire.setFlammable(Blocks.BIG_DRIPLEAF, 60, 100);
      fire.setFlammable(Blocks.BIG_DRIPLEAF_STEM, 60, 100);
      fire.setFlammable(Blocks.SMALL_DRIPLEAF, 60, 100);
      fire.setFlammable(Blocks.HANGING_ROOTS, 30, 60);
      fire.setFlammable(Blocks.GLOW_LICHEN, 15, 100);
      fire.setFlammable(Blocks.FIREFLY_BUSH, 60, 100);
      fire.setFlammable(Blocks.BUSH, 60, 100);
      fire.setFlammable(Blocks.ACACIA_SHELF, 30, 20);
      fire.setFlammable(Blocks.BAMBOO_SHELF, 30, 20);
      fire.setFlammable(Blocks.BIRCH_SHELF, 30, 20);
      fire.setFlammable(Blocks.CHERRY_SHELF, 30, 20);
      fire.setFlammable(Blocks.DARK_OAK_SHELF, 30, 20);
      fire.setFlammable(Blocks.JUNGLE_SHELF, 30, 20);
      fire.setFlammable(Blocks.MANGROVE_SHELF, 30, 20);
      fire.setFlammable(Blocks.POPLAR_SHELF, 30, 20);
      fire.setFlammable(Blocks.OAK_SHELF, 30, 20);
      fire.setFlammable(Blocks.PALE_OAK_SHELF, 30, 20);
      fire.setFlammable(Blocks.SPRUCE_SHELF, 30, 20);
      fire.setFlammable(Blocks.STRAW_BED, 30, 60);
   }
}
