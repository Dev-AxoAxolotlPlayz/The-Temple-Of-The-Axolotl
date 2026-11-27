package com.devaxo.templeoftheaxolotl.promise;
import java.util.*;
import net.minecraft.world.phys.Vec3;
/** Immutable, client-readable snapshot; only the server assigns anchors. */
public record PromiseSnapshot(boolean equipped, boolean mobility, boolean mining, boolean combat, int upgrade, List<Contact> contacts) {
    /**
     * The mining pair (arms 1/5) joins combat when Combat is enabled and Mining
     * is disabled. Mobility may borrow these arms only when both modes are off.
     */
    public boolean locomotionArm(int arm) {
        int role = arm % 4;
        return mobility && (role >= 2 || (role == 1 && !mining && !combat));
    }
    public boolean enabled(int arm) {
        // A free combat/locomotion chain may temporarily help with mining.
        // Its contact, not its fixed role toggle, makes it visually active.
        if (target(arm) != null) return true;
        return switch (arm % 4) {
            case 0 -> combat;
            case 1 -> mining || combat || locomotionArm(arm);
            default -> mobility;
        };
    }
    public record Contact(int arm, Vec3 point, int face) {
        public Contact(int arm, Vec3 point) { this(arm, point, -1); }
    }
    public int face(int arm) { return contacts.stream().filter(c->c.arm()==arm).mapToInt(Contact::face).findFirst().orElse(-1); }
    public Vec3 target(int arm) { return contacts.stream().filter(c->c.arm()==arm).map(Contact::point).findFirst().orElse(null); }
    public PromiseSnapshot { contacts=List.copyOf(contacts); }
    public static final PromiseSnapshot EMPTY = new PromiseSnapshot(false,false,false,false,0,List.of());
}
