package com.banktaglayoutcolumns;

/** Pure geometry for the bank item grid, matching Bank Resizer and the game's own spacing. */
final class LayoutGrid
{
	static final int START_X = 51;
	static final int RIGHT_INSET = 35;
	static final int ITEM_WIDTH = 36;
	static final int ROW_PITCH = 36;
	static final int VANILLA_COLUMNS = 8;
	static final int VANILLA_CONTAINER_WIDTH = 460;
	static final int VANILLA_PADDING = 12;
	static final int MAX_COLUMNS = 28;
	static final int SCROLL_PADDING = 8;

	private LayoutGrid()
	{
	}

	/** Columns that fit a container of this width, as Bank Resizer sizes it. */
	static int columnsForWidth(int containerWidth)
	{
		if (containerWidth <= VANILLA_CONTAINER_WIDTH)
		{
			return VANILLA_COLUMNS;
		}
		int extra = (containerWidth - VANILLA_CONTAINER_WIDTH) / (ITEM_WIDTH + VANILLA_PADDING);
		return Math.min(MAX_COLUMNS, VANILLA_COLUMNS + extra);
	}

	/** Gap between cells, derived as the game script derives it. */
	static int padding(int containerWidth, int columns)
	{
		if (columns <= 1)
		{
			return VANILLA_PADDING;
		}
		int usable = containerWidth - START_X - RIGHT_INSET;
		return Math.max(0, (usable - columns * ITEM_WIDTH) / (columns - 1));
	}

	static int x(int index, int columns, int padding)
	{
		return START_X + (index % columns) * (ITEM_WIDTH + padding);
	}

	static int rightAlignedX(int index, int columns, int padding)
	{
		int offset = Math.max(0, columns - VANILLA_COLUMNS);
		return START_X + (offset + (index % VANILLA_COLUMNS)) * (ITEM_WIDTH + padding);
	}

	static int y(int index, int columns)
	{
		return (index / columns) * ROW_PITCH;
	}

	static int scrollHeight(int lastIndex, int columns)
	{
		if (lastIndex < 0)
		{
			return 0;
		}
		return ((lastIndex / columns) + 1) * ROW_PITCH + SCROLL_PADDING;
	}
}
