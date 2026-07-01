package redefenix.mochilas;

public enum BackpackTier {
    COURO("§eMochila de Couro", 9, "40b1b53674918391a07a9d00582c058f9280bc526a716c796ee5eab4be10a760", 1),
    COBRE("§6Mochila de Cobre", 18, "1e583cb771581d3b27b23f617c7b8a43dcd7220447ff95ff1960414d2350bdb9", 2),
    FERRO("§fMochila de Ferro", 27, "ddaf8edc32afb461aee0713058023101f924e2a7efa883dae72d5d57d4c053d7", 3),
    OURO("§eMochila de Ouro", 36, "cf87525ad84efd16806a26ca01984b280e5ba6403505b6f6c9803c24642abfc7", 4),
    DIAMANTE("§bMochila de Diamante", 45, "10d1b0732bf7a70de4dc01559cc5c9811068ef7b6095010382709f94093927f6", 5),
    NETHERITA("§8Mochila de Netherita", 54, "835d7cc09fffbca3e1c00d421afaa432cf71fcb09555f54523e5220d1af0f97d", 6);

    private final String displayName;
    private final int size;
    private final String texture;
    private final int tier;

    BackpackTier(String displayName, int size, String texture, int tier) {
        this.displayName = displayName;
        this.size = size;
        this.texture = texture;
        this.tier = tier;
    }

    public String getDisplayName() { return displayName; }
    public int getSize() { return size; }
    public String getTexture() { return texture; }
    public int getTier() { return tier; }

    public static BackpackTier getNext(BackpackTier current) {
        BackpackTier[] tiers = values();
        int nextIndex = current.ordinal() + 1;
        return nextIndex < tiers.length ? tiers[nextIndex] : null;
    }
}
