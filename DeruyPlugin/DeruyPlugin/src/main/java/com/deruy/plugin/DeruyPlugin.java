package com.deruy.plugin;

import com.deruy.plugin.events.EventManager;
import com.deruy.plugin.events.commands.DeruyEventCommand;
import com.deruy.plugin.events.commands.KothCommand;
import com.deruy.plugin.events.koth.KothManager;
import com.deruy.plugin.lifesteal.LifeStealManager;
import com.deruy.plugin.lifesteal.RecipeManager;
import com.deruy.plugin.lifesteal.commands.LifeStealCommand;
import com.deruy.plugin.lifesteal.listeners.DeathListener;
import com.deruy.plugin.lifesteal.listeners.EnchantRestrictionListener;
import com.deruy.plugin.lifesteal.listeners.NetheriteRecipeBlockListener;
import com.deruy.plugin.lifesteal.listeners.RestrictionListener;
import com.deruy.plugin.lifesteal.listeners.TridentListener;
import org.bukkit.plugin.java.JavaPlugin;

public class DeruyPlugin extends JavaPlugin {

    private LifeStealManager lifeStealManager;
    private RecipeManager recipeManager;
    private EventManager eventManager;
    private KothManager kothManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        // 매니저 초기화
        this.lifeStealManager = new LifeStealManager(this);
        this.recipeManager = new RecipeManager(this);
        this.eventManager = new EventManager();
        this.kothManager = new KothManager(this);
        eventManager.register(kothManager);

        // 커스텀 레시피 등록 (#6, #7, #8, #11)
        recipeManager.registerAll();

        // 리스너 등록
        getServer().getPluginManager().registerEvents(new DeathListener(this), this);
        getServer().getPluginManager().registerEvents(new TridentListener(this), this);           // #4
        getServer().getPluginManager().registerEvents(new RestrictionListener(this), this);        // #5
        getServer().getPluginManager().registerEvents(new EnchantRestrictionListener(this), this); // #10
        getServer().getPluginManager().registerEvents(new NetheriteRecipeBlockListener(this), this); // #13

        // pending #1,#2,#3 (토템부활금지/엔더진주금지/XRay탐지) 은
        // 기존에 이런 제한 코드가 없으므로 별도 리스너 없이 "제한 없음" 상태 그대로 둠.
        // pending #9 (무제한 주민거래) 는 요청에 따라 구현하지 않음(삭제됨).

        // 커맨드 등록
        getCommand("lifesteal").setExecutor(new LifeStealCommand(this));
        getCommand("devent").setExecutor(new DeruyEventCommand(this));
        getCommand("koth").setExecutor(new KothCommand(this));

        getLogger().info("DeruyPlugin 활성화 완료.");
    }

    @Override
    public void onDisable() {
        if (kothManager != null && kothManager.isRunning()) {
            kothManager.stop();
        }
    }

    public LifeStealManager getLifeStealManager() {
        return lifeStealManager;
    }

    public RecipeManager getRecipeManager() {
        return recipeManager;
    }

    public EventManager getEventManager() {
        return eventManager;
    }

    public KothManager getKothManager() {
        return kothManager;
    }
}
