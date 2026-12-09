package top.diaoyugan.veinmine.client.keybinding;

import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import top.diaoyugan.veinmine.Constants;
import top.diaoyugan.veinmine.client.inputs.KeyBinding;

@EventBusSubscriber(modid = Constants.ID,value = Dist.CLIENT)
public final class NeoKeyBindings {

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        int keyCode = KeyBinding.defaultActivationKey();
        KeyMapping.Category category = new KeyMapping.Category(KeyBinding.VM_CATEGORY_ID);
        event.registerCategory(category);

        KeyBinding.ACTIVATION_KEY = new KeyMapping(
                "key.vm.switch",
                keyCode,
                category
        );

        event.register(KeyBinding.ACTIVATION_KEY);
    }
}

