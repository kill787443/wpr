package org.kill.wpr.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ChunkRegion;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.biome.source.BiomeAccess;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.Blender;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.VerticalBlockSample;
import net.minecraft.world.gen.noise.NoiseConfig;
import org.kill.wpr.loaders.GeneratorLoader;
import org.kill.wpr.loaders.Room;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

// what kind of java is this


//its fuckass fabric java minecraft niche mod java that is suoer bad
public class WorldGenerator extends ChunkGenerator {
    public static final MapCodec<WorldGenerator> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, instance.stable(WorldGenerator::new))
    );

    public WorldGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> getCodec() {
        return CODEC;
    }

    @Override
    public void carve(ChunkRegion chunkRegion, long seed, NoiseConfig noiseConfig, BiomeAccess biomeAccess, StructureAccessor structureAccessor, Chunk chunk, GenerationStep.Carver carverStep) {

    }

    @Override
    public void buildSurface(ChunkRegion region, StructureAccessor structures, NoiseConfig noiseConfig, Chunk chunk) {

    }

    @Override
    public void populateEntities(ChunkRegion region) {

    }

    @Override
    public int getWorldHeight() {
        return 256;
    }

    @Override
    public CompletableFuture<Chunk> populateNoise(Blender blender, NoiseConfig noiseConfig, StructureAccessor structureAccessor, Chunk chunk) {
        // System.out.println("!!! I AM GENERATING A CHUNK !!!");
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public int getSeaLevel() {
        return 0;
    }

    @Override
    public int getMinimumY() {
        return -64;
    }

    @Override
    public int getHeight(int x, int z, Heightmap.Type heightmap, HeightLimitView world, NoiseConfig noiseConfig) {
        return 256;
    }

    @Override
    public VerticalBlockSample getColumnSample(int x, int z, HeightLimitView world, NoiseConfig noiseConfig) {
        return new VerticalBlockSample(0, new net.minecraft.block.BlockState[0]);
    }

    @Override
    public void getDebugHudText(List<String> text, NoiseConfig noiseConfig, BlockPos pos) {}

    @Override
    public void generateFeatures(StructureWorldAccess world, Chunk chunk, StructureAccessor structureAccessor) {
        ServerWorld sw = world.toServerWorld();
        Identifier dimension = sw.getRegistryKey().getValue();
        List<Room> rooms = GeneratorLoader.ROOM_MAP.get(dimension);

        if (rooms == null) throw new RuntimeException("No room list for dimension: " + dimension);

        BlockPos chunkStart = new BlockPos(chunk.getPos().getStartX(), 40, chunk.getPos().getStartZ());

        long chunkSeed = world.getSeed() ^ (long)chunk.getPos().x * 341873128712L + (long)chunk.getPos().z * 132897987541L;
        net.minecraft.util.math.random.Random random = net.minecraft.util.math.random.Random.create(chunkSeed);

        Room winner = null;
        List<Room> tiedRooms = new ArrayList<>();

        for (Room room : rooms) {
            boolean won = false;

            if (room.chance() == 0) {
                won = true;
            } else {
                if (random.nextInt(room.chance()) == 0) {
                    won = true;
                }
            }

            if (won) {
                if (winner == null || room.chance() > winner.chance()) {
                    winner = room;
                    tiedRooms.clear();
                    tiedRooms.add(room);
                } else if (room.chance() == winner.chance()) {
                    tiedRooms.add(room);
                }
            }
        }

        if (tiedRooms.size() > 1) {
            winner = tiedRooms.get(random.nextInt(tiedRooms.size()));
        }

        if (winner != null) {
            final Room chosen = winner;
            StructureTemplate template = sw.getStructureTemplateManager()
                    .getTemplate(chosen.structure())
                    .orElseThrow(() -> new RuntimeException("missing structure file: " + chosen.structure()));

            StructurePlacementData data = new StructurePlacementData();
            BlockRotation rotation = chosen.rotate() ? BlockRotation.random(random) : BlockRotation.NONE;
            data.setRotation(rotation);

            int sx = template.getSize().getX();
            int sz = template.getSize().getZ();

            BlockPos pos = switch (rotation) {
                case NONE -> chunkStart;
                case CLOCKWISE_90 -> chunkStart.add(sz - 1, 0, 0);
                case COUNTERCLOCKWISE_90 -> chunkStart.add(0, 0, sx - 1);
                case CLOCKWISE_180 -> chunkStart.add(sx - 1, 0, sz - 1);
            };

            template.place(world, pos, pos, data, random, 2);
        }
    }
}