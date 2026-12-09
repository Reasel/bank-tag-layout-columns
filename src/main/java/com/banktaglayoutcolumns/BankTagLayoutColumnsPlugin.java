package com.banktaglayoutcolumns;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.ItemContainer;
import net.runelite.api.ScriptID;
import net.runelite.api.events.ClientTick;
import net.runelite.api.events.ScriptPostFired;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDependency;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.banktags.BankTagsPlugin;
import net.runelite.client.plugins.banktags.BankTagsService;

/**
 * Companion to the built-in Bank Tags and Bank Resizer plugins. Bank Tags always draws a layout 8 items
 * wide; when a layout is open and the bank has been widened, this re-places the layout's item widgets
 * on the wider grid. Widget index is the layout position, so dragging and saving keep working.
 */
@Slf4j
@PluginDescriptor(
	name = "Big Bank Tag Layouts",
	description = "Draw Bank Tags layouts across the wider bank from Bank Resizer, and keep Inventory Setups layouts on the right. Needs Bank Tags enabled.",
	tags = {"bank", "tags", "layout", "columns", "resizer", "inventory", "setups"}
)
@PluginDependency(BankTagsPlugin.class)
public class BankTagLayoutColumnsPlugin extends Plugin
{
	private static final int BANKMAIN_FINISHBUILDING = ScriptID.BANKMAIN_FINISHBUILDING;
	private static final int ITEM_HEIGHT = 32;
	private static final String INVENTORY_SETUPS_TAG_PREFIX = "_invsetup_";

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private BankTagLayoutColumnsConfig config;

	@Inject
	private BankTagsService bankTagsService;

	@Provides
	BankTagLayoutColumnsConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(BankTagLayoutColumnsConfig.class);
	}

	@Override
	protected void shutDown()
	{
		reopenActiveTag();
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if ("banktaglayoutcolumns".equals(event.getGroup()))
		{
			reopenActiveTag();
		}
	}

	private static boolean isInventorySetupTag(String tag)
	{
		return tag != null && tag.startsWith(INVENTORY_SETUPS_TAG_PREFIX);
	}

	private void reopenActiveTag()
	{
		clientThread.invokeLater(() ->
		{
			Widget items = client.getWidget(InterfaceID.Bankmain.ITEMS);
			if (items != null && !items.isHidden() && bankTagsService != null && bankTagsService.getActiveLayout() != null)
			{
				String tag = bankTagsService.getActiveTag();
				if (tag != null)
				{
					int options = BankTagsService.OPTION_ALLOW_MODIFICATIONS;
					if (isInventorySetupTag(tag))
					{
						options |= BankTagsService.OPTION_HIDE_TAG_NAME;
					}
					bankTagsService.openBankTag(tag, options);
				}
			}
		});
	}

	@Subscribe
	public void onClientTick(ClientTick event)
	{
		apply();
	}

	@Subscribe
	public void onScriptPostFired(ScriptPostFired event)
	{
		int id = event.getScriptId();
		if (id == BANKMAIN_FINISHBUILDING || id == ScriptID.BANKMAIN_BUILD || id == ScriptID.BANKMAIN_SIZE_CHECK)
		{
			apply();
		}
	}

	private void apply()
	{
		if (bankTagsService == null || bankTagsService.getActiveLayout() == null)
		{
			return;
		}

		Widget items = client.getWidget(InterfaceID.Bankmain.ITEMS);
		ItemContainer bank = client.getItemContainer(InventoryID.BANK);
		if (items == null || items.isHidden() || bank == null)
		{
			return;
		}

		int width = items.getWidth();
		int columns = config.columns() > 0
			? Math.max(LayoutGrid.VANILLA_COLUMNS, config.columns())
			: LayoutGrid.columnsForWidth(width);
		if (columns <= LayoutGrid.VANILLA_COLUMNS)
		{
			return;
		}

		Widget[] children = items.getDynamicChildren();
		if (children == null)
		{
			return;
		}

		boolean rightAlign = config.rightAlignInventorySetups() && isInventorySetupTag(bankTagsService.getActiveTag());
		int padding = LayoutGrid.padding(width, columns);
		int last = -1;
		boolean moved = false;
		// children past the item slots are tab dividers/headers (< 32px tall)
		for (int i = 0; i < children.length; i++)
		{
			Widget c = children[i];
			if (c == null)
			{
				continue;
			}
			if (c.getOriginalHeight() < ITEM_HEIGHT)
			{
				break;
			}
			if (c.isSelfHidden())
			{
				continue;
			}

			if (c.getItemId() > -1)
			{
				last = i;
			}

			int x = rightAlign ? LayoutGrid.rightAlignedX(i, columns, padding) : LayoutGrid.x(i, columns, padding);
			int y = LayoutGrid.y(i, rightAlign ? LayoutGrid.VANILLA_COLUMNS : columns);
			if (c.getOriginalX() != x || c.getOriginalY() != y)
			{
				c.setOriginalX(x);
				c.setOriginalY(y);
				c.revalidate();
				moved = true;
			}
		}

		if (moved)
		{
			int scrollHeight = LayoutGrid.scrollHeight(last, rightAlign ? LayoutGrid.VANILLA_COLUMNS : columns);
			items.setScrollHeight(scrollHeight);
			items.revalidateScroll();
			clientThread.invokeLater(() -> rebuildScrollbar(scrollHeight));
		}
	}

	private void rebuildScrollbar(int scrollHeight)
	{
		Widget items = client.getWidget(InterfaceID.Bankmain.ITEMS);
		Widget scrollbar = client.getWidget(InterfaceID.Bankmain.SCROLLBAR);
		if (items == null || scrollbar == null || items.isHidden())
		{
			return;
		}

		int scrollY = Math.min(items.getScrollY(), Math.max(0, scrollHeight - items.getHeight()));
		client.runScript(ScriptID.UPDATE_SCROLLBAR, InterfaceID.Bankmain.SCROLLBAR, InterfaceID.Bankmain.ITEMS, scrollY);
	}
}
