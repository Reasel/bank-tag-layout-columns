package com.banktaglayoutcolumns;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class BankTagLayoutColumnsPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(BankTagLayoutColumnsPlugin.class);
		RuneLite.main(args);
	}
}
