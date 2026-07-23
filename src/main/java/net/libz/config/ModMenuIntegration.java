package net.libz.config;

import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

// Cloth Config's AutoConfig.getConfigScreen(...) helper was removed from
// this version's public API (see the other forked mods' identical fix).
@Environment(EnvType.CLIENT)
public class ModMenuIntegration implements ModMenuApi {
}