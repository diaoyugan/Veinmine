package top.diaoyugan.veinmine.client.configScreen;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import top.diaoyugan.enchanted_ui.api.client.gui.UIBottomBar;
import top.diaoyugan.enchanted_ui.api.client.gui.UIConfigScreenPreset;
import top.diaoyugan.enchanted_ui.api.client.gui.UIDynamicButton;
import top.diaoyugan.enchanted_ui.api.client.gui.UIForm;
import top.diaoyugan.enchanted_ui.api.client.gui.UIFormSpec;
import top.diaoyugan.enchanted_ui.api.client.gui.UILocalization;
import top.diaoyugan.enchanted_ui.api.client.gui.UISidebarConfigScreen;
import top.diaoyugan.enchanted_ui.api.client.gui.UIScreenStyle;
import top.diaoyugan.enchanted_ui.api.client.gui.UIUnsavedChangesPrompt;
import top.diaoyugan.enchanted_ui.api.client.gui.UIWidget;
import top.diaoyugan.veinmine.client.inputs.KeyBinding;
import top.diaoyugan.veinmine.config.Config;
import top.diaoyugan.veinmine.config.ConfigItems;
import top.diaoyugan.veinmine.config.ConfigItems.ServerRuleMode;
import top.diaoyugan.veinmine.utils.Utils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

public class ConfigScreen extends UISidebarConfigScreen {

    private static final UILocalization.ColorLabels COLOR_LABELS = new UILocalization.ColorLabels(
            Component.translatable("vm.config.renderRed"),
            Component.translatable("vm.config.renderGreen"),
            Component.translatable("vm.config.renderBlue"),
            Component.translatable("vm.config.renderAlpha"),
            Component.translatable("vm.config.color_preview")
    );
    private static final UILocalization.KeyBindingMessages KEY_BINDING_MESSAGES =
            new UILocalization.KeyBindingMessages(
                    "vm.config.keybind.current",
                    "vm.config.keybind.none",
                    "vm.config.keybind.listening"
            );

    private final Screen parent;
    private final ConfigItems items = Utils.getConfig();
    private final DraftConfig draft;
    private List<Object> savedDraft;

    public ConfigScreen(Screen parent) {
        super(
                parent,
                Component.translatable("vm.config.screen.title"),
                Component.translatable("vm.config.screen.title")
        );
        this.parent = parent;
        this.draft = DraftConfig.from(items);
        this.savedDraft = draft.snapshot();
    }

    @Override
    protected void buildConfig(UIConfigScreenPreset.Builder builder) {
        builder.unsavedChangesPrompt(UIUnsavedChangesPrompt.of(
                Component.translatable("vm.config.unsaved.title"),
                List.of(Component.translatable("vm.config.unsaved.message")),
                Component.translatable("vm.config.unsaved.discard"),
                Component.translatable("vm.config.unsaved.cancel")
        ));

        builder.formPage(
                Component.translatable("vm.config.screen.main"),
                mainPage());
        builder.formPage(
                Component.translatable("vm.config.screen.search_logic"),
                searchLogicPage());
        builder.formPage(
                Component.translatable("vm.config.screen.toolsandprotect"),
                toolsAndProtectPage());
        builder.formPage(
                Component.translatable("vm.config.screen.highlights"),
                highlightsPage());
        builder.formPage(
                Component.translatable("vm.config.screen.keysAndBinding"),
                keysAndBindingsPage());
        builder.formPage(
                Component.translatable("vm.config.screen.final_resort"),
                Style.EMPTY.withColor(ChatFormatting.RED),
                advancedPage());

        builder.style(UIScreenStyle.builder()
                .bottomBarBlur(true)
                .bottomBarBackgroundColor(0x55101010)
                .bottomBarSeparatorColor(0x44FFFFFF)
                .build());

        builder.bottomBar(UIBottomBar.saveAndCloseWithExtra(
                Component.translatable("vm.config.close"),
                Component.translatable("vm.config.save_and_exit"),
                this::saveDraft,
                Component.literal("🔄"),
                Tooltip.create(Component.translatable("vm.config.screen.reset.tooltip")),
                this::resetConfig
        ));
    }

