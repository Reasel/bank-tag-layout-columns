package com.banktaglayoutcolumns;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup("banktaglayoutcolumns")
public interface BankTagLayoutColumnsConfig extends Config
{
	@ConfigItem(
		keyName = "columns",
		name = "Columns",
		description = "Columns to draw bank tag layouts with (8-28). 0 detects it from the bank width, which follows"
			+ " the Bank Resizer plugin. A fixed value only helps if the bank is at least that wide."
			+ "<br>Layouts are stored as a flat order, so a layout reflows when the column count changes.",
		position = 0
	)
	@Range(max = LayoutGrid.MAX_COLUMNS)
	default int columns()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "rightAlignInventorySetups",
		name = "Right-align Inventory Setups",
		description = "Keep Inventory Setups layouts 8 columns wide on the right side of the bank instead of reflowing across all columns.",
		position = 1
	)
	default boolean rightAlignInventorySetups()
	{
		return true;
	}
}
