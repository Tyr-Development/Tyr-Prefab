package io.github.heatwaveqc.tyr.prefab;

import com.prefab.structures.base.BuildBlock;
import com.prefab.structures.base.BuildProperty;
import com.prefab.structures.base.Structure;
import com.prefab.structures.config.StructureConfiguration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import java.util.HashSet;
import java.util.Set;

/** Native Structure hooks only: clearing sparse templates must not erase omitted terrain. */
public final class SparseCatalogStructure extends Structure {
    private transient Set<BlockPos> authored = Set.of();
    @Override
    protected boolean BeforeBuilding(StructureConfiguration config, Level level, BlockPos origin, Player player) {
        var direction = getClearSpace().getShape().getDirection();
        Set<BlockPos> positions = new HashSet<>();
        for (var b : getBlocks()) {
            positions.add(b.getStartingPosition().getRelativePosition(origin, direction, config.houseFacing));
            if (b.getSubBlock() != null)
                positions.add(b.getSubBlock().getStartingPosition().getRelativePosition(origin, direction, config.houseFacing));
        }
        authored = positions;
        return super.BeforeBuilding(config, level, origin, player);
    }

    @Override
    protected Boolean CustomBlockProcessingHandled(StructureConfiguration config, BuildBlock entry, Level level,
                                                   BlockPos origin, Block block, BlockState state, Player player) {
        alignFacing(entry, state);
        var sub = entry.getSubBlock();
        if (sub != null)
            alignFacing(sub, BuiltInRegistries.BLOCK.get(sub.getResourceLocation()).defaultBlockState());
        return false; // Prefab still places both blocks and initializes their block entities.
    }

    private static void alignFacing(BuildBlock entry, BlockState defaults) {
        Block block = defaults.getBlock();
        if (!(block.getStateDefinition().getProperty("facing") instanceof DirectionProperty facing)
            || block instanceof FaceAttachedHorizontalDirectionalBlock || !entry.getBlockStateData().isEmpty())
            return;

        // Omitted properties mean the authored default, which must rotate with the house too.
        var property = entry.getProperty("facing");
        Direction direction = property == null ? defaults.getValue(facing) : Direction.byName(property.getValue());
        if (direction == null || !direction.getAxis().isHorizontal()) return;
        if (property == null) {
            property = new BuildProperty();
            property.setName("facing");
            entry.getProperties().add(property);
        }
        // Prefab 1.0.9 adds a half-turn relative to the converted offsets.
        property.setValue(direction.getOpposite().getName());
    }

    @Override
    protected Boolean BlockShouldBeClearedDuringConstruction(StructureConfiguration config, Level level, BlockPos origin, BlockPos position) {
        return authored.contains(position) && super.BlockShouldBeClearedDuringConstruction(config, level, origin, position);
    }
}