    private UIFormSpec mainPage() {
        return form -> {
            form.title(Component.translatable("vm.config.screen.main"));
            addMainToggles(form);
            addMainSliders(form);
            form.space(4);
            addPickerButton(form, "vm.config.ignored_blocks", draft.ignoredBlocks, RegistryPickerScreen.Kind.BLOCKS);
        };
    }

    private void addMainToggles(UIForm form) {
        var row = form.toggleRow(
                Component.translatable("vm.config.use_bfs"),
                () -> draft.useBFS,
                value -> draft.useBFS = value,
                Component.translatable("vm.config.use_bfs.tooltip"),

                Component.translatable("vm.config.use_radius_search"),
                () -> draft.useRadiusSearch,
                value -> draft.useRadiusSearch = value,
                Component.translatable("vm.config.use_radius_search.tooltip")
        );
        serverOption(row.getFirst());
        serverOption(row.getLast());

        serverOption(form.toggle(
                Component.translatable("vm.config.use_radius_search_when_reach_bfs_limit"),
                () -> draft.useRadiusSearchWhenReachBFSLimit,
                value -> draft.useRadiusSearchWhenReachBFSLimit = value
        ).tooltip(Component.translatable("vm.config.use_radius_search_when_reach_bfs_limit.tooltip")));
        form.toggle(
                Component.translatable("vm.config.highlight_blocks_message"),
                () -> draft.highlightBlocksMessage,
                value -> draft.highlightBlocksMessage = value
        ).tooltip(Component.translatable("vm.config.highlight_blocks_message.tooltip"));
    }

    private UIFormSpec searchLogicPage() {
        return form -> {
            form.title(Component.translatable("vm.config.screen.search_logic"));
            addMatchingToggles(form);
        };
    }

    private void addMatchingToggles(UIForm form) {
        serverOption(form.toggle(
                Component.translatable("vm.config.distinguish_crop_maturity"),
                () -> draft.distinguishCropMaturity,
                value -> draft.distinguishCropMaturity = value
        ).tooltip(Component.translatable("vm.config.distinguish_crop_maturity.tooltip")));
        serverOption(form.toggle(
                Component.translatable("vm.config.distinguish_dyed_block_colors"),
                () -> draft.distinguishDyedBlockColors,
                value -> draft.distinguishDyedBlockColors = value
        ).tooltip(Component.translatable("vm.config.distinguish_dyed_block_colors.tooltip")));
        serverOption(form.toggle(
                Component.translatable("vm.config.distinguish_deepslate_ores"),
                () -> draft.distinguishDeepslateOres,
                value -> draft.distinguishDeepslateOres = value
        ).tooltip(Component.translatable("vm.config.distinguish_deepslate_ores.tooltip")));
    }

    private void addMainSliders(UIForm form) {
        serverOption(form.intSlider(
                Component.translatable("vm.config.bfs_limit"),
                1,
                256,
                () -> draft.BFSLimit,
                value -> draft.BFSLimit = value,
                false
        ).setCustomValueKey("vm.config.value.block")
                .tooltip(Component.translatable("vm.config.bfs_limit.tooltip")));

        serverOption(form.intSlider(
                Component.translatable("vm.config.search_radius"),
                1,
                10,
                () -> draft.searchRadius,
                value -> draft.searchRadius = value,
                false
        ).setCustomValueKey("vm.config.value.block")
                .tooltip(Component.translatable("vm.config.search_radius.tooltip")));
    }

