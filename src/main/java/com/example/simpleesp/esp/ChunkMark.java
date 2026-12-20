package com.example.simpleesp.esp;

public record ChunkMark(int chunkX, int chunkZ, int minX, int minZ, int minY, int maxY, int surfaceY, int rgb, int containers, int spawners) {
}
