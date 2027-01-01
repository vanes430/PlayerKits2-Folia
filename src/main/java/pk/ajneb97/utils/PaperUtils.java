package pk.ajneb97.utils;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.TooltipDisplay;
import org.bukkit.inventory.ItemStack;

public class PaperUtils {

    public static void setItemTooltipSplitLines(ItemStack item, boolean splitLines){
        // splitLines does not exist in the 26.1.2 API yet, so there is nothing to set.
        item.setData(
                DataComponentTypes.TOOLTIP_DISPLAY,
                TooltipDisplay.tooltipDisplay()
                        .build()
        );
    }

    public static boolean getItemTooltipSplitLines(ItemStack item) {
        TooltipDisplay tooltipDisplay = item.getData(DataComponentTypes.TOOLTIP_DISPLAY);
        return tooltipDisplay == null;
    }
}
