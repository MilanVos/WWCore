package nl.phoenixdev.wWCore;

import nl.phoenixdev.wWCore.commands.*;
import nl.phoenixdev.wWCore.discord.DiscordBot;
import nl.phoenixdev.wWCore.listeners.GameListener;
import org.bukkit.plugin.java.JavaPlugin;

public final class WWCore extends JavaPlugin {

    private ConfigManager configManager;
    private PlayerManager playerManager;
    private GameManager gameManager;
    private RoleManager roleManager;
    private DiscordBot discordBot;

    @Override
    public void onEnable() {
        configManager = new ConfigManager(this);
        playerManager = new PlayerManager(this);
        roleManager = new RoleManager(this);
        gameManager = new GameManager(this);
        discordBot = new DiscordBot(this);

        registerCommands();
        registerListeners();

        getLogger().info("WWCore ingeschakeld! Klaar voor het Weerwolven spel.");
    }

    @Override
    public void onDisable() {
        if (gameManager.isActive()) {
            gameManager.endGame();
        } else {
            discordBot.shutdown();
        }
        getLogger().info("WWCore uitgeschakeld.");
    }

    private void registerCommands() {
        HostCommand hostCommand = new HostCommand(this);
        getCommand("host").setExecutor(hostCommand);
        getCommand("host").setTabCompleter(hostCommand);

        AddPlayerCommand addPlayerCommand = new AddPlayerCommand(this);
        getCommand("addplayer").setExecutor(addPlayerCommand);
        getCommand("addplayer").setTabCompleter(addPlayerCommand);

        VoteCommand voteCommand = new VoteCommand(this);
        getCommand("vote").setExecutor(voteCommand);
        getCommand("vote").setTabCompleter(voteCommand);

        SetHouseCommand setHouseCommand = new SetHouseCommand(this);
        getCommand("sethouse").setExecutor(setHouseCommand);
        getCommand("sethouse").setTabCompleter(setHouseCommand);

        SetSpawnCommand setSpawnCommand = new SetSpawnCommand(this);
        getCommand("setspawn").setExecutor(setSpawnCommand);

        SetRoleInfoCommand setRoleInfoCommand = new SetRoleInfoCommand(this);
        getCommand("setroleinfo").setExecutor(setRoleInfoCommand);
        getCommand("setroleinfo").setTabCompleter(setRoleInfoCommand);

        ReloadConfigCommand reloadConfigCommand = new ReloadConfigCommand(this);
        getCommand("reloadconfig").setExecutor(reloadConfigCommand);

        WwChatCommand wwChatCommand = new WwChatCommand(this);
        getCommand("wwchat").setExecutor(wwChatCommand);

        WwVoteCommand wwVoteCommand = new WwVoteCommand(this);
        getCommand("ww").setExecutor(wwVoteCommand);
        getCommand("ww").setTabCompleter(wwVoteCommand);

        ZienerCommand zienerCommand = new ZienerCommand(this);
        getCommand("ziener").setExecutor(zienerCommand);
        getCommand("ziener").setTabCompleter(zienerCommand);

        HeksCommand heksCommand = new HeksCommand(this);
        getCommand("heks").setExecutor(heksCommand);
        getCommand("heks").setTabCompleter(heksCommand);

        JagerCommand jagerCommand = new JagerCommand(this);
        getCommand("jager").setExecutor(jagerCommand);
        getCommand("jager").setTabCompleter(jagerCommand);

        CupidoCommand cupidoCommand = new CupidoCommand(this);
        getCommand("cupido").setExecutor(cupidoCommand);
        getCommand("cupido").setTabCompleter(cupidoCommand);

        AlphaCommand alphaCommand = new AlphaCommand(this);
        getCommand("alpha").setExecutor(alphaCommand);
        getCommand("alpha").setTabCompleter(alphaCommand);

        BesmettenCommand besmettenCommand = new BesmettenCommand(this);
        getCommand("besmetten").setExecutor(besmettenCommand);
        getCommand("besmetten").setTabCompleter(besmettenCommand);

        DiefCommand diefCommand = new DiefCommand(this);
        getCommand("dief").setExecutor(diefCommand);
        getCommand("dief").setTabCompleter(diefCommand);

        GlurCommand glurCommand = new GlurCommand(this);
        getCommand("glur").setExecutor(glurCommand);

        BeschermCommand beschermCommand = new BeschermCommand(this);
        getCommand("bescherm").setExecutor(beschermCommand);
        getCommand("bescherm").setTabCompleter(beschermCommand);

        MijnRolCommand mijnRolCommand = new MijnRolCommand(this);
        getCommand("mijnrol").setExecutor(mijnRolCommand);
        getCommand("mijnrol").setTabCompleter(mijnRolCommand);

        HelpCommand helpCommand = new HelpCommand(this);
        getCommand("help").setExecutor(helpCommand);
        getCommand("help").setTabCompleter(helpCommand);
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new GameListener(this), this);
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public PlayerManager getPlayerManager() {
        return playerManager;
    }

    public GameManager getGameManager() {
        return gameManager;
    }

    public RoleManager getRoleManager() {
        return roleManager;
    }

    public DiscordBot getDiscordBot() {
        return discordBot;
    }
}
