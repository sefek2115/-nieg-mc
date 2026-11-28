package pl.snieg;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Miękki śnieg: warstwy 1-3, BEZ kolizji (nie przeszkadza w chodzeniu, skakaniu, mobach),
 * zastępowalny jak zwykła warstwa śniegu. Topnieje przez zwykłe losowe ticki (zero własnego skanowania).
 */
public class SoftSnowBlock extends Block {
	public static final IntegerProperty LAYERS = IntegerProperty.create("layers", 1, 3);
	private static final VoxelShape[] SHAPES = {
		Block.box(0, 0, 0, 16, 2, 16), Block.box(0, 0, 0, 16, 2, 16),
		Block.box(0, 0, 0, 16, 4, 16), Block.box(0, 0, 0, 16, 6, 16)
	};

	public SoftSnowBlock(Properties props) {
		super(props);
		registerDefaultState(stateDefinition.any().setValue(LAYERS, 1));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LAYERS);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		return SHAPES[state.getValue(LAYERS)];
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		BlockPos below = pos.below();
		return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
									 Direction dir, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
		if (dir == Direction.DOWN && !state.canSurvive(level, pos)) return Blocks.AIR.defaultBlockState();
		return state;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		boolean hot = level.getBrightness(LightLayer.BLOCK, pos) >= 10; // pochodnie/lawa/lampy: topi od razu
		boolean snowingHere = level.isRaining() && level.canSeeSky(pos);
		if (!hot) {
			if (snowingHere) return;                                   // pada - nie topi się
			if (random.nextInt(SnowConfig.meltChance) != 0) return;    // topnienie rozłożone w czasie
		}
		int layers = state.getValue(LAYERS);
		if (layers > 1 && !hot) {
			level.setBlock(pos, state.setValue(LAYERS, layers - 1), Block.UPDATE_CLIENTS);
		} else {
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
		}
	}
}
