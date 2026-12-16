package com.lay.rotomation.api.upgrades;

public abstract class BoardPart {

    protected final AdjacentPredicate predicate;

    protected BoardPart(AdjacentPredicate predicate) {
        this.predicate = predicate;
    }

    public AdjacentPredicate getPredicate() {
        return this.predicate;
    }

    public abstract String id();

}
