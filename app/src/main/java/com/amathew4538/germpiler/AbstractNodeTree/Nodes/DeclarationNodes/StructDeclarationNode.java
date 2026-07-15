package com.amathew4538.germpiler.AbstractNodeTree.Nodes.DeclarationNodes;

import com.amathew4538.germpiler.AbstractNodeTree.AbstractNodes.DeclarationNode;
import java.util.LinkedHashMap;

public class StructDeclarationNode extends DeclarationNode {
    public final LinkedHashMap<String, String> fields = new LinkedHashMap<>();

    public StructDeclarationNode(String name, boolean isPublic) {
        this.name = name;
        this.isPublic = isPublic;
    }

    @Override
    public String toString() {
        return "Struct(name=" + name +
        ", isPublic=" + isPublic + ")";
    }
}