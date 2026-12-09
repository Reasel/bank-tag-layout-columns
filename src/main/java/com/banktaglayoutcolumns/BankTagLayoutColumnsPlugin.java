package com.banktaglayoutcolumns;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.InventoryID;
import net.runelite.api.ItemContainer;
import net.runelite.api.ScriptID;
import net.runelite.api.events.ClientTick;
import net.runelite.api.events.ScriptPostFired;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.banktags.BankTagsService;

/**
 * Companion to the built-in Bank Tags and Bank Resizer plugins. Bank Tags always draws a layout 8 items
 * wide; when a layout is open and the bank has been widened, this re-places the layout's item widgets
 * on the wider grid. Widget index is the layout position, so dragging and saving keep working.
 */
@Slf4j
@PluginDescriptor(
	name = "Bank Tag Layout Columns",
	description = "Draw Bank Tags layouts across the wider bank from Bank Resizer. Needs Bank Tags enabled.",
	tags = {"bank", "tags", "layout", "columns", "resizer"}
)
public class BankTagLayoutColumnsPlugin extends Plugin
{
	private static final int BANKMAIN_FINISHBUILDING = ScriptID.BANKMAIN_FINISHBUILDING;

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private BankTagLayoutColumnsConfig config;

	@com.google.inject.Inject(optional = true)
	private BankTagsService bankTagsService;

	@Provides
	BankTagLayoutColumnsConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(BankTagLayoutColumnsConfig.class);
	}

	@Override
	protected void shutDown()
	{
		// The game redraws the layout at 8 columns on the next bank build; ask for one now.
		clientThread.invokeLater(() ->
		{
			Widget items = client.getWidget(InterfaceID.Bankmain.ITEMS);
			if (items != null && !items.isHidden() && bankTagsService != null && bankTagsService.getActiveLayout() != null)
			{
				String tag = bankTagsService.getActiveTag();
				if (tag != null)
				{
					bankTagsService.openBankTag(tag, BankTagsService.OPTION_ALLOW_MODIFICATIONS);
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

		int padding = LayoutGrid.padding(width, columns);
		int last = -1;
		boolean moved = false;
		// children past the bank size are the tag tab buttons, not layout slots
		int count = Math.min(bank.size(), children.length);
		for (int i = 0; i < count; i++)
		{
			Widget c = children[i];
			if (c == null || c.isSelfHidden())
			{
				continue;
			}

			if (c.getItemId() > -1)
			{
				last = i;
			}

			int x = LayoutGrid.x(i, columns, padding);
			int y = LayoutGrid.y(i, columns);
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
			int scrollHeight = LayoutGrid.scrollHeight(last, columns);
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
