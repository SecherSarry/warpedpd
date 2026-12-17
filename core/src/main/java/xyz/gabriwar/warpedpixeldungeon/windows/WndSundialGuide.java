/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package xyz.gabriwar.warpedpixeldungeon.windows;

import xyz.gabriwar.warpedpixeldungeon.Chrome;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.scenes.PixelScene;
import xyz.gabriwar.warpedpixeldungeon.ui.RedButton;
import xyz.gabriwar.warpedpixeldungeon.ui.RenderedTextBlock;
import xyz.gabriwar.warpedpixeldungeon.ui.Window;
import com.watabou.noosa.Game;

/** How to read the sundial panel, a page at a time. Opened from the almanac. */
public class WndSundialGuide extends Window {

	private static final int WIDTH_P  = 120;
	private static final int WIDTH_L  = 180;
	private static final int MARGIN   = 4;
	private static final int BTN_H    = 14;
	private static final int GAP      = 2;

	private static final int PAGE_COUNT = 6;

	private final int page;

	public WndSundialGuide() {
		this(0);
	}

	public WndSundialGuide(int startPage) {
		super(0, 0, Chrome.get(Chrome.Type.SCROLL));
		this.page = startPage;

		int width = PixelScene.landscape() ? WIDTH_L - MARGIN * 2 : WIDTH_P - MARGIN * 2;

		// Title
		RenderedTextBlock title = PixelScene.renderTextBlock(
				Messages.get(WndSundialGuide.class, "title_" + (page + 1)), 8);
		title.hardlight(Window.TITLE_COLOR);
		title.maxWidth(width);
		title.invert();
		title.setPos(MARGIN, MARGIN);
		add(title);

		// Body
		RenderedTextBlock body = PixelScene.renderTextBlock(
				Messages.get(WndSundialGuide.class, "page_" + (page + 1)), 6);
		body.maxWidth(width);
		body.invert();
		body.setPos(MARGIN, title.bottom() + GAP);
		add(body);

		// Nav buttons
		float navY = body.bottom() + GAP * 2;
		int btnW = 28;

		RedButton btnPrev = new RedButton(Messages.get(WndSundialGuide.class, "prev"), 7) {
			@Override
			protected void onClick() {
				hide();
				Game.scene().addToFront(new WndSundialGuide(page - 1));
			}
		};
		btnPrev.setSize(btnW, BTN_H);
		btnPrev.setPos(MARGIN, navY);
		btnPrev.active = page > 0;
		if (!btnPrev.active) btnPrev.alpha(0.4f);
		add(btnPrev);

		RenderedTextBlock counter = PixelScene.renderTextBlock((page + 1) + " / " + 6, 6);
		counter.invert();
		counter.setPos(MARGIN + btnW + GAP, navY + (BTN_H - counter.height()) / 2f);
		add(counter);

		RedButton btnNext = new RedButton(Messages.get(WndSundialGuide.class, "next"), 7) {
			@Override
			protected void onClick() {
				hide();
				Game.scene().addToFront(new WndSundialGuide(page + 1));
			}
		};
		btnNext.setSize(btnW, BTN_H);
		btnNext.setPos(width + MARGIN - btnW, navY);
		btnNext.active = page < PAGE_COUNT - 1;
		if (!btnNext.active) btnNext.alpha(0.4f);
		add(btnNext);

		resize(width + 2 * MARGIN, (int)(navY + BTN_H + MARGIN));
	}
}