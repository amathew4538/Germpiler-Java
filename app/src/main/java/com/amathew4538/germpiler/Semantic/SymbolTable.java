package com.amathew4538.germpiler.Semantic;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class SymbolTable {
    // Stores variable name -> variable data type (e.g., "x" -> "u32")
    private final Map<String, String> variables = new HashMap<>();
    // Stores function name -> function return type (e.g., "add_numbers()" -> "u32")
    private final Map<String, String> functions = new HashMap<>();
    // Stores struct name -> struct fields (e.g., "structName" -> "x" -> "u32")
    private final Map<String, LinkedHashMap<String, String>> structs = new HashMap<>();

    // Parent scope for nested blocks (like inside functions)
    private final SymbolTable parent;

    public SymbolTable(SymbolTable parent) {
        this.parent = parent;
    }

    public void defineVariable(String name, String type) {
        variables.put(name, type);
    }

    public void defineFunction(String name, String returnType) {
        functions.put(name, returnType);
    }

    public void defineStruct(String name, LinkedHashMap<String, String> fields) {
        structs.put(name, fields);
    }

    public String lookupVariable(String name) {
        if (variables.containsKey(name)) {
            return variables.get(name);
        }
        if (parent != null) {
            return parent.lookupVariable(name);
        }
        return null;
    }

    public String lookupFunction(String name) {
        if (functions.containsKey(name)) {
            return functions.get(name);
        }
        if (parent != null) {
            return parent.lookupFunction(name);
        }
        return null;
    }
    
    public LinkedHashMap<String, String> lookupStruct(String name) {
        if (structs.containsKey(name)) {
            return structs.get(name);
        }
        if (parent != null) {
            return parent.lookupStruct(name);
        }
        return null;
    }  
}