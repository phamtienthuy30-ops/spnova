package com.example.simpleesp.esp;

import java.util.List;

public record Snapshot(List<Target> targets, List<ChunkMark> marks) {
   public static final Snapshot EMPTY = new Snapshot(List.of(), List.of());

   public boolean isEmpty() {
      return this.targets.isEmpty() && this.marks.isEmpty();
   }
}
