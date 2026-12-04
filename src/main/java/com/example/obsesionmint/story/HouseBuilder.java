package com.example.obsesionmint.story;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.StairBlock;

/** Construye la casita de Mint con bloques normales (7x7, con cerca, barril, cama y sofás). */
public class HouseBuilder {

    /** @param o esquina de la casa (a nivel del suelo). Devuelve la posición del barril. */
    public static BlockPos build(ServerLevel level, BlockPos o) {
        BlockState planks = Blocks.OAK_PLANKS.defaultBlockState();

        // 1) Limpiar el espacio y poner suelo
        for (int x = -3; x <= 9; x++) {
            for (int z = -3; z <= 9; z++) {
                for (int y = 0; y <= 6; y++) set(level, o.offset(x, y, z), Blocks.AIR.defaultBlockState());
                set(level, o.offset(x, -1, z), Blocks.GRASS_BLOCK.defaultBlockState());
            }
        }
        for (int x = 0; x <= 6; x++) for (int z = 0; z <= 6; z++) set(level, o.offset(x, -1, z), Blocks.SPRUCE_PLANKS.defaultBlockState());

        // 2) Paredes (4 de alto), techo, puerta abierta y ventanas
        for (int x = 0; x <= 6; x++) {
            for (int z = 0; z <= 6; z++) {
                boolean wall = x == 0 || x == 6 || z == 0 || z == 6;
                if (wall) for (int y = 0; y <= 3; y++) set(level, o.offset(x, y, z), planks);
                set(level, o.offset(x, 4, z), planks); // techo
            }
        }
        set(level, o.offset(3, 0, 0), Blocks.AIR.defaultBlockState());     // puerta
        set(level, o.offset(3, 1, 0), Blocks.AIR.defaultBlockState());
        for (int y = 1; y <= 2; y++) {                                     // ventanas
            set(level, o.offset(0, y, 3), Blocks.GLASS.defaultBlockState());
            set(level, o.offset(6, y, 3), Blocks.GLASS.defaultBlockState());
            set(level, o.offset(2, y, 6), Blocks.GLASS.defaultBlockState());
            set(level, o.offset(4, y, 6), Blocks.GLASS.defaultBlockState());
        }

        // 3) Cerca alrededor (a 2 bloques de las paredes) con una entrada al frente
        for (int x = -2; x <= 8; x++) {
            for (int z = -2; z <= 8; z++) {
                boolean ring = x == -2 || x == 8 || z == -2 || z == 8;
                if (ring && !(z == -2 && x >= 2 && x <= 4)) set(level, o.offset(x, 0, z), Blocks.OAK_FENCE.defaultBlockState());
            }
        }

        // 4) Interior
        BlockPos barrel = o.offset(1, 0, 5);
        set(level, barrel, Blocks.BARREL.defaultBlockState());
        BlockState bed = Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
        set(level, o.offset(5, 0, 5), bed.setValue(BedBlock.PART, BedPart.FOOT));
        set(level, o.offset(5, 0, 4), bed.setValue(BedBlock.PART, BedPart.HEAD));
        for (int x = 2; x <= 3; x++) { // sofás (escaleras de espaldas a la pared sur)
            set(level, o.offset(x, 0, 5), Blocks.OAK_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING, Direction.NORTH).setValue(StairBlock.HALF, Half.BOTTOM));
        }
        for (int x = 2; x <= 4; x++) for (int z = 2; z <= 3; z++) set(level, o.offset(x, 0, z), Blocks.RED_CARPET.defaultBlockState());
        set(level, o.offset(3, 3, 3), Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        set(level, o.offset(3, 4, 3), Blocks.OAK_FENCE.defaultBlockState()); // soporte del farol
        set(level, o.offset(5, 0, 1), Blocks.FLOWER_POT.defaultBlockState());
        return barrel;
    }

    private static void set(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 3);
    }
}
