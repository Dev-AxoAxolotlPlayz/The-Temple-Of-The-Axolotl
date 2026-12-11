package com.devaxo.templeoftheaxolotl.entity;

import com.devaxo.templeoftheaxolotl.TempleOfTheAxolotl;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import java.util.*;

/** Owner-only, contextual shortcuts into the existing natural-language handlers. */
@EventBusSubscriber(modid = TempleOfTheAxolotl.MODID)
public final class HeyCompanionCommand {
    private HeyCompanionCommand() {}
    private static final List<String> NOODLE_ACTIONS = List.of("follow", "sit", "stop", "protect", "fetch", "come", "garden", "drill");
    private static final List<String> AXO_ACTIONS = List.of("journal", "build", "share", "come");

    public static List<AbyssalAxolotlEntity> nearbyOwnedNoodles(ServerPlayer p) {
        return p.serverLevel().getEntitiesOfClass(AbyssalAxolotlEntity.class,
                p.getBoundingBox().inflate(32), a -> a.isAlive() && a.isTame() && a.isOwnedBy(p));
    }
    private static List<AbyssalAxolotlEntity> noodles(ServerPlayer p) {
        return nearbyOwnedNoodles(p).stream().filter(AbyssalAxolotlEntity::hasPermanentName).toList();
    }
    private static List<WaifuAxoluthuEntity> axoluthus(ServerPlayer p) {
        return p.serverLevel().getEntitiesOfClass(WaifuAxoluthuEntity.class,
                p.getBoundingBox().inflate(48), a -> a.isAlive() && p.getUUID().equals(a.getBondedPlayer()));
    }
    // Owner-only, local companion Essence requests. Existing Axel/Noodle paths are unchanged.
    private static List<net.minecraft.world.entity.TamableAnimal> essenceCompanions(ServerPlayer player) {
        return player.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.TamableAnimal.class,
                player.getBoundingBox().inflate(32), entity -> entity.isAlive() && entity.isTame()
                && entity.isOwnedBy(player) && (entity instanceof AxolotlAbsoluteEntity
                || entity instanceof TameableWrathEntity || entity instanceof AxolotlAllfatherEntity));
    }
    private static boolean essenceName(String requested, net.minecraft.world.entity.TamableAnimal entity) {
        String defaultName = entity instanceof AxolotlAbsoluteEntity ? "Above All"
                : entity instanceof TameableWrathEntity ? "Wrath" : "Allfather";
        return requested.equalsIgnoreCase(defaultName)
                || requested.equalsIgnoreCase(entity.getName().getString());
    }
    private static String essenceId(net.minecraft.world.entity.TamableAnimal entity) {
        return entity instanceof AxolotlAbsoluteEntity ? "above_all_essence_block"
                : entity instanceof TameableWrathEntity ? "wrath_essence_block" : "allfather_essence_block";
    }
    private static int essenceRequest(CommandSourceStack source, ServerPlayer player,
                                      String name, String action, String args) {
        if (!"request".equalsIgnoreCase(action)) return -1;
        // The greedy command argument allows quoted multi-word item names.
        String value = args.trim().replaceFirst("^\"", "").replaceFirst("\"(?=\\s+\\d+$)", "");
        java.util.regex.Matcher matcher = java.util.regex.Pattern
                .compile("(?i)^block of essence\\s+(\\d{1,4})$").matcher(value);
        if (!matcher.matches()) {
            source.sendFailure(Component.literal("Usage: /hey <companion> request \"block of essence\" <amount>"));
            return 0;
        }
        int amount;
        try { amount = Integer.parseInt(matcher.group(1)); }
        catch (NumberFormatException ex) { return 0; }
        if (amount < 1 || amount > 256) {
            source.sendFailure(Component.literal("Essence request amount must be between 1 and 256."));return 0;
        }
        for (var companion : essenceCompanions(player)) {
            if (!essenceName(name,companion)) continue;
            var block = com.devaxo.templeoftheaxolotl.block.CompanionEssenceBlocks.get(essenceId(companion));
            int remaining=amount;
            while (remaining>0) {
                int count=Math.min(remaining,64);
                net.minecraft.world.item.ItemStack reward=new net.minecraft.world.item.ItemStack(block,count);
                player.getInventory().placeItemBackInInventory(reward);
                // The Vanilla inventory method handles full-inventory drop fallback.
                remaining-=count;
            }
            source.sendSuccess(()->Component.literal(companion.getName().getString()
                    + " gave you " + amount + " Essence Blocks."),false);
            return 1;
        }
        source.sendFailure(Component.literal("No nearby owned Above All, Wrath or Allfather matches that name."));
        return 0;
    }
    private static boolean isAxo(String name, WaifuAxoluthuEntity a) {
        return name.equalsIgnoreCase(a.getName().getString()) || name.equalsIgnoreCase("Axoluthu");
    }
    private static final SuggestionProvider<CommandSourceStack> NAMES = (ctx, builder) -> {
        if (ctx.getSource().getEntity() instanceof ServerPlayer p) {
            List<String> names = new ArrayList<>();
            for (var a : noodles(p)) names.add(a.permanentName());
            for (var a : essenceCompanions(p)) names.add(a.getName().getString());
            for (var a : axoluthus(p)) names.add(a.getName().getString());
            for(var entity:p.serverLevel().getAllEntities())if(entity instanceof net.minecraft.world.entity.TamableAnimal a&&a.isOwnedBy(p)&&a.isAlive()&&CompanionRecoveryAndTraining.companion(a))names.add(a.getName().getString());
            String typed = builder.getRemainingLowerCase();
            for (String name : new LinkedHashSet<>(names)) {
                String quoted = "\"" + name.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
                if (name.toLowerCase(Locale.ROOT).startsWith(typed)
                        || quoted.toLowerCase(Locale.ROOT).startsWith(typed)) builder.suggest(quoted);
            }
            return builder.buildFuture();
        }
        return builder.buildFuture();
    };
    private static final SuggestionProvider<CommandSourceStack> ACTIONS = (ctx, builder) -> {
        if (!(ctx.getSource().getEntity() instanceof ServerPlayer p)) return builder.buildFuture();
        String name = StringArgumentType.getString(ctx, "companion_name");
        for (var a : essenceCompanions(p)) if (essenceName(name,a))
            return SharedSuggestionProvider.suggest(List.of("request","come"),builder);
        for (var a : noodles(p)) if (a.permanentName().equalsIgnoreCase(name))
            return SharedSuggestionProvider.suggest(NOODLE_ACTIONS, builder);
        for (var a : axoluthus(p)) if (isAxo(name,a))
            return SharedSuggestionProvider.suggest(AXO_ACTIONS, builder);
        return SharedSuggestionProvider.suggest(List.of("come"),builder);
    };
    private static final SuggestionProvider<CommandSourceStack> TYPES = (ctx, builder) -> {
        String action = StringArgumentType.getString(ctx, "action");
        if (action.equalsIgnoreCase("request"))
            return SharedSuggestionProvider.suggest(List.of("\"block of essence\" 1", "\"block of essence\" 64"),builder);
        if (action.equalsIgnoreCase("build"))
            return SharedSuggestionProvider.suggest(WaifuAxoluthuConstructionRequests.TYPES, builder);
        if (action.equalsIgnoreCase("fetch")) {
            String input = builder.getRemaining();
            if (input.contains(" ")) return SharedSuggestionProvider.suggest(List.of("1", "16", "32", "64", "128", "256"), builder);
            if(!(ctx.getSource().getEntity() instanceof ServerPlayer p))return builder.buildFuture();
            String name=StringArgumentType.getString(ctx,"companion_name");
            var noodle=noodles(p).stream().filter(a->a.permanentName().equalsIgnoreCase(name)).findFirst().orElse(null);
            if(noodle==null)return builder.buildFuture();
            return SharedSuggestionProvider.suggest(BabyNoodleChat.rawSuggestions().stream().filter(id->{var item=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(id));return NoodleProgression.known(p,item)&&noodle.noodleLevel()>=NoodleProgression.minLevel(item)&&!NoodleFetchRules.forbidden(item)&&(NoodleFetchRules.natural(item)||noodle.hasInnate("gill_knowledge")&&NoodleFetchRules.plan(p,noodle,java.util.Map.of(item,1))!=null);}).toList(),builder);
        }
        return builder.buildFuture();
    };

    private static int come(ServerPlayer p,String name){
        var matches=new ArrayList<net.minecraft.world.entity.LivingEntity>();
        for(var e:p.serverLevel().getAllEntities()){
            if(e instanceof net.minecraft.world.entity.TamableAnimal a && a.isTame()&&a.isOwnedBy(p)&&CompanionRecoveryAndTraining.companion(a)&&a.isAlive()&&a.getName().getString().equalsIgnoreCase(name))matches.add(a);
            else if(e instanceof WaifuAxoluthuEntity a&&p.getUUID().equals(a.getBondedPlayer())&&a.isAlive()&&isAxo(name,a))matches.add(a);
        }
        if(matches.size()!=1){p.sendSystemMessage(Component.literal("No unique loaded companion matches that name."));return 0;}
        var pet=matches.get(0);var data=pet.getPersistentData();long now=p.level().getGameTime(),until=data.getLong("tota_come_until");
        if(now<until){p.sendSystemMessage(Component.literal("Come cooldown: "+((until-now+19)/20)+"s"));return 0;}
        if(data.contains("ReefDockTarget")){p.sendSystemMessage(Component.literal("Undock this companion first."));return 0;}
        var base=p.blockPosition();
        for(var d:net.minecraft.core.Direction.Plane.HORIZONTAL){
            var feet=base.relative(d);var level=p.serverLevel();
            if(!level.hasChunk(feet.getX()>>4,feet.getZ()>>4)||!level.getBlockState(feet.below()).isFaceSturdy(level,feet.below(),net.minecraft.core.Direction.UP))continue;
            var target=net.minecraft.world.phys.Vec3.atBottomCenterOf(feet);
            if(!level.noCollision(pet,pet.getBoundingBox().move(target.subtract(pet.position()))))continue;
            pet.stopRiding();pet.teleportTo(target.x,target.y,target.z);pet.setDeltaMovement(0,0,0);
            if(pet instanceof net.minecraft.world.entity.Mob mob)mob.getNavigation().stop();
            data.putLong("tota_come_until",now+1200);return 1;
        }
        p.sendSystemMessage(Component.literal("No safe spot beside you."));return 0;
    }
    private static int execute(CommandSourceStack source, String name, String action, String args)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = source.getPlayerOrException();
        if ("come".equalsIgnoreCase(action)) return come(p,name);
        if ("request".equalsIgnoreCase(action)) return essenceRequest(source,p,name,action,args);
        for (var a : noodles(p)) {
            if (!a.permanentName().equalsIgnoreCase(name)) continue;
            if (!NOODLE_ACTIONS.contains(action)) break;
            if(action.equals("drill"))return a.startDrill(p)?1:0;
            if(action.equals("garden"))return a.startGarden(p)?1:0;
            String phrase = switch (action) {
                case "follow" -> "follow me";
                case "sit" -> "sit";
                case "stop" -> "stop";
                case "protect" -> "protect me";
                case "fetch" -> "fetch " + args.trim();
                default -> "";
            };
            if (action.equals("fetch") && !args.matches("(?:[a-z0-9_.-]+:)?[a-z0-9_/.-]+ [0-9]{1,4}")) {
                source.sendFailure(Component.literal("Usage: /hey <name> fetch <item_id> <amount>")); return 0;
            }
            BabyNoodleChat.handleText(p, "hey " + a.permanentName() + " " + phrase, a.getUUID());
            return 1;
        }
        for (var a : axoluthus(p)) {
            if (!isAxo(name,a)) continue;
            if (action.equals("share") && args.startsWith("the module with ")) {
                ServerPlayer target = p.getServer().getPlayerList().getPlayerByName(args.substring(16).trim());
                if (target == null || !com.devaxo.templeoftheaxolotl.promise.PromiseState.requestDelivery(a, target)) {
                    source.sendFailure(Component.literal("Target must be online, in this dimension and not already gifted.")); return 0;
                }
                return 1;
            }
            if (action.equals("journal") && args.isBlank()) {
                com.devaxo.templeoftheaxolotl.network.AxoluthuJournalPayload.send(p); return 1;
            }
            if (action.equals("build") && WaifuAxoluthuConstructionRequests.TYPES.contains(args.trim().toLowerCase(Locale.ROOT))) {
                WaifuAxoluthuConstructionRequests.submitChatRequest(p,
                        "hey axoluthu what if we build a " + args.trim() + " here");
                return 1;
            }
            source.sendFailure(Component.literal("Use /hey <companion_name> build <building_type> or journal."));
            return 0;
        }
        source.sendFailure(Component.literal("No eligible owned companion with that name is nearby."));
        return 0;
    }
    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("hey")
                .then(Commands.argument("companion_name", StringArgumentType.string()).suggests(NAMES)
                        .then(Commands.argument("action", StringArgumentType.word()).suggests(ACTIONS)
                                .executes(ctx -> execute(ctx.getSource(), StringArgumentType.getString(ctx,"companion_name"),
                                        StringArgumentType.getString(ctx,"action"), ""))
                                .then(Commands.argument("arguments", StringArgumentType.greedyString()).suggests(TYPES)
                                        .executes(ctx -> execute(ctx.getSource(), StringArgumentType.getString(ctx,"companion_name"),
                                                StringArgumentType.getString(ctx,"action"), StringArgumentType.getString(ctx,"arguments")))))));
    }
}
