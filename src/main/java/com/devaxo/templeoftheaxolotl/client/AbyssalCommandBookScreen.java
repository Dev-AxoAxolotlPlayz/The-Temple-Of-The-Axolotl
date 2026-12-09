package com.devaxo.templeoftheaxolotl.client;

import com.devaxo.templeoftheaxolotl.entity.AbyssalAxolotlEntity;
import com.devaxo.templeoftheaxolotl.entity.NoodleTraining;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Style;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import java.util.*;

/** Page one: shared conversational prefix and named companions. Other pages: copyable phrases. */
public final class AbyssalCommandBookScreen extends Screen {
    private static final int W = 340, H = 230;
    private static final ResourceLocation INNER_PAGES = ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "textures/gui/book_of_axoluthu_inner.png");
    private static final int INDEX_PER_PAGE = 5;
    private boolean discovered(int id) { return id >= 0 && id < Long.SIZE && (loreMask & (1L << id)) != 0L; }
    private static net.minecraft.nbt.CompoundTag roster = new net.minecraft.nbt.CompoundTag();
    public static void updateRoster(String serialized) {
        try { roster = net.minecraft.nbt.TagParser.parseTag(serialized); }
        catch (com.mojang.brigadier.exceptions.CommandSyntaxException ignored) { }
        if (Minecraft.getInstance().screen instanceof AbyssalCommandBookScreen screen) screen.rebuildWidgets();
    }
    private static long loreMask;
    private int loreSelected = -1;
    private int lorePage;
    private int detailPage;
    // Small print belongs below the habitat plaque on the right-hand parchment page.
    private static final int DETAIL_LINES = 10;
    private static final int DETAIL_WIDTH = 137;
    private static final float DETAIL_TEXT_SCALE = 0.63F; // ~1 rendered pixel larger than R6
    private static final float DETAIL_LINE_HEIGHT = 9.50F;
    private java.util.List<net.minecraft.util.FormattedCharSequence> detailLines() {
        return font.split(pirateText(com.devaxo.templeoftheaxolotl.lore.AbyssalLoreText.text(loreSelected)),
                Math.round(DETAIL_WIDTH / DETAIL_TEXT_SCALE));
    }
    private int detailPages() {
        return Math.max(1, (detailLines().size() + DETAIL_LINES - 1) / DETAIL_LINES);
    }
    public static void updateLore(long mask) {
        loreMask = mask;
        if (Minecraft.getInstance().screen instanceof AbyssalCommandBookScreen screen) screen.rebuildWidgets();
    }
    private static java.util.List<String> orderedCompanionIds() {
        java.util.List<String> ids = new java.util.ArrayList<>(roster.getAllKeys());
        java.util.Map<String,Integer> order = java.util.Map.of("Abyssal",0,"Celestial",1,"Normal",2,"Spectral",3);
        ids.sort(java.util.Comparator.comparingInt((String id) ->
                order.getOrDefault(roster.getCompound(id).getString("Category"), 0))
                .thenComparing(id -> roster.getCompound(id).getString("Name"), String.CASE_INSENSITIVE_ORDER));
        return ids;
    }
    private int academyPage;
    private int companionPage;
    private int companionTab = 0;
    private static final String[] COMPANION_TABS = {"Abyssal", "Celestial", "Normal", "Spectral"};
    private java.util.List<String> visibleCompanionIds() {
        String category = COMPANION_TABS[companionTab];
        java.util.List<String> ids = new java.util.ArrayList<>();
        for (String id : orderedCompanionIds()) {
            String stored = roster.getCompound(id).getString("Category");
            if ((stored.isEmpty() ? "Abyssal" : stored).equals(category)) ids.add(id);
        }
        return ids;
    }
    /** The roster is populated by server-owned UUID checks, never rendering distance. */
    private boolean hasBondedAxoluthu() {
        for (String id : roster.getAllKeys())
            if (roster.getCompound(id).getBoolean("AxoluthuBond")) return true;
        return false;
    }

    private boolean journalTabShown;
    @Override public void tick() {
        super.tick();
        if (registryScroll && section == 1 && minecraft != null && minecraft.player != null
                && minecraft.player.tickCount % 60 == 0) requestRoster();
        if (!registryScroll && minecraft != null && minecraft.player != null
                && minecraft.player.tickCount % 20 == 0) {
            boolean bonded = hasBondedAxoluthu();
            if (bonded != journalTabShown) { journalTabShown = bonded; rebuildWidgets(); }
        }
    }
    private boolean rosterRequested;
    private void requestRoster() {
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.devaxo.templeoftheaxolotl.network.AbyssalRosterRequestPayload());
    }

    private static final ResourceLocation TITLE_FONT = ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "bony_bones");
    private static final ResourceLocation BUTTON_FONT = ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "bony_bones");
    private static Component pirateButton(String value) { return Component.literal(value).withStyle(Style.EMPTY.withFont(BUTTON_FONT)); }
    private static final ResourceLocation TEXT_FONT = ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "bony_bones");
    private static Component pirateText(String value) { return Component.literal(value).withStyle(Style.EMPTY.withFont(TEXT_FONT)); }
    private static Component pirateTitle(String value) { return Component.literal(value).withStyle(Style.EMPTY.withFont(TITLE_FONT).withBold(true)); }
    /** Display the original entity custom-name component (font, color, decorations).
     * The roster is server-supplied and the serialized name comes from vanilla entity NBT. */
    /** The registry uses vanilla font; styled nametags remain untouched in the world. */
    private Component companionName(net.minecraft.nbt.CompoundTag entry) {
        return Component.literal(entry.getString("Name"));
    }
    private int categoryCount(String category) {
        int count = 0;
        for (String id : roster.getAllKeys()) {
            String stored = roster.getCompound(id).getString("Category");
            if ((stored.isEmpty() ? "Abyssal" : stored).equals(category)) count++;
        }
        return count;
    }

    private static final int PER_PAGE = 5;
    private static final net.minecraft.resources.ResourceLocation BODY_FONT = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("temple_of_the_axolotl", "bony_bones");
    private static Component styled(String text, net.minecraft.resources.ResourceLocation font) {
        return Component.literal(text).withStyle(net.minecraft.network.chat.Style.EMPTY.withFont(font));
    }
    private void drawInk(GuiGraphics g, Object value, int x, int y, int color, boolean shadow) {
        if (value instanceof net.minecraft.util.FormattedCharSequence seq) g.drawString(font, seq, x, y, color, shadow);
        else if (value instanceof Component component) g.drawString(font, component, x, y, color, shadow);
        else g.drawString(font, styled(String.valueOf(value), BODY_FONT), x, y, color, shadow);
    }

    private static final String[][] BUILT_INS = {
        {"Follow", "follow me"}, {"Sit", "sit"}, {"Stay", "stay"},
        {"Stop", "stop"}, {"Fetch logs", "fetch me 16 logs"},
        {"Crafting materials", "fetch me the things to make three pistons"},
        {"Protect me", "please protect me"}
    };
    private final Map<String, List<String>> commands;
    private String selected;
    private int page, scroll;
    private int section = 0;
    private boolean confirmForget;
    private final boolean registryScroll;
    private long openedAt;
    private AbyssalCommandBookScreen(ItemStack book, boolean registryScroll) {
        super(Component.literal(registryScroll ? "Abyssal Companion Registry" : "Book of Axoluthu"));
        this.registryScroll = registryScroll;
        this.section = registryScroll ? 1 : 0;
        this.openedAt = System.currentTimeMillis();
        commands = new LinkedHashMap<>(NoodleTraining.getCommands(book));
    }
    public static void open(ItemStack book) { Minecraft.getInstance().setScreen(new AbyssalCommandBookScreen(book, false)); }
    public static void openRegistry(ItemStack book) { Minecraft.getInstance().setScreen(new AbyssalCommandBookScreen(book, true)); }
    private List<String[]> entries() {
        List<String[]> entries = new ArrayList<>();
        Collections.addAll(entries, BUILT_INS);
        commands.keySet().forEach(phrase -> entries.add(new String[]{"Training Medal", phrase}));
        return entries;
    }
    private int pageCount() { return 1 + Math.max(1, (entries().size() + PER_PAGE - 1) / PER_PAGE); }
    private String firstName() {
        if (minecraft == null || minecraft.player == null || minecraft.level == null) return "<name>";
        UUID uuid = minecraft.player.getUUID();
        for (var entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof AbyssalAxolotlEntity a && a.isTame() && a.getCustomName() != null
                    && uuid.equals(a.getOwnerUUID())) return a.getCustomName().getString();
        }
        return "<name>";
    }
    private String fullPhrase(String phrase) {
        return "hey " + firstName() + ", could you " + phrase;
    }
    private void copy(String phrase) {
        if (minecraft != null) minecraft.keyboardHandler.setClipboard(fullPhrase(phrase));
    }
    @Override protected void init() {
        super.init();
        if (!rosterRequested) { rosterRequested = true; requestRoster(); }
        int x = (width - W) / 2, y = (height - H) / 2;
        if (selected == null) page = Math.max(0, Math.min(page, pageCount() - 1));
        journalTabShown = !registryScroll && hasBondedAxoluthu();
        // Red enamel and gold bookmark ribbons mounted on the page edges instead of
        // wide temporary gray buttons across the top. They are genuine clickable widgets.
        if (!registryScroll) {
            addRenderableWidget(new BookBookmarkButton(x - 13, y + 58, 24, 102,
                    pirateButton("Field Guide"), true, true, () -> {
                section = 0;
                companionPage = 0; rosterRequested = false; selected = null;
                loreSelected = -1; page = 0; scroll = 0;
                rebuildWidgets();
            }));
            if (journalTabShown) {
                addRenderableWidget(new BookBookmarkButton(x + W - 11, y + 55, 24, 135,
                        pirateButton("Architect's Journal"), false, false, () ->
                        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                                new com.devaxo.templeoftheaxolotl.network.AxoluthuJournalRequestPayload())));
            }
        }
        if (registryScroll) {
            String[] ribbons = {"Registry", "Academy"};
            for (int i = 0; i < ribbons.length; i++) {
                final int next = i;
                addRenderableWidget(new RibbonButton(x + W - 3, y + 58 + i * 40, 91, 22,
                        pirateButton(ribbons[i]), () -> {
                    section = next == 0 ? 1 : 3;
                    selected = null; page = 0; scroll = 0; companionPage = 0; rebuildWidgets();
                }));
            }
        }
        // Category ribbons live on the LEFT, only while viewing Registry.
        if (registryScroll && section == 1) {
            for (int i = 0; i < COMPANION_TABS.length; i++) {
                final int category = i;
                addRenderableWidget(new RibbonButton(x - 89, y + 62 + i * 38, 91, 22,
                        pirateButton(COMPANION_TABS[i] + " (" + categoryCount(COMPANION_TABS[i]) + ")"), () -> {
                    companionTab = category;
                    companionPage = 0;
                    rebuildWidgets();
                }));
            }
        }
        addRenderableWidget(Button.builder(pirateButton("<"), b -> {
            if (section == 0 && loreSelected >= 0) detailPage = Math.max(0, detailPage - 1);
            else if (section == 0) lorePage = Math.max(0,lorePage-1);
            else if (selected != null) scroll = Math.max(0, scroll - 5);
            else if (section == 3) academyPage = Math.max(0, academyPage - 1);
            else if (section == 1) companionPage = Math.max(0, companionPage - 1);
            else page = Math.max(0, page - 1);
            rebuildWidgets();
        }).bounds(x + 16, y + 196, 26, 20).build());
        addRenderableWidget(Button.builder(pirateButton(">"), b -> {
            if (section == 0 && loreSelected >= 0) detailPage = Math.min(detailPages() - 1, detailPage + 1);
            else if (section == 0) lorePage = Math.min((com.devaxo.templeoftheaxolotl.lore.AbyssalLoreIndex.visibleCount()-1)/5,lorePage+1);
            else if (selected != null) scroll = Math.min(Math.max(0, commands.getOrDefault(selected, List.of()).size() - 5), scroll + 5);
            else if (section == 3) academyPage = Math.min(Math.max(0, academyIds().size() - 1), academyPage + 1);
            else if (section == 1) companionPage = Math.min(Math.max(0, (visibleCompanionIds().size() - 1) / 5), companionPage + 1);
            else page = Math.min(pageCount() - 1, page + 1);
            rebuildWidgets();
        }).bounds(x + 298, y + 196, 26, 20).build());
        // The index has a decorative Contents caption; a detail page has a real Back button.
        if (section == 0 && loreSelected >= 0) {
            addRenderableWidget(Button.builder(pirateButton("Back to Field Guide"), b -> {
                loreSelected = -1;
                rebuildWidgets();
            }).bounds(x + 99, y + 196, 142, 20).build());
        }
        if (section == 0 && loreSelected < 0) {
            var names = com.devaxo.templeoftheaxolotl.lore.AbyssalLoreIndex.ENTRIES;
            for (int i=0;i<5 && lorePage*5+i<com.devaxo.templeoftheaxolotl.lore.AbyssalLoreIndex.visibleCount();i++) {
                final int idx=com.devaxo.templeoftheaxolotl.lore.AbyssalLoreIndex.visibleId(lorePage*5+i);
                boolean unlocked=discovered(idx);
                addRenderableWidget(new LoreEntryButton(x+23,y+72+i*24,139,19,
                        pirateButton(unlocked ? names[idx] : "???  Undiscovered"),unlocked,() -> {
                    loreSelected=idx; detailPage=0; rebuildWidgets();
                }));
            }
        }
        if (section == 1) {
            for (int tab = 0; !registryScroll && tab < COMPANION_TABS.length; tab++) {
                final int next = tab;
                addRenderableWidget(Button.builder(pirateButton(
                        (tab == companionTab ? "[" : "") + COMPANION_TABS[tab] +
                        (tab == companionTab ? "]" : "")), b -> {
                    companionTab = next;
                    companionPage = 0;
                    rebuildWidgets();
                }).bounds((registryScroll ? x + W - 3 : x + 22 + tab * 99), (registryScroll ? y + 67 + tab * 37 : y + 80), (registryScroll ? 87 : 96), 18).build());
            }
            java.util.List<String> ids = visibleCompanionIds();
            for (int i = 0; i < 5 && companionPage * 5 + i < ids.size(); i++) {
                String id = ids.get(companionPage * 5 + i);
                var entry = roster.getCompound(id);
                String state = entry.getString("State");
                boolean docked = entry.getBoolean("ReefDocked");
                String action = docked ? "Undock" : state.equals("active") ? "Recall" : state.equals("stored") ? "Summon" : state.equals("pending") ? "Queued" : entry.contains("RevivalAction") ? entry.getString("RevivalAction") : "Awaiting Revival";
                final int actionColor = state.equals("stored") ? 0xFF3176D1
                        : state.equals("revive") ? 0xFFC73945 : 0xFF777777;
                addRenderableWidget(new CompanionActionButton(x + 235, y + 102 + i * 16,
                        77, 16, pirateButton(action), actionColor,
                        !state.equals("pending")&&!action.equals("Awaiting Revival"), () ->
                        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                                new com.devaxo.templeoftheaxolotl.network.AbyssalCompanionActionPayload(id))));
            }
        }
        if (section == 2 && selected == null && page > 0) {
            List<String[]> all = entries();
            int start = (page - 1) * PER_PAGE;
            for (int i = 0; i < PER_PAGE && start + i < all.size(); i++) {
                String[] entry = all.get(start + i);
                int yy = y + 71 + i * 24;
                addRenderableWidget(Button.builder(pirateButton("Copy"), b -> copy(entry[1]))
                        .bounds(x + 266, yy, 51, 19).build());
                if (commands.containsKey(entry[1])) {
                    addRenderableWidget(Button.builder(pirateButton("View"), b -> {
                        selected = entry[1]; scroll = 0; confirmForget = false; rebuildWidgets();
                    }).bounds(x + 210, yy, 51, 19).build());
                }
            }
        } else if (section == 2 && selected != null) {
            addRenderableWidget(Button.builder(pirateButton("Copy"), b -> copy(selected))
                    .bounds(x + 224, y + 163, 75, 20).build());
            addRenderableWidget(Button.builder(pirateButton(confirmForget ? "Confirm Forget" : "Forget Command"), b -> {
                if (!confirmForget) { confirmForget = true; rebuildWidgets(); return; }
                if (minecraft != null && minecraft.getConnection() != null)
                    minecraft.getConnection().sendCommand("tota_noodle_forget " + selected);
                commands.remove(selected); selected = null; page = 1; scroll = 0; confirmForget = false; rebuildWidgets();
            }).bounds(x + 40, y + 163, 170, 20).build());
        }
    }
    // This screen is shared by Book of Axoluthu and the separate Companion Registry.
    // Screen.render() invokes renderBackground() a second time from super.render(),
    // which blurs the parchment after we've painted it (but before buttons).
    // Apply the game's world blur exactly once, before the entire book UI.
    private boolean backgroundDrawnThisFrame;

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float partial) {
        if (backgroundDrawnThisFrame) return;
        backgroundDrawnThisFrame = true;
        super.renderBackground(g, mx, my, partial);
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        backgroundDrawnThisFrame = false;
        renderBackground(g, mx, my, partial);
        int x = (width - W) / 2, y = (height - H) / 2;
        if (registryScroll) {
            // The rollers remain fixed while the parchment unfurls between them.
            int elapsed = (int)Math.min(750, System.currentTimeMillis() - openedAt);
            float t = elapsed / 750.0F;
            float eased = 1.0F - (1.0F - t) * (1.0F - t);
            int bottom = y + 12 + (int)((H - 24) * eased);
            g.fill(x + 9, y + 12, x + W - 9, bottom, 0xFFF1DEB5);
            g.fill(x + 3, y + 5, x + W - 3, y + 18, 0xFF493020);
            g.fill(x, y + 4, x + 13, y + 19, 0xFFD5AA55);
            g.fill(x + W - 13, y + 4, x + W, y + 19, 0xFFD5AA55);
            g.fill(x + 3, bottom - 4, x + W - 3, bottom + 8, 0xFF493020);
            g.fill(x, bottom - 5, x + 13, bottom + 9, 0xFFD5AA55);
            g.fill(x + W - 13, bottom - 5, x + W, bottom + 9, 0xFFD5AA55);
            // Three matching left-hand velvet ribbons, only on the Registry page.
            if (section == 1) {
                for (int i = 0; i < COMPANION_TABS.length; i++) {
                    int ry = y + 62 + i * 38;
                    int rx = x - 89;
                    int shade = i == companionTab ? 0xFF9E293B : 0xFF671A2B;
                    g.fill(rx, ry - 3, rx + 94, ry + 22, shade);
                    g.fill(rx, ry - 3, rx + 94, ry - 1, 0xFFD6AC63);
                    g.fill(rx, ry + 20, rx + 94, ry + 22, 0xFFD6AC63);
                    g.fill(rx, ry + 22, rx + 12, ry + 27, shade);
                }
            }
            // Deep crimson ribbon tabs, gold trim, protruding beyond the writing area.
            for (int i = 0; i < 2; i++) {
                int ry = y + 58 + i * 40;
                int rx = x + W - 6;
                g.fill(rx, ry - 3, rx + 94, ry + 22, 0xFF9E293B);
                g.fill(rx, ry - 3, rx + 94, ry - 1, 0xFFD6AC63);
                g.fill(rx, ry + 20, rx + 94, ry + 22, 0xFFD6AC63);
                // Pointed velvet tail, framed by a fine gold stitch.
                g.fill(rx + 82, ry + 22, rx + 94, ry + 27, 0xFF671A2B);

            }
        } else {
            // Ornate midnight-enamel and gold compasswork from the Book of Axoluthu cover.
            // The two parchment writing panels remain warm and readable.
            g.blit(INNER_PAGES, x, y, W, H, 0, 0, 680, 460, 680, 460);
        }
        if (registryScroll && System.currentTimeMillis() - openedAt < 750L) return;
        // Bony Bones font trial: bold title, no Minecraft text shadow.
        Component titleText = pirateTitle(registryScroll ? "Abyssal Companion Registry" : "Book of Axoluthu");
        float titleScale = registryScroll ? 1.25F : Math.min(0.90F, 238.0F / Math.max(1, font.width(titleText)));
        g.pose().pushPose();
        // Keep the heading below the top wooden roller on the animated scroll.
        g.pose().translate(width / 2.0F, y + (registryScroll ? 30.0F : 12.0F), 0.0F);
        g.pose().scale(titleScale, titleScale, 1.0F);
        g.drawString(font, titleText, -font.width(titleText) / 2, 0, registryScroll ? 0xFF533B27 : 0xFFB6F6FF, false);
        g.pose().popPose();
        if (section == 0) {
            if (loreSelected >= 0 && loreSelected < com.devaxo.templeoftheaxolotl.lore.AbyssalLoreIndex.ENTRIES.length && discovered(loreSelected)) {
                // Same lore discovery view for ALL entries, including the eighteen additions.
                var names = com.devaxo.templeoftheaxolotl.lore.AbyssalLoreIndex.ENTRIES;
                var art = AbyssalLoreIllustrations.forId(loreSelected);
                // The creature/biome title belongs above the LEFT illustration,
                // never across the hinge between the two pages.
                drawLoreEntryTitle(g, names[loreSelected], x + 85, y + 60);

                // The entire art slot now works for creature portraits, biomes
                // and important landmarks. No more empty biome illustration area.
                if (art != null) {
                    g.fill(x + 24, y + 77, x + 146, y + 191, 0xFFC28C45);
                    g.fill(x + 26, y + 79, x + 144, y + 189, 0xFF122C4C);
                    // Portraits are unshaded, true-color artwork. Reset any inherited
                    // shader tint before drawing them at full RGBA brightness.
                    com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                    g.blit(art.texture(), x + 29, y + 81, 112, 105, 0, 0,
                            art.texturePixels(), art.texturePixels(),
                            art.texturePixels(), art.texturePixels());
                    com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                }

                // A separate top-of-right-page plaque gives habitat its own home.
                // The text is sized to fit; it cannot overlap the lore paragraph.
                String habitat = AbyssalLoreIllustrations.habitat(loreSelected);
                g.fill(x + 178, y + 55, x + 321, y + 95, 0xFFC0924F);
                g.fill(x + 180, y + 57, x + 319, y + 93, 0xFF102943);
                g.fill(x + 183, y + 59, x + 316, y + 91, 0xFF143351);
                Component plaqueTitle = pirateText("HABITAT");
                g.pose().pushPose();
                g.pose().translate(x + 249.0F, y + 62.0F, 0.0F);
                g.pose().scale(0.48F, 0.48F, 1.0F);
                g.drawString(font, plaqueTitle, -font.width(plaqueTitle) / 2, 0, 0xFFE9C57B, false);
                g.pose().popPose();
                // Use the natural delimiter to make long Y-ranges legible.
                String[] habitatParts = habitat.split("\\s*\\|\\s*", 2);
                if (habitatParts.length == 2) {
                    drawPlaqueLine(g, habitatParts[0], x + 249, y + 74, 118);
                    drawPlaqueLine(g, habitatParts[1], x + 249, y + 83, 118);
                } else {
                    drawPlaqueLine(g, habitat, x + 249, y + 78, 118);
                }

                // Scaled, correctly wrapped prose; up to eleven lines on this leaf.
                // This also avoids nearly-empty overflow pages caused by the old
                // ten-full-size-line limit and footer habitat label.
                var detail = detailLines();
                int firstLine = detailPage * DETAIL_LINES;
                g.pose().pushPose();
                g.pose().translate(x + 181.0F, y + 97.0F, 0.0F);
                g.pose().scale(DETAIL_TEXT_SCALE, DETAIL_TEXT_SCALE, 1.0F);
                for (int i = 0; i < DETAIL_LINES && firstLine + i < detail.size(); i++) {
                    g.drawString(font, detail.get(firstLine + i), 0,
                            Math.round(i * DETAIL_LINE_HEIGHT / DETAIL_TEXT_SCALE),
                            0xFF493226, false);
                }
                g.pose().popPose();
                // No page fraction: arrows remain the only page navigation.
            } else {
                drawInk(g,pirateText("Abyssal Field Guide"),x+24,y+55,0xFF503B27,false);
                int total=com.devaxo.templeoftheaxolotl.lore.AbyssalLoreIndex.visibleCount();
                int known=0;
                for(int i=0;i<total;i++) if(discovered(com.devaxo.templeoftheaxolotl.lore.AbyssalLoreIndex.visibleId(i))) known++;
                drawInk(g,pirateText("Recovered " + known + " / " + total),x+187,y+84,0xFF126A80,false);
                drawInk(g,pirateText("Only discovered lore"),x+185,y+119,0xFF66503B,false);
                drawInk(g,pirateText("reveals its name."),x+185,y+130,0xFF66503B,false);
                Component loreHint=pirateText("Seek Abyssal Lore Blocks to unveil hidden pages.");
                g.pose().pushPose();
                g.pose().translate(x+W/2.0F,y+211.0F,0.0F);
                g.pose().scale(0.66F,0.66F,1);
                g.drawString(font,loreHint,-font.width(loreHint)/2,0,0xFFADEFFA,false);
                g.pose().popPose();
            }
        } else if (section == 1) {
            drawInk(g, pirateText("Companion Registry"), x + 24, y + 62, 0xFF533B27, false);
            java.util.List<String> ids = visibleCompanionIds();
            int line = 0;
            for (int index = companionPage * 5; index < ids.size() && line < 5; index++) {
                String id = ids.get(index);
                var entry = roster.getCompound(id);
                String state = entry.getString("State");
                int color = 0xFF533B27;
                // Draw the actual inscribed name component, not a plain-string substitute.
                // Its font/color survive recall and revival through the saved entity NBT.
                Component name = companionName(entry);
                if (entry.getBoolean("ReefDocked")) {
                    // Keep the real name intact; only append the location to this
                    // Registry display. Scaled text fits the existing book column.
                    name = name.copy().append(Component.literal("  (" + entry.getInt("DockX") + ", "
                            + entry.getInt("DockY") + ", " + entry.getInt("DockZ") + ")"));
                }
                g.pose().pushPose();
                g.pose().translate(x + 30, y + 105 + line * 16, 0);
                // Medal records now have their own Academy page.
                int availableNameWidth = 198;
                float scale = font.width(name) > availableNameWidth ? (float)availableNameWidth / font.width(name) : 1.0F;
                g.pose().scale(scale, scale, 1.0F);
                g.drawString(font, name, 0, 0, color, false);
                g.pose().popPose();
                line++;
            }
            if (line == 0) drawInk(g, "No companions registered yet.", x + 30, y + 105, 0xFF765B42, false);
        } else if (section == 3) {
            renderAcademy(g, mx, my, x, y);
        } else if (selected != null) {
            wrapped(g, selected, x + 23, y + 58, 290, 0xFF60452D, 2);
            List<String> tasks = commands.getOrDefault(selected, List.of());
            drawInk(g, tasks.size() + " tasks", x + 23, y + 80, 0xFF806A50, false);
            for (int i = 0; i < 5 && scroll + i < tasks.size(); i++)
                wrapped(g, (scroll + i + 1) + ". " + tasks.get(scroll + i), x + 24, y + 96 + i * 13, 290, 0xFF4C3C2E, 1);
        } else if (page == 0) {
            // Command introduction belongs below the section tabs (which end at y + 49).
            // Companion names belong exclusively in the Abyss Companions section.
            drawInk(g, "Talking to Your Companion", x + 24, y + 65, 0xFF533B27, false);
            drawInk(g, "Command prefix:", x + 24, y + 89, 0xFF533B27, false);
            wrapped(g, "hey <name>, could you <action>", x + 24, y + 105, 290, 0xFF765B42, 2);
            wrapped(g, "You can say please before the action or at the end.", x + 24, y + 136, 290, 0xFF765B42, 2);
            wrapped(g, "Turn the page for commands and copyable phrases.", x + 24, y + 165, 290, 0xFF765B42, 1);
        } else {
            drawInk(g, "Command phrases", x + 24, y + 55, 0xFF533B27, false);
            List<String[]> all = entries();
            int start = (page - 1) * PER_PAGE;
            for (int i = 0; i < PER_PAGE && start + i < all.size(); i++) {
                String[] entry = all.get(start + i);
                drawInk(g, entry[0] + ":", x + 24, y + 68 + i * 24, 0xFF806A50, false);
                wrapped(g, entry[1], x + 24, y + 80 + i * 24, commands.containsKey(entry[1]) ? 176 : 235, 0xFF4C3C2E, 1);
            }
        }
        if (section == 2 && selected == null) {
            Component counter = pirateText((page + 1) + " / " + pageCount());
            g.drawString(font, counter, (width - font.width(counter)) / 2, y + 185, 0xFF765B42, false);
        }

        // Delay interactive widgets until the unfurl completes.
        if (!registryScroll || System.currentTimeMillis() - openedAt >= 750L){
            super.render(g, mx, my, partial);
            if (section==3) renderAcademyTooltips(g,mx,my,x,y);
        }
    }


    /** Keep long discovery names legible in the narrow heading above the illustration. */
    private void drawLoreEntryTitle(GuiGraphics g, String title, int centerX, int topY) {
        Component whole = pirateTitle(title);
        String[] words = title.split(" ");
        if (words.length < 2 || font.width(whole) <= 225) {
            drawCenteredLoreTitleLine(g, whole, centerX, topY, 0.80F);
            return;
        }
        int bestSplit = 1;
        int bestWidth = Integer.MAX_VALUE;
        for (int i = 1; i < words.length; i++) {
            Component before = pirateTitle(String.join(" ", java.util.Arrays.copyOfRange(words, 0, i)));
            Component after = pirateTitle(String.join(" ", java.util.Arrays.copyOfRange(words, i, words.length)));
            int widest = Math.max(font.width(before), font.width(after));
            if (widest < bestWidth) { bestWidth = widest; bestSplit = i; }
        }
        drawCenteredLoreTitleLine(g,
                pirateTitle(String.join(" ", java.util.Arrays.copyOfRange(words, 0, bestSplit))),
                centerX, topY - 5, 0.59F);
        drawCenteredLoreTitleLine(g,
                pirateTitle(String.join(" ", java.util.Arrays.copyOfRange(words, bestSplit, words.length))),
                centerX, topY + 6, 0.59F);
    }

    private void drawCenteredLoreTitleLine(GuiGraphics g, Component line,
                                           int centerX, int topY, float maximumScale) {
        float scale = Math.min(maximumScale, 139.0F / Math.max(1, font.width(line)));
        g.pose().pushPose();
        g.pose().translate(centerX, topY, 0);
        g.pose().scale(scale, scale, 1);
        g.drawString(font, line, -font.width(line) / 2, 0, 0xFF34243A, false);
        g.pose().popPose();
    }

    private void drawPlaqueLine(GuiGraphics g, String text, int centerX, int topY, int maximumWidth) {
        Component value = pirateText(text);
        float textScale = Math.min(0.44F, maximumWidth / (float)Math.max(1, font.width(value)));
        g.pose().pushPose();
        g.pose().translate(centerX, topY, 0.0F);
        g.pose().scale(textScale, textScale, 1.0F);
        g.drawString(font, value, -font.width(value) / 2, 0, 0xFFABF2F8, false);
        g.pose().popPose();
    }

    // Registry-only display: the five slots are passive indicators, not item inventories.
    private static final String[] INNATE_IDS={"creeper_sense","blink","impervious","devilish","angelic","berserker","tank","prospector","ghost","gill_knowledge","green_flippers","driller"};
    private static String displayInnate(String id){
        return switch(id){case "creeper_sense" -> "Creeper Sense";
            case "blink" -> "Blink"; case "impervious" -> "Impervious";
            case "devilish" -> "Devilish"; case "angelic" -> "Angelic";
            case "berserker" -> "Berserker"; case "tank" -> "Tank";
            case "driller" -> "Driller"; case "gill_knowledge" -> "Gill Knowledge"; case "green_flippers" -> "Green Flippers";
            case "prospector" -> "Prospector"; case "ghost" -> "Ghost";
            default -> "Untrained";};
    }
    private static String innateDescription(String id){
        return switch(id){
            case "creeper_sense" -> "One-hit Creeper attacks; faster strikes";
            case "blink" -> "Teleportation and owner rescue";
            case "impervious" -> "Immune to incoming damage";
            case "devilish" -> "+50% damage, +25% attack speed; fireproof";
            case "angelic" -> "Flight, fall safety and radiant particles";
            case "berserker" -> "+100% damage/speed; -20 max health";
            case "tank" -> "+50% damage, +100% HP, +30 armor, +20 toughness";
            case "driller" -> "Drill: mine connected ore deposits";
            case "gill_knowledge" -> "Crafted fetches cost XP and double cooldown";
            case "green_flippers" -> "Garden: harvest +5 XP, bonemeal -2 XP";
            case "prospector" -> "15% chance to double a completed Fetch order";
            case "ghost" -> "Places soul lanterns; peaceful; slower Fetch";
            default -> "";};
    }
    private static net.minecraft.world.item.Item innateIcon(String innate){
        return switch(innate){
            case "creeper_sense" -> net.minecraft.world.item.Items.TNT;
            case "blink" -> net.minecraft.world.item.Items.ENDER_PEARL;
            case "impervious" -> net.minecraft.world.item.Items.NETHERITE_BLOCK;
            case "devilish" -> net.minecraft.world.item.Items.MAGMA_BLOCK;
            case "angelic" -> net.minecraft.world.item.Items.GLOWSTONE;
            case "berserker" -> net.minecraft.world.item.Items.IRON_SWORD;
            case "tank" -> net.minecraft.world.item.Items.IRON_BLOCK;
            case "driller" -> net.minecraft.world.item.Items.DIAMOND_PICKAXE;
            case "gill_knowledge" -> net.minecraft.world.item.Items.WRITABLE_BOOK;
            case "green_flippers" -> net.minecraft.world.item.Items.POISONOUS_POTATO;
            case "prospector" -> net.minecraft.world.item.Items.DIAMOND;
            case "ghost" -> net.minecraft.world.item.Items.SOUL_LANTERN;
            case "demi", "quasi_demi" -> com.devaxo.templeoftheaxolotl.item.ModItems.NOODLE_FUSED_DEMI_MEDAL.get();
            default -> net.minecraft.world.item.Items.AIR;};
    }
    /** An Allfather diploma has ten innate slots; Baby Noodles remain at five. */
    private static int academyCapacity(net.minecraft.nbt.CompoundTag entry){
        return entry.getString("EntityType").endsWith(":axolotl_allfather") ? 10 : 5;
    }
    /** Three visible slots per medal: Quasi symbol + two Demi symbols, or Demi trait / symbol / trait. */
    private static java.util.List<String> displaySlots(net.minecraft.nbt.CompoundTag entry){
        net.minecraft.nbt.CompoundTag medalData = entry.contains("NoodleInnates", net.minecraft.nbt.Tag.TAG_LIST)
                ? entry : entry.getCompound("Entity");
        java.util.List<String> traits=com.devaxo.templeoftheaxolotl.entity.NoodleInnates.readTraits(medalData);
        java.util.Set<String> used=new java.util.HashSet<>();
        java.util.List<String> slots=new java.util.ArrayList<>();
        var groups=medalData.getList("NoodleMedalGroups",net.minecraft.nbt.Tag.TAG_STRING);
        for(int i=0;i<groups.size();i++){
            String[] parts=groups.getString(i).split(":");
            if(parts.length==5 && parts[0].equals("quasi")){
                java.util.Set<String> unique=new java.util.HashSet<>(java.util.Arrays.asList(parts).subList(1,5));
                if(unique.size()!=4 || !traits.containsAll(unique) || !java.util.Collections.disjoint(unique,used))continue;
                slots.add("quasi:"+String.join(":",java.util.Arrays.copyOfRange(parts,1,5)));
                slots.add("quasi_demi:"+parts[1]+":"+parts[2]);
                slots.add("quasi_demi:"+parts[3]+":"+parts[4]);
                used.addAll(unique);
            }else if(parts.length==3 && parts[0].equals("demi")){
                if(!traits.contains(parts[1]) || !traits.contains(parts[2]) || used.contains(parts[1]) || used.contains(parts[2]))continue;
                slots.add("fusion:"+parts[1]);slots.add("demi");slots.add("fusion:"+parts[2]);
                used.add(parts[1]);used.add(parts[2]);
            }
        }
        // Legacy saves may have Demi pair metadata instead of medal groups.
        var oldPairs=medalData.getList("NoodleDemiPairs",net.minecraft.nbt.Tag.TAG_STRING);
        for(int i=0;i<oldPairs.size();i++){
            String[] pair=oldPairs.getString(i).split(":");
            if(pair.length==2 && traits.contains(pair[0]) && traits.contains(pair[1])
                    && !used.contains(pair[0]) && !used.contains(pair[1])){
                slots.add("fusion:"+pair[0]);slots.add("demi");slots.add("fusion:"+pair[1]);
                used.add(pair[0]);used.add(pair[1]);
            }
        }
        for(String trait:traits)if(!used.contains(trait))slots.add(trait);
        int capacity=academyCapacity(entry);
        while(slots.size()<capacity)slots.add("");
        return slots.subList(0,Math.min(capacity,slots.size()));
    }
    private java.util.List<String> academyIds() {
        java.util.List<String> ids = new java.util.ArrayList<>();
        for (String id : orderedCompanionIds())
            if (com.devaxo.templeoftheaxolotl.entity.AbyssalCompanionRegistry.noodleCategory(roster.getCompound(id).getString("Category"))
                    || academyCapacity(roster.getCompound(id))==10) ids.add(id);
        return ids;
    }
    private net.minecraft.nbt.CompoundTag academyData(net.minecraft.nbt.CompoundTag entry) {
        return entry.contains("NoodleInnates",net.minecraft.nbt.Tag.TAG_LIST) ? entry : entry.getCompound("Entity");
    }
    private void renderAcademy(GuiGraphics g,int mx,int my,int x,int y) {
        java.util.List<String> ids=academyIds();
        if(ids.isEmpty()) {drawInk(g,"No enrolled Baby Noodles yet.",x+25,y+100,0xFF60452D,false);return;}
        academyPage=Math.min(academyPage,ids.size()-1);
        var entry=roster.getCompound(ids.get(academyPage));
        var data=academyData(entry);
        java.util.List<String> learned=com.devaxo.templeoftheaxolotl.entity.NoodleInnates.readTraits(data);
        java.util.List<String> slots=displaySlots(entry);
        drawInk(g,pirateTitle("Celestial Noodle Academy"),x+24,y+57,0xFF593B26,false);
        drawInk(g,companionName(entry),x+24,y+75,0xFF713A48,false);
        drawInk(g,"Diploma " +(academyPage+1)+" / "+ids.size(),x+215,y+75,0xFF755B42,false);
        double hp=entry.contains("NoodleHealth",net.minecraft.nbt.Tag.TAG_FLOAT) ? entry.getFloat("NoodleHealth") : data.getFloat("Health");
        double max=entry.contains("NoodleMaxHealth",net.minecraft.nbt.Tag.TAG_FLOAT) ? entry.getFloat("NoodleMaxHealth") : data.getFloat("NoodleMaxHealth");
        drawInk(g,max>0?String.format(java.util.Locale.ROOT,"Health: %.1f / %.1f HP",hp,max):"Health: awaiting live status",x+24,y+91,0xFF7B3E42,false);
        int capacity=academyCapacity(entry);
        drawInk(g,"Innate training - "+data.getInt("NoodleInnateSlots")+" / "+capacity+" slots",x+24,y+108,0xFF533B27,false);
        if(com.devaxo.templeoftheaxolotl.entity.AbyssalCompanionRegistry.noodleCategory(entry.getString("Category"))){int xp=entry.getInt("NoodleXP"),lv=com.devaxo.templeoftheaxolotl.entity.NoodleProgression.level(xp);drawInk(g,"Lv.: "+lv,x+190,y+91,0xFF533B27,false);drawInk(g,lv==50?"XP: "+xp+" (MAX)":"XP: "+com.devaxo.templeoftheaxolotl.entity.NoodleProgression.progress(xp)+" : "+com.devaxo.templeoftheaxolotl.entity.NoodleProgression.threshold(lv),x+190,y+101,0xFF533B27,false);}
        for(int i=0;i<capacity;i++){
            int sx=x+26+(i%5)*57,sy=y+124+(i/5)*26;
            String value=slots.get(i);
            g.fill(sx,sy,sx+51,sy+24,0xFFD6AC63);
            g.fill(sx+2,sy+2,sx+49,sy+22,0xFF2B2434);
            if(value.startsWith("quasi:")){
                int cx=sx+25,cy=sy+12;
                for(int yy=-8;yy<=8;yy++)for(int xx=-8;xx<=8;xx++){
                    if(xx*xx+yy*yy>64)continue;
                    boolean light=yy>=0;
                    if(xx*xx+(yy+(yy<0?4:-4))*(yy+(yy<0?4:-4))<=16)light=!light;
                    if(xx==0&&Math.abs(yy)==4)light=!light;
                    g.fill(cx+xx,cy+yy,cx+xx+1,cy+yy+1,light?0xFFFFF0C8:0xFF16101E);
                }
            }else if(value.isEmpty())g.drawCenteredString(font,"+",sx+25,sy+8,0xFFFFD779);
            else{
                String trait=value.startsWith("fusion:")?value.substring(7):value.startsWith("quasi_demi:")?"quasi_demi":value;
                var item=innateIcon(trait);
                if(item!=net.minecraft.world.item.Items.AIR){
                    g.pose().pushPose();g.pose().translate(sx+17,sy+4,0);g.renderItem(new net.minecraft.world.item.ItemStack(item),0,0);g.pose().popPose();
                }
            }
        }
        int academyOffset=capacity==10?26:0;
        drawInk(g,"Mastered: "+learned.size()+" innate abilities",x+24,y+155+academyOffset,0xFF60452D,false);
        java.util.List<String> synergy=new java.util.ArrayList<>();
        if(learned.contains("driller")&&learned.contains("angelic")&&learned.contains("prospector"))synergy.add("Lucky Noodle Co. + Workaholic: Fortune V");
        else if(learned.contains("driller")&&learned.contains("prospector"))synergy.add("Lucky Noodle Co.: Fortune III");
        else if(learned.contains("driller")&&learned.contains("angelic"))synergy.add("Workaholic: Fortune IV, auto-smelt");
        if(learned.contains("driller")&&learned.contains("ghost"))synergy.add("Haunted Driller: no line of sight");
        if(learned.contains("ghost")&&learned.contains("angelic"))synergy.add("Heavenly Lamplighter: aerial soul lanterns");
        if(learned.contains("ghost")&&learned.contains("prospector"))synergy.add("Phantom Prospector: 30% lucky finds");
        if(learned.contains("devilish")&&learned.contains("prospector"))synergy.add("Infernal Prospector: smelt raw ores");
        drawInk(g,"Synergies:",x+24,y+169+academyOffset,0xFF713A48,false);
        if(synergy.isEmpty())drawInk(g,"None discovered",x+95,y+169+academyOffset,0xFF765B42,false);
        else for(int i=0;i<Math.min(2,synergy.size());i++)
            drawInk(g,synergy.get(i),x+24,y+180+academyOffset+i*11,0xFF60452D,false);
    }
    private void renderAcademyTooltips(GuiGraphics g,int mx,int my,int x,int y){
        java.util.List<String> ids=academyIds();if(ids.isEmpty())return;
        var entry=roster.getCompound(ids.get(Math.min(academyPage,ids.size()-1)));
        java.util.List<String> slots=displaySlots(entry);
        for(int i=0;i<academyCapacity(entry);i++){
            int sx=x+26+(i%5)*57,sy=y+124+(i/5)*26;
            if(mx<sx||mx>=sx+51||my<sy||my>=sy+24)continue;
            String value=slots.get(i);
            java.util.List<Component> tooltip=new java.util.ArrayList<>();
            if(value.isEmpty())tooltip.add(Component.literal("Free training slot"));
            else if(value.startsWith("quasi:")){
                tooltip.add(Component.literal("Quasi Medal: 4 innates / 3 slots"));
                for(String t:value.substring(6).split(":"))tooltip.add(Component.literal(displayInnate(t)+": "+innateDescription(t)));
            }else if(value.startsWith("quasi_demi:")){
                tooltip.add(Component.literal("Quasi Medal - Demi pair"));
                for(String t:value.substring(11).split(":"))tooltip.add(Component.literal(displayInnate(t)+": "+innateDescription(t)));
            }else if(value.equals("demi"))tooltip.add(Component.literal("Demi fusion: 2 innates / 3 slots"));
            else{
                String t=value.startsWith("fusion:")?value.substring(7):value;
                tooltip.add(Component.literal(displayInnate(t)));
                tooltip.add(Component.literal(innateDescription(t)));
            }
            g.renderComponentTooltip(font,tooltip,mx,my);break;
        }
    }

    /** Cover-matched indexed entry: ink-on-parchment with gold filigree and cyan hover.
     * Locked records never reveal the creature's name or image. */
    private static final class LoreEntryButton extends net.minecraft.client.gui.components.AbstractButton {
        private final Runnable action;
        private final boolean discovered;
        private LoreEntryButton(int x,int y,int width,int height,Component label,boolean discovered,Runnable action) {
            super(x,y,width,height,label);
            this.action=action;this.discovered=discovered;this.active=discovered;
        }
        @Override public void onPress() { if(discovered)action.run(); }
        @Override protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput narration) {
            defaultButtonNarrationText(narration);
        }
        @Override protected void renderWidget(GuiGraphics g,int mouseX,int mouseY,float partialTick) {
            int x=getX(),y=getY(),w=getWidth(),h=getHeight();
            int rim = isHoveredOrFocused() && discovered ? 0xFF22A9C0 : 0xFFC99B52;
            g.fill(x,y,x+w,y+h,rim);
            g.fill(x+1,y+1,x+w-1,y+h-1, discovered ? 0xFFEDE0C4 : 0xFFD2C7B6);
            g.fill(x+4,y+3,x+7,y+h-3,discovered ? 0xFF13A5BD : 0xFF9E8E78);
            int ink = discovered ? 0xFF45302B : 0xFF877965;
            var face=Minecraft.getInstance().font;
            float textScale = Math.min(1.0F,(w-26.0F)/Math.max(1,face.width(getMessage())));
            g.pose().pushPose();
            g.pose().translate(x+12,y+6,0);
            g.pose().scale(textScale,textScale,1);
            g.drawString(face,getMessage(),0,0,ink,false);
            g.pose().popPose();
            g.fill(x+w-15,y+6,x+w-11,y+10,discovered ? 0xFF1CACC0 : 0xFF9A9284);
        }
    }

    /** Edge-mounted velvet ribbons styled after the actual midnight-blue book cover.
     * Vertical lettering avoids giant horizontal gray tabs, and keeps the full art visible. */
    private static final class BookBookmarkButton extends net.minecraft.client.gui.components.AbstractButton {
        private final Runnable action;
        private final boolean leftSide;
        private final boolean selected;
        BookBookmarkButton(int x, int y, int w, int h, Component label,
                           boolean leftSide, boolean selected, Runnable action) {
            super(x, y, w, h, label);
            this.action = action;
            this.leftSide = leftSide;
            this.selected = selected;
        }
        @Override public void onPress() { action.run(); }
        @Override protected void updateWidgetNarration(
                net.minecraft.client.gui.narration.NarrationElementOutput narration) {
            defaultButtonNarrationText(narration);
        }
        @Override protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            int bx=getX(), by=getY(), bw=getWidth(), bh=getHeight();
            final int gold=0xFFD8A449, edge=0xFFF8D77C;
            int velvet = isHoveredOrFocused() ? 0xFFAD3457 : selected ? 0xFF84273F : 0xFF651A34;
            // Narrow side tab with stitched gilded edges, cyan gem, and ribbon V-notch.
            g.fill(bx, by, bx+bw, by+bh, gold);
            g.fill(bx+2, by+2, bx+bw-2, by+bh-2, velvet);
            g.fill(bx+3, by+3, bx+5, by+bh-3, edge);
            g.fill(bx+bw-5, by+3, bx+bw-3, by+bh-3, edge);
            g.fill(bx+5, by+bh-8, bx+bw-5, by+bh-6, edge);
            // V-shaped pinched tail follows the book's red ribbon bookmark motif.
            for (int i=0; i<7; i++) {
                g.fill(bx+2+i, by+bh-1-i, bx+bw-2-i, by+bh-i, velvet);
            }
            int gemX=bx+bw/2, gemY=by+9;
            g.fill(gemX-4, gemY-1, gemX+4, gemY+3, gold);
            g.fill(gemX-3, gemY, gemX+3, gemY+2, 0xFF46E8F2);
            // Use the Bones font, rotated to run along the ribbon's long axis.
            net.minecraft.client.gui.Font f=Minecraft.getInstance().font;
            float scale=Math.min(0.69F,(bh-27.0F)/Math.max(1,f.width(getMessage())));
            g.pose().pushPose();
            g.pose().translate(bx+bw/2.0F,by+bh/2.0F+8,0);
            g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(leftSide ? -90.0F : 90.0F));
            g.pose().scale(scale,scale,1.0F);
            g.drawString(f,getMessage(),-f.width(getMessage())/2,-f.lineHeight/2,0xFFFFE2A9,false);
            g.pose().popPose();
        }
    }

    /** Text-only hitbox; the hand-drawn velvet ribbon remains visible underneath. */
    private static final class RibbonButton extends net.minecraft.client.gui.components.AbstractButton {
        private final Runnable action;
        RibbonButton(int x, int y, int width, int height, Component label, Runnable action) {
            super(x, y, width, height, label);
            this.action = action;
        }
        @Override public void onPress() { action.run(); }
        @Override protected void updateWidgetNarration(
                net.minecraft.client.gui.narration.NarrationElementOutput narration) {
            this.defaultButtonNarrationText(narration);
        }
        @Override protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            boolean academy = getMessage().getString().contains("Academy");
            if (academy) {
                // Icon-only ribbon. Both emblems are rendered as pixel art, not font glyphs.
                int x = getX(), y = getY();
                final int ink = 0xFF24182C, gold = 0xFFFFD46B;
                // Graduation cap centered in the left half (46px).
                int[][] cap = {
                    {0,3,13,5}, {2,5,11,7}, {4,7,9,10}, {3,10,10,12}
                };
                for (int[] r : cap) graphics.fill(x+16+r[0], y+3+r[1], x+16+r[2], y+3+r[3], ink);
                graphics.fill(x+29,y+8,x+31,y+15,gold); // tassel
                graphics.fill(x+28,y+15,x+32,y+17,gold);
                // Symmetrical five-point star, a 15x15 hand-authored pixel mask.
                String[] star = {
                    ".......#.......",
                    "......###......",
                    "......###......",
                    ".....#####.....",
                    "###############",
                    ".#############.",
                    "..###########..",
                    "...#########...",
                    "....#######....",
                    "....#######....",
                    "...####.####...",
                    "...###...###...",
                    "..###.....###..",
                    "..##.......##..",
                    ".##.........##."
                };
                for (int py=0;py<star.length;py++)
                    for (int px=0;px<star[py].length();px++)
                        if (star[py].charAt(px)=='#')
                            graphics.fill(x+67+px,y+3+py,x+68+px,y+4+py,gold);
            } else {
                int color = isHoveredOrFocused() ? 0xFFFFE4A8 : 0xFFF6E5D0;
                graphics.drawCenteredString(Minecraft.getInstance().font, getMessage(),
                        getX() + getWidth() / 2, getY() + 6, color);
            }
        }
    }

    /** Custom colored action surface, preserving the existing gray/blue/red states. */
    private static final class CompanionActionButton extends net.minecraft.client.gui.components.AbstractButton {
        private final int color;
        private final Runnable action;
        private final boolean permitted;
        private CompanionActionButton(int x, int y, int width, int height, Component label,
                                      int color, boolean permitted, Runnable action) {
            super(x, y, width, height, label);
            this.color = color;
            this.action = action;
            this.permitted = permitted;
            this.active = permitted;
        }
        @Override public void onPress() { if (permitted) action.run(); }
        @Override protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            int fill = isHoveredOrFocused() && permitted ? lighten(color) : color;
            graphics.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), 0xFF382C25);
            graphics.fill(getX() + 1, getY() + 1, getX() + getWidth() - 1,
                    getY() + getHeight() - 1, fill);
            graphics.drawCenteredString(Minecraft.getInstance().font, getMessage(),
                    getX() + getWidth() / 2, getY() + 4, 0xFFFFFFFF);
        }
        private static int lighten(int color) {
            int r = Math.min(255, ((color >> 16) & 255) + 24);
            int g = Math.min(255, ((color >> 8) & 255) + 24);
            int b = Math.min(255, (color & 255) + 24);
            return 0xFF000000 | (r << 16) | (g << 8) | b;
        }
        @Override protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput narration) {
            defaultButtonNarrationText(narration);
        }
    }

    private void wrapped(GuiGraphics g, String text, int x, int y, int maxWidth, int color, int maxLines) {
        var lines = font.split(pirateText(text), maxWidth);
        for (int i = 0; i < Math.min(maxLines, lines.size()); i++)
            drawInk(g, lines.get(i), x, y + i * 10, color, false);
    }
    @Override public boolean mouseScrolled(double mx, double my, double dx, double dy) {
        if (selected != null) { scroll = Math.max(0, Math.min(Math.max(0, commands.getOrDefault(selected, List.of()).size() - 5), scroll - (int)Math.signum(dy))); return true; }
        return super.mouseScrolled(mx, my, dx, dy);
    }
    @Override public boolean isPauseScreen() { return false; }
}
