package lilypuree.decorative_blocks.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

import java.util.function.Supplier;

/**
 * Since 26.4 one fluid covers both the source and the flowing states ({@link FlowingFluid#SOURCE}),
 * so there are no separate Source/Flowing subclasses anymore.
 */
public class ThatchFluid extends FlowingFluid {
    protected final FluidReferenceHolder referenceHolder;

    public ThatchFluid(FluidReferenceHolder referenceHolder, Fluid.Properties properties) {
        super(properties);
        this.referenceHolder = referenceHolder;
    }

    public static Fluid.Properties defaultProperties() {
        return Fluid.Properties.of()
                .explosionResistance(100.0F)
                .randomTicking()
                // keep the fall distance: thatch is loose hay, not water
                .fallDistanceMultiplier(1.0F);
    }

    public FluidReferenceHolder getReferenceHolder() {
        return referenceHolder;
    }

    @Override
    protected void beforeDestroyingBlock(LevelAccessor worldIn, BlockPos pos, BlockState state) {
        BlockEntity tileentity = state.hasBlockEntity() ? worldIn.getBlockEntity(pos) : null;
        Block.dropResources(state, worldIn, pos, tileentity);
    }

    @Override
    public int getSlopeFindDistance(LevelReader worldIn) {
        return 2;
    }

    @Override
    public BlockState createLegacyBlock(FluidState state) {
        return referenceHolder.liquidBlock.get().defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
    }

    @Override
    public int getDropOff(LevelReader worldIn) {
        return 4;
    }

    @Override
    public boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, FluidState other, Direction direction) {
        return false;
    }

    @Override
    public int getTickDelay(LevelReader level) {
        return 8;
    }

    @Override
    protected boolean canConvertToSource(ServerLevel level) {
        return false;
    }

    @Override
    protected void spreadTo(LevelAccessor worldIn, BlockPos pos, BlockState blockStateIn, Direction direction, FluidState fluidStateIn) {
        if (direction == Direction.DOWN) {
            boolean shouldFlowInto = false;

            for (Direction dir : Direction.Plane.HORIZONTAL) {
                BlockPos supportPos = pos.relative(dir);
                BlockState supportBlock = worldIn.getBlockState(supportPos);
                FluidState sourceFluid = worldIn.getFluidState(supportPos.above());
                if (supportBlock.isFaceSturdy(worldIn, supportPos, dir.getOpposite()) && !sourceFluid.isEmpty()) {
                    shouldFlowInto = true;
                }
            }
            if (!shouldFlowInto) {
                return;
            }
        }
        if (blockStateIn.getBlock() instanceof LiquidBlockContainer) {
            ((LiquidBlockContainer) blockStateIn.getBlock()).placeLiquid(worldIn, pos, blockStateIn, fluidStateIn);
        } else {
            if (!blockStateIn.isAir()) {
                this.beforeDestroyingBlock(worldIn, pos, blockStateIn);
            }

            worldIn.setBlock(pos, fluidStateIn.createLegacyBlock(), 3);
        }
    }

    public record FluidReferenceHolder(Supplier<Block> sourceBlock, Supplier<LiquidBlock> liquidBlock,
                                       Supplier<? extends ThatchFluid> fluid,
                                       Identifier thatchStillTexture,
                                       Identifier thatchFlowingTexture, int color) {

        public Block getSourceBlock() {
            return sourceBlock.get();
        }

        public LiquidBlock getLiquidBlock() {
            return liquidBlock.get();
        }

        public ThatchFluid getFluid() {
            return fluid.get();
        }
    }
}
