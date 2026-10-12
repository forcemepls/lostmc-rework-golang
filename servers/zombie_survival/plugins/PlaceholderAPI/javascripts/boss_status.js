function bossStatus() {
	var count = PlaceholderAPI.static.getServer().getWorlds().stream()
        .flatMap(world => world.getLivingEntities().stream())
        .filter(entity => entity.hasMetadata("MythicMob"))
        .filter(entity => entity.getMetadata("MythicMob").get(0).asString().equals("Desert_Wither"))
        .count();
    return count > 0 ? "§aЖив" : "§cМертв";
}
