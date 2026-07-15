package com.amathew4538.germpiler;

import com.amathew4538.germpiler.AbstractNodeTree.ProgramNode;

public class LlvmGenerator {
    private final ProgramNode program;

    public LlvmGenerator(ProgramNode program) {
        this.program = program;
    }

    private String mapType(String originalType) {
        return switch (originalType) {
            case "bool" -> "i1";
            case "s8", "u8" -> "i8";
            case "s16", "u16" -> "i16";
            case "s32", "u32" -> "i32";
            case "s64", "u64" -> "i64";
            case "void" -> "void";
            default -> "i32";
        };
    }
}
