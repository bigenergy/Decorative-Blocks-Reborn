package lilypuree.decorative_blocks;

import lilypuree.decorative_blocks.client.ClientSetup;
import lilypuree.decorative_blocks.entity.DummyEntityForSitting;
import lilypuree.decorative_blocks.entity.EmptyRenderer;
import lilypuree.decorative_blocks.fluid.ThatchFluid;
import lilypuree.decorative_blocks.registration.Registration;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;


public class ClientInitializer implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // entity renderers live in a client registry since 26.4, keyed by the entity type's id
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(Registration.DUMMY_ENTITY_TYPE.get()),
                (EntityRendererProvider<DummyEntityForSitting>) EmptyRenderer::new);
//        KeyBindingHelper.registerKeyBinding(ClientSetup.switchItemState);
        registerThatchlike(Registration.referenceHolder);
    }

    public static void registerThatchlike(ThatchFluid.FluidReferenceHolder referenceHolder) {
        FluidRenderingRegistry.register(referenceHolder.getFluid(), ClientSetup.thatchFluidModel(referenceHolder));
    }
}