    private UIFormSpec toolsAndProtectPage() {
        return form -> {
            form.title(Component.translatable("vm.config.screen.toolsandprotect"));
            form.toggle(
                    Component.translatable("vm.config.protect_tools"),
                    () -> draft.protectTools,
                    value -> draft.protectTools = value
            ).tooltip(Component.translatable("vm.config.protect_tools.tooltip"));

            form.toggle(
                    Component.translatable("vm.config.protect_allValuable_tools"),
                    () -> draft.protectAllDefaultValuableTools,
                    value -> draft.protectAllDefaultValuableTools = value
            ).tooltip(Component.translatable("vm.config.protect_allValuable_tools.tooltip"));

            form.intSlider(
                    Component.translatable("vm.config.durability_threshold"),
                    1,
                    256,
                    () -> draft.durabilityThreshold,
                    value -> draft.durabilityThreshold = value,
                    false
            ).setCustomValueKey("vm.config.value.durability")
                    .tooltip(Component.translatable("vm.config.durability_threshold.tooltip"));

            form.space(4);
            addPickerButton(form, "vm.config.protected_tools", draft.protectedTools, RegistryPickerScreen.Kind.TOOLS);
        };
    }

    private UIFormSpec highlightsPage() {
        return form -> {
            form.title(Component.translatable("vm.config.screen.highlights"));
            form.toggle(
                    Component.translatable("vm.config.enableHighlights"),
                    () -> draft.enableHighlights,
                    value -> draft.enableHighlights = value
            ).tooltip(Component.translatable("vm.config.enableHighlights.tooltip"));

            form.rgbaSlidersWithPreview(
                    Component.translatable("vm.config.color_preview"),
                    COLOR_LABELS,
                    () -> draft.red,
                    value -> draft.red = value,
                    () -> draft.green,
                    value -> draft.green = value,
                    () -> draft.blue,
                    value -> draft.blue = value,
                    () -> draft.alpha,
                    value -> draft.alpha = value,
                    true
            ).a().percentageDecimalPlaces(0);
        };
    }

    private UIFormSpec keysAndBindingsPage() {
        return form -> {
            form.title(Component.translatable("vm.config.screen.keysAndBinding"));
            form.keyBinding(
                    Component.translatable("key.vm.switch"),
                    () -> draft.activationKey,
                    value -> draft.activationKey = value,
                    KEY_BINDING_MESSAGES
            ).tooltip(Component.translatable("vm.config.keybinds.tooltip"));

            form.keyCombination(
                    Component.translatable("vm.config.config_screen_keys"),
                    () -> draft.configScreenKey,
                    value -> {
                        draft.configScreenKey.clear();
                        draft.configScreenKey.addAll(value);
                    },
                    KEY_BINDING_MESSAGES
            ).tooltip(Component.translatable("vm.config.keybinds.combination.tooltip"));

            form.toggle(
                    Component.translatable("vm.config.use_hold_instead_of_toggle"),
                    () -> draft.useHoldInsteadOfToggle,
                    value -> draft.useHoldInsteadOfToggle = value
            ).tooltip(Component.translatable("vm.config.use_hold_instead_of_toggle.tooltip"));
        };
    }

