/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Warped Pixel Dungeon
 * Copyright (C) 2026 Gabriel Duarte Guerra (gabriwar)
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

package xyz.gabriwar.warpedpixeldungeon.scenes;

import com.watabou.noosa.Camera;
import com.watabou.noosa.NinePatch;
import com.watabou.utils.RectF;

import xyz.gabriwar.warpedpixeldungeon.Chrome;
import xyz.gabriwar.warpedpixeldungeon.WarpedPixelDungeon;
import xyz.gabriwar.warpedpixeldungeon.ui.ExitButton;
import xyz.gabriwar.warpedpixeldungeon.ui.Icons;
import xyz.gabriwar.warpedpixeldungeon.ui.RenderedTextBlock;
import xyz.gabriwar.warpedpixeldungeon.ui.TitleBackground;
import xyz.gabriwar.warpedpixeldungeon.windows.IconTitle;

/** 翻译问题页面：只保留标题和一个说明文本框。 */
public class TranslationIssueScene extends PixelScene {

	@Override
	public void create() {
		super.create();

		uiCamera.visible = false;

		int w = Camera.main.width;
		int h = Camera.main.height;
		RectF insets = getCommonInsets();

		add(new TitleBackground(w, h));

		w -= insets.left + insets.right;
		h -= insets.top + insets.bottom;

		ExitButton btnExit = new ExitButton();
		btnExit.setPos(insets.left + w - btnExit.width(), insets.top);
		add(btnExit);

		IconTitle title = new IconTitle(Icons.get(Icons.LANGS), "翻译问题");
		title.setSize(200, 0);
		title.setPos(
				insets.left + (w - title.reqWidth()) / 2f,
				insets.top + (20 - title.height()) / 2f
		);
		align(title);
		add(title);

		float boxWidth = Math.min(202, w - 16);
		float contentTop = title.bottom() + 4;
		float contentBottom = insets.top + h - 8;

		NinePatch box = Chrome.get(Chrome.Type.GREY_BUTTON_TR);
		box.x = insets.left + (w - boxWidth) / 2f;
		add(box);

		RenderedTextBlock text = PixelScene.renderTextBlock(
				"该地牢翻译版由墨意-天志和SecherSarry完成。\n\n" +
						"如果你发现翻译错误、漏译、乱码或文本显示异常，请将具体内容反馈给我们(2064650079、1368696261)。\n\n" +
						"感谢你帮助改进翻译。\n\n" +
						"QQ群号: 460655540，可以来这里讨论地牢相关问题。", 6);
		text.maxWidth((int) (boxWidth - box.marginHor()));

		float boxHeight = text.height()
				+ box.marginTop() + box.marginBottom() + 4;
		float availableHeight = Math.max(boxHeight, contentBottom - contentTop);
		box.y = contentTop + (availableHeight - boxHeight) / 2f;
		box.size(boxWidth, boxHeight);
		align(box);

		text.setPos(
				box.x + box.marginLeft(),
				box.y + box.marginTop() + 2
		);
		align(text);
		add(text);
	}

	@Override
	protected void onBackPressed() {
		WarpedPixelDungeon.switchNoFade(TitleScene.class);
	}
}
