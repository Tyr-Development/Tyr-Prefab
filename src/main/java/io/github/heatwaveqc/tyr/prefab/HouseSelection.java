package io.github.heatwaveqc.tyr.prefab;
/** Extra data on the native configuration, not an enum ordinal or a file path. */
public interface HouseSelection {
    boolean tyrPrefab$overrideBed();
    void tyrPrefab$overrideBed(boolean selected);
    String tyrPrefab$id();
    String tyrPrefab$digest();
    void tyrPrefab$select(String id, String digest);
}