    private UIFormSpec advancedPage() {
        return form -> {
            form.title(
                    Component.translatable("vm.config.screen.final_resort")
                            .setStyle(Style.EMPTY.withColor(ChatFormatting.RED))
            );
            form.toggle(
                    Component.translatable("vm.config.useIntrusiveCode").setStyle(Style.EMPTY.withColor(ChatFormatting.RED)),
                    () -> draft.useIntrusiveCode,
                    value -> draft.useIntrusiveCode = value
            ).tooltip(Component.translatable("vm.config.useIntrusiveCode.tooltip"));
            serverOption(form.toggle(
                    Component.translatable("vm.config.bridge_one_block_gap"),
                    () -> draft.bridgeOneBlockGap,
                    value -> draft.bridgeOneBlockGap = value
            ).tooltip(Component.translatable("vm.config.bridge_one_block_gap.tooltip")));

            var modeButton = new UIDynamicButton(
                    form.layout().x(), form.layout().y(), form.contentWidth(), 20,
                    this::serverRuleModeLabel, () -> cycleServerRuleMode(1)
            ) {
                @Override
                public void onPress(InputWithModifiers input) {
                    if (input.hasShiftDown()) {
                        cycleServerRuleMode(-1);
                    } else {
                        super.onPress(input);
                    }
                }

                @Override
                public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
                    if (!isActive() || vertical == 0) return false;
                    cycleServerRuleMode(vertical > 0 ? -1 : 1);
                    return true;
                }
            };
            form.widget(modeButton, 20)
                    .tooltip(Component.translatable("vm.config.server_rule_mode.tooltip"))
                    .disabledTooltip(Component.translatable("vm.config.server_rule_mode.disabled"))
                    .activeIf(this::canEditServerRuleMode);
        };
    }

    private Component serverRuleModeLabel() {
        String mode = draft.serverRuleMode.name().toLowerCase(Locale.ROOT);
        return CommonComponents.optionNameValue(
                Component.translatable("vm.config.server_rule_mode"),
                Component.translatable("vm.config.server_rule_mode." + mode)
        );
    }

    private void cycleServerRuleMode(int direction) {
        ServerRuleMode[] modes = ServerRuleMode.values();
        draft.serverRuleMode = modes[Math.floorMod(draft.serverRuleMode.ordinal() + direction, modes.length)];
    }

    private boolean canEditServerRuleMode() {
        Minecraft client = Minecraft.getInstance();
        return client.getConnection() == null || client.hasSingleplayerServer();
    }

    private void addPickerButton(
            UIForm form,
            String titleKey,
            List<String> draftEntries,
            RegistryPickerScreen.Kind kind
    ) {
        Component title = Component.translatable(titleKey);
        form.button(title, () -> {
            minecraft.setScreenAndShow(new RegistryPickerScreen(
                    this, title, kind, minecraft.level != null, draftEntries, selected -> {
                        draftEntries.clear();
                        draftEntries.addAll(selected);
                    }
            ));
        }).tooltip(Component.translatable(titleKey + ".tooltip"));
    }

    @Override
    public boolean hasUnsavedChanges() {
        return super.hasUnsavedChanges() || !savedDraft.equals(draft.snapshot());
    }

    @Override
    public void markAllClean() {
        super.markAllClean();
        savedDraft = draft.snapshot();
    }

    private void serverOption(UIWidget widget) {
        widget.disabledTooltip(Component.translatable("vm.config.server_managed.tooltip"))
                .activeIf(() -> !isConnectedToRemoteServer());
    }

    private boolean isConnectedToRemoteServer() {
        Minecraft client = Minecraft.getInstance();
        return client.getConnection() != null && client.isMultiplayerServer();
    }

    private boolean saveDraft() {
        items.useIntrusiveCode = draft.useIntrusiveCode;
        items.searchRadius = draft.searchRadius;
        items.BFSLimit = draft.BFSLimit;
        items.useBFS = draft.useBFS;
        items.useRadiusSearch = draft.useRadiusSearch;
        items.useRadiusSearchWhenReachBFSLimit = draft.useRadiusSearchWhenReachBFSLimit;
        items.distinguishCropMaturity = draft.distinguishCropMaturity;
        items.distinguishDyedBlockColors = draft.distinguishDyedBlockColors;
        items.distinguishDeepslateOres = draft.distinguishDeepslateOres;
        items.bridgeOneBlockGap = draft.bridgeOneBlockGap;
        if (canEditServerRuleMode()) {
            items.serverRuleMode = draft.serverRuleMode;
        }
        items.highlightBlocksMessage = draft.highlightBlocksMessage;
        items.protectTools = draft.protectTools;
        items.durabilityThreshold = draft.durabilityThreshold;
        items.protectAllDefaultValuableTools = draft.protectAllDefaultValuableTools;
        items.enableHighlights = draft.enableHighlights;
        items.red = draft.red;
        items.green = draft.green;
        items.blue = draft.blue;
        items.alpha = draft.alpha;
        items.useHoldInsteadOfToggle = draft.useHoldInsteadOfToggle;

        items.ignoredBlocks.clear();
        items.ignoredBlocks.addAll(draft.ignoredBlocks);

        items.protectedTools.clear();
        items.protectedTools.addAll(draft.protectedTools);

        items.configScreenKey = new ArrayList<>(draft.configScreenKey);

        KeyBinding.ACTIVATION_KEY.setKey(draft.activationKey);
        KeyMapping.resetMapping();
        Minecraft.getInstance().options.save();

        Config.getInstance().save();
        return true;
    }

    private void resetConfig() {
        Config.getInstance().reset();
        ConfigScreen resetScreen = new ConfigScreen(parent);
        resetScreen.showToast(Component.translatable("vm.config.screem.reset_message"));
        minecraft.setScreenAndShow(resetScreen);
    }

    private static final class DraftConfig {
        private boolean useIntrusiveCode;
        private int searchRadius;
        private int BFSLimit;
        private boolean useBFS;
        private boolean useRadiusSearch;
        private boolean useRadiusSearchWhenReachBFSLimit;
        private boolean distinguishCropMaturity;
        private boolean distinguishDyedBlockColors;
        private boolean distinguishDeepslateOres;
        private boolean bridgeOneBlockGap;
        private ServerRuleMode serverRuleMode;
        private boolean highlightBlocksMessage;
        private boolean protectTools;
        private int durabilityThreshold;
        private boolean protectAllDefaultValuableTools;
        private boolean enableHighlights;
        private int red;
        private int green;
        private int blue;
        private int alpha;
        private boolean useHoldInsteadOfToggle;
        private InputConstants.Key activationKey;
        private final List<String> configScreenKey = new ArrayList<>();
        private List<String> ignoredBlocks;
        private List<String> protectedTools;

        // EUI rebuilds its form snapshots when Minecraft returns from a child screen.
        private List<Object> snapshot() {
            return List.of(
                    useIntrusiveCode, searchRadius, BFSLimit, useBFS, useRadiusSearch,
                    useRadiusSearchWhenReachBFSLimit, distinguishCropMaturity, distinguishDyedBlockColors,
                    distinguishDeepslateOres, bridgeOneBlockGap, serverRuleMode, highlightBlocksMessage,
                    protectTools, durabilityThreshold, protectAllDefaultValuableTools,
                    enableHighlights, red, green, blue, alpha, useHoldInsteadOfToggle, activationKey,
                    new ArrayList<>(configScreenKey), new HashSet<>(ignoredBlocks), new HashSet<>(protectedTools)
            );
        }

        private static DraftConfig from(ConfigItems items) {
            DraftConfig draft = new DraftConfig();
            draft.useIntrusiveCode = items.useIntrusiveCode;
            draft.searchRadius = items.searchRadius;
            draft.BFSLimit = items.BFSLimit;
            draft.useBFS = items.useBFS;
            draft.useRadiusSearch = items.useRadiusSearch;
            draft.useRadiusSearchWhenReachBFSLimit = items.useRadiusSearchWhenReachBFSLimit;
            draft.distinguishCropMaturity = items.distinguishCropMaturity;
            draft.distinguishDyedBlockColors = items.distinguishDyedBlockColors;
            draft.distinguishDeepslateOres = items.distinguishDeepslateOres;
            draft.bridgeOneBlockGap = items.bridgeOneBlockGap;
            draft.serverRuleMode = items.serverRuleMode;
            draft.highlightBlocksMessage = items.highlightBlocksMessage;
            draft.protectTools = items.protectTools;
            draft.durabilityThreshold = items.durabilityThreshold;
            draft.protectAllDefaultValuableTools = items.protectAllDefaultValuableTools;
            draft.enableHighlights = items.enableHighlights;
            draft.red = items.red;
            draft.green = items.green;
            draft.blue = items.blue;
            draft.alpha = items.alpha;
            draft.useHoldInsteadOfToggle = items.useHoldInsteadOfToggle;
            draft.activationKey = InputConstants.getKey(KeyBinding.ACTIVATION_KEY.saveString());
            draft.configScreenKey.addAll(items.configScreenKey);
            draft.ignoredBlocks = new ArrayList<>(items.ignoredBlocks);
            draft.protectedTools = new ArrayList<>(items.protectedTools);
            return draft;
        }
    }
    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        super.extractRenderState(g);

        String euiText = "'Enchanted UI' Framework Dev (built-in)";

        g.centeredText(
                this.font,
                Component.literal(euiText),
                width - 100,
                height - 9,
                0xFF777777
        );

    }
}
