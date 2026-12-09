package top.diaoyugan.veinmine.client.inputs;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import top.diaoyugan.veinmine.Constants;

public class KeyBinding {
    public static final Identifier VM_CATEGORY_ID = Identifier.fromNamespaceAndPath(Constants.ID, "bindings");
    public static KeyMapping ACTIVATION_KEY;


    /** 默认键 */
    public static int defaultActivationKey() {
        return InputConstants.KEY_GRAVE;
    }
}
