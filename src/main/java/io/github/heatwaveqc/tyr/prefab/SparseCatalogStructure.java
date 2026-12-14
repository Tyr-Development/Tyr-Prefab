package io.github.heatwaveqc.tyr.prefab;

import com.prefab.structures.base.BuildBlock;
import com.prefab.structures.base.Structure;
import com.prefab.structures.config.StructureConfiguration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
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
            positions.add(prepare(b, origin, direction, config.houseFacing));
            if (b.getSubBlock() != null)
                positions.add(prepare(b.getSubBlock(), origin, direction, config.houseFacing));
        }
        authored = positions;
        return super.BeforeBuilding(config, level, origin, player);
    }

    private static BlockPos prepare(BuildBlock block, BlockPos origin, Direction authored, Direction facing) {
        // Converted offsets already invert the horizontal axes. Prefab 1.0.9 also
        // applies a half-turn to ordinary facing properties, but not to coordinates
        // in this format. Compensate on this placement's fresh copy only.
        var property = block.getProperty("facing");
        if (property != null && block.getProperty("face") == null && block.getBlockStateData().isEmpty()) {
            Direction direction = Direction.byName(property.getValue());
            if (direction != null && direction.getAxis().isHorizontal())
                property.setValue(direction.getOpposite().getName());
        }
        return block.getStartingPosition().getRelativePosition(origin, authored, facing);
    }

    @Override
    protected Boolean BlockShouldBeClearedDuringConstruction(StructureConfiguration config, Level level, BlockPos origin, BlockPos position) {
        return authored.contains(position) && super.BlockShouldBeClearedDuringConstruction(config, level, origin, position);
    }
}
