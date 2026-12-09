package com.banktaglayoutcolumns;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class LayoutGridTest
{
	@Test
	public void detectsResizerWidths()
	{
		assertEquals(8, LayoutGrid.columnsForWidth(460));
		for (int c = 8; c <= 28; c++)
		{
			assertEquals(c, LayoutGrid.columnsForWidth(460 + (c - 8) * 48));
		}
		assertEquals(28, LayoutGrid.columnsForWidth(9999));
	}

	@Test
	public void vanillaPaddingAtResizerWidths()
	{
		for (int c = 9; c <= 28; c++)
		{
			assertEquals(12, LayoutGrid.padding(460 + (c - 8) * 48, c));
		}
	}

	@Test
	public void positions()
	{
		assertEquals(51, LayoutGrid.x(0, 28, 12));
		assertEquals(51 + 27 * 48, LayoutGrid.x(27, 28, 12));
		assertEquals(51, LayoutGrid.x(28, 28, 12));
		assertEquals(36, LayoutGrid.y(28, 28));
		assertEquals(36 + 8, LayoutGrid.scrollHeight(0, 28));
		assertEquals(0, LayoutGrid.scrollHeight(-1, 28));
	}

	@Test
	public void rightAlignedPositions()
	{
		assertEquals(51 + 20 * 48, LayoutGrid.rightAlignedX(0, 28, 12));
		assertEquals(51 + 27 * 48, LayoutGrid.rightAlignedX(7, 28, 12));
		assertEquals(51 + 20 * 48, LayoutGrid.rightAlignedX(8, 28, 12));
		assertEquals(36, LayoutGrid.y(8, LayoutGrid.VANILLA_COLUMNS));
		assertEquals(2 * 36 + 8, LayoutGrid.scrollHeight(15, LayoutGrid.VANILLA_COLUMNS));
		assertEquals(51, LayoutGrid.rightAlignedX(0, 8, 12));
	}
}
