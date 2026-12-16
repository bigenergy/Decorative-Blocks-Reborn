package lilypuree.decorative_blocks.events;

import lilypuree.decorative_blocks.Constants;
import lilypuree.decorative_blocks.client.ClientSetup;
import lilypuree.decorative_blocks.client.FogHelper;
import lilypuree.decorative_blocks.entity.DummyEntityForSitting;
import lilypuree.decorative_blocks.entity.EmptyRenderer;
import lilypuree.decorative_blocks.registration.Registration;
import net.minecraft.client.Camera;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector4f;

@EventBusSubscriber(value = Dist.CLIENT, modid = Constants.MOD_ID)
public class ClientEventHandler {

    // entity renderers live in a client registry since 26.4, keyed by the entity type's id
    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        event.register(ClientRegistries.ENTITY_RENDERER, helper ->
                helper.register(BuiltInRegistries.ENTITY_TYPE.getKey(Registration.DUMMY_ENTITY_TYPE.get()),
                        (EntityRendererProvider<DummyEntityForSitting>) EmptyRenderer::new));
    }

    @SubscribeEvent
    public static void onRegisterFluidModels(RegisterFluidModelsEvent event) {
        event.register(Registration.THATCH_FLUID.get(), ClientSetup.thatchFluidModel(Registration.referenceHolder));
    }

    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        int fogColor = Registration.referenceHolder.color();
        event.registerFluid(new IClientFluidExtensions() {
            @Override
            public void modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector4f fluidFogColor) {
                FogHelper.applyFogColor(fogColor, fluidFogColor);
            }

            @Override
            public void modifyFogRender(Camera camera, @Nullable FogEnvironment environment, float renderDistance, float partialTick, FogData fogData) {
                // NeoForge passes the render distance in chunks here
                FogHelper.applyFogDistance(camera, renderDistance * 16.0F, fogData);
            }
        }, Registration.THATCH_FLUID.get());
    }

    @SubscribeEvent
    public static void onKeyMappingRegistry(RegisterKeyMappingsEvent event) {
//        event.register(ClientSetup.switchItemState);
    }
}
