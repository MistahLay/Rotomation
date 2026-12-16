package com.lay.rotomation.api.upgrades;

import org.joml.Vector2i;

import java.util.HashMap;
import java.util.Map;

public class UpgradeChip {

    public static final char CORE_CHAR = 'O';

    private final String id;
    private final ChipPart[][] parts;
    private final Map<Character, ChipPart> registeredParts = new HashMap<>();
    private final Vector2i corePos;

    protected UpgradeChip(String id, Map<Character, AdjacentPredicate> predicates, String... area) {
        this.id = id;
        Vector2i corePrePos = null;
        int mainWidth = area[0].length();
        this.parts = new ChipPart[area.length][mainWidth];

        for (int j = 0; j < area.length; j++) {
            String layout = area[j];
            if (mainWidth < layout.length()) throw new RuntimeException("Inconsistent chip width");
            for (int i = 0; i < layout.length(); i++) {
                char partChar = layout.charAt(i);
                if (partChar == CORE_CHAR) {
                    if (corePrePos != null) throw new RuntimeException("Cannot have more than one core in a chip");
                    else corePrePos = new Vector2i(i, j);
                }

                if (registeredParts.containsKey(partChar)) {
                    this.parts[j][i] = registeredParts.get(partChar);
                } else if (Character.isWhitespace(partChar)) {
                    this.parts[j][i] = null;
                } else {
                    registeredParts.put(partChar,
                            this.parts[j][i] = new ChipPart(this, partChar, predicates.getOrDefault(partChar, AdjacentPredicate::emptyApply)))
                    ;
                }
            }
        }

        if (corePrePos == null) throw new RuntimeException("Chip must have at least one core");

        this.corePos = corePrePos;
    }

    /**
     * Self verifies the chip's inserted area.
     */
    public boolean observeArea(UpgradeCircuit circuit){
        return true;
    }

    public String getId() {
        return id;
    }

    public int getWidth(){
        return parts[0].length;
    }

    public int getHeight() {
        return parts.length;
    }

    public ChipPart getPartAt(int x, int y) {
        return parts[y][x];
    }

    public ChipPart getPartByChar(char character) {
        return registeredParts.get(character);
    }

    public Vector2i getCorePos() {
        return corePos;
    }

    public static class ChipPart extends BoardPart {
        private final UpgradeChip parentChip;
        private final char character;
        private final AdjacentPredicate predicate;

        public ChipPart(UpgradeChip chip, char character, AdjacentPredicate predicate) {
            super(predicate);
            parentChip = chip;
            this.character = character;
            this.predicate = predicate;
        }

        public UpgradeChip getParentChip() {
            return parentChip;
        }

        public char getCharacter() {
            return character;
        }

        public String id(){
            return parentChip.getId() + "#" + character;
        }
    }

    public static class Builder {

        private String[] layout;
        private String id;
        private Map<Character, AdjacentPredicate> predicates = new HashMap<>();

        public static Builder create(String id, String... layout) {
            return new Builder(id, layout);
        }

        private Builder(String id, String... layout) {
            this.layout = layout;
            this.id = id;
        }

        public Builder addPredicate(char character, AdjacentPredicate predicate) {
            predicates.put(character, predicate);
            return this;
        }

        public UpgradeChip build() {
            return new UpgradeChip(id, predicates, layout);
        }

    }
}