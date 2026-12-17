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

import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.utils.GLog;
import xyz.gabriwar.warpedpixeldungeon.actors.ClimateManager;
import xyz.gabriwar.warpedpixeldungeon.actors.TileTemperature;
import xyz.gabriwar.warpedpixeldungeon.actors.blobs.Blob;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Buff;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Drenched;
import xyz.gabriwar.warpedpixeldungeon.levels.Terrain;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.scenes.GameScene;
import xyz.gabriwar.warpedpixeldungeon.scenes.PixelScene;
import xyz.gabriwar.warpedpixeldungeon.tiles.CustomTilemap;
import xyz.gabriwar.warpedpixeldungeon.tiles.DungeonTerrainTilemap;
import xyz.gabriwar.warpedpixeldungeon.tiles.DungeonTilemap;
import xyz.gabriwar.warpedpixeldungeon.ui.RedButton;
import xyz.gabriwar.warpedpixeldungeon.ui.RenderedTextBlock;
import xyz.gabriwar.warpedpixeldungeon.ui.Window;
import com.watabou.noosa.Image;

public class WndInfoCell extends Window {
	
	private static final float GAP	= 2;
	
	private static final int WIDTH = 120;

	public static Image cellImage( int cell ){
		int tile = Dungeon.level.map[cell];
		if (Dungeon.level.water[cell]) {
			tile = Terrain.WATER;
		} else if (Dungeon.level.pit[cell]) {
			tile = Terrain.CHASM;
		}

		Image customImage = null;
		int x = cell % Dungeon.level.width();
		int y = cell / Dungeon.level.width();
		for (CustomTilemap i : Dungeon.level.customTiles){
			if ((x >= i.tileX && x < i.tileX+i.tileW) &&
					(y >= i.tileY && y < i.tileY+i.tileH)){
				if (i.image(x - i.tileX, y - i.tileY) != null) {
					customImage = i.image(x - i.tileX, y - i.tileY);
				}
			}
		}
		if (customImage == null){
			for (CustomTilemap i : Dungeon.level.customTerrain){
				if ((x >= i.tileX && x < i.tileX+i.tileW) &&
						(y >= i.tileY && y < i.tileY+i.tileH)){
					if (i.image(x - i.tileX, y - i.tileY) != null) {
						customImage = i.image(x - i.tileX, y - i.tileY);
					}
				}
			}
		}

		if (customImage != null){
			return customImage;
		} else {

			if (tile == Terrain.WATER) {
				Image water = new Image(Dungeon.level.waterTex());
				water.frame(0, 0, DungeonTilemap.SIZE, DungeonTilemap.SIZE);
				return water;
			} else {
				return DungeonTerrainTilemap.tile(cell, tile);
			}
		}
	}

	public static String cellName( int cell ){

		CustomTilemap customTile = null;
		int x = cell % Dungeon.level.width();
		int y = cell / Dungeon.level.width();
		for (CustomTilemap i : Dungeon.level.customTiles){
			if ((x >= i.tileX && x < i.tileX+i.tileW) &&
					(y >= i.tileY && y < i.tileY+i.tileH)){
				if (i.image(x - i.tileX, y - i.tileY) != null) {
					customTile = i;
				}
			}
		}
		if (customTile == null){
			for (CustomTilemap i : Dungeon.level.customTerrain){
				if ((x >= i.tileX && x < i.tileX+i.tileW) &&
						(y >= i.tileY && y < i.tileY+i.tileH)){
					if (i.image(x - i.tileX, y - i.tileY) != null) {
						customTile = i;
					}
				}
			}
		}
		if (customTile != null){
			x -= customTile.tileX;
			y -= customTile.tileY;
		}

		if (customTile != null && customTile.name(x, y) != null){
			return customTile.name(x, y);
		} else {
			String at = Dungeon.level.tileNameAt(cell);
			return at != null ? at : Dungeon.level.tileName(Dungeon.level.map[cell]);
		}
	}
	
	//the level's own words for this cell, else for its terrain
	private static String tileDesc( int cell ){
		String at = Dungeon.level.tileDescAt(cell);
		return at != null ? at : Dungeon.level.tileDesc(Dungeon.level.map[cell]);
	}

	public WndInfoCell( int cell ) {
		
		super();

		CustomTilemap customTile = null;
		int x = cell % Dungeon.level.width();
		int y = cell / Dungeon.level.width();
		for (CustomTilemap i : Dungeon.level.customTiles){
			if ((x >= i.tileX && x < i.tileX+i.tileW) &&
					(y >= i.tileY && y < i.tileY+i.tileH)){
				if (i.image(x - i.tileX, y - i.tileY) != null) {
					customTile = i;
				}
			}
		}
		if (customTile == null){
			for (CustomTilemap i : Dungeon.level.customTerrain){
				if ((x >= i.tileX && x < i.tileX+i.tileW) &&
						(y >= i.tileY && y < i.tileY+i.tileH)){
					if (i.image(x - i.tileX, y - i.tileY) != null) {
						customTile = i;
					}
				}
			}
		}
		if (customTile != null){
			x -= customTile.tileX;
			y -= customTile.tileY;
		}

		String desc = "";

		IconTitle titlebar = new IconTitle();
		titlebar.icon(cellImage(cell));
		titlebar.label(cellName(cell));

		if (customTile != null){
			String customDesc = customTile.desc(x, y);
			if (customDesc != null) {
				desc += customDesc;
			} else {
				desc += tileDesc(cell);
			}

		} else {

			desc += tileDesc(cell);
		}

		String extra = Dungeon.level.cellDescExtra(cell);
		if (extra != null){
			desc += (desc.length() > 0 ? "\n\n" : "") + extra;
		}

		//something the hero built: what it is made of, its health, whether it burns, its roof
		String built = xyz.gabriwar.warpedpixeldungeon.homestead.building.BuildInfo.cellLines(Dungeon.level, cell);
		if (built != null){
			desc += (desc.length() > 0 ? "\n\n" : "") + built;
		}
		titlebar.setRect(0, 0, WIDTH, 0);
		add(titlebar);

		RenderedTextBlock info = PixelScene.renderTextBlock(6);
		add(info);

		for (Blob blob : Dungeon.level.blobs.values()) {
			if ((Dungeon.level.heroFOV[cell] || blob.alwaysVisible)
					&& blob.volume > 0 && blob.cur[cell] > 0 && blob.tileDesc() != null) {
				if (desc.length() > 0) {
					desc += "\n\n";
				}
				desc += blob.tileDesc();
			}
		}

		{
			// --- Ambient info: once for the cell, not once per blob ---
			float tileT    = TileTemperature.tileTemp(cell);
			float feelsLike = TileTemperature.feelsLikeAt(cell);
			float wind     = ClimateManager.localWindSpeed();

			if (desc.length() > 0) desc += "\n\n";

			// Temperature
			String tempLine = Messages.get(this, "temperature")
					+ Messages.decimalFormat("#.#", tileT) + "°C";
			if (Math.abs(feelsLike - tileT) >= 1f) {
				tempLine += Messages.get(this, "feels_like",
						Messages.decimalFormat("#.#", feelsLike));
			}
			desc += tempLine;
			if (TileTemperature.nearWallTorch(cell)) {
				desc += "\n" + Messages.get(this, "wall_torch_warmth");
			}

			// Wind
			if (wind >= 3f) {
				float dir = ClimateManager.surfaceWindDir();
				String[] cardinals = {"n", "ne", "e", "se", "s", "sw", "w", "nw"};
				String cardinal = Messages.get(this, "cardinal_" + cardinals[Math.round(dir / 45f) % 8]);
				desc += "\n" + Messages.get(this, "wind",
						Messages.decimalFormat("#.#", wind), cardinal);
			}

			// Light level
			float light = ClimateManager.localAmbientLight();
			String lightDesc;
			if      (light > 0.75f) lightDesc = Messages.get(this, "light_bright");
			else if (light > 0.45f) lightDesc = Messages.get(this, "light_dim");
			else if (light > 0.15f) lightDesc = Messages.get(this, "light_dark");
			else                    lightDesc = Messages.get(this, "light_very_dark");
			desc += "\n" + Messages.get(this, "light", lightDesc);
		}
		
		//debug aid: the cell index and x,y of what was tapped
		if (com.watabou.utils.DeviceCompat.isDebug()
				|| xyz.gabriwar.warpedpixeldungeon.WPDSettings.debugUnlocked()){
			desc += (desc.length() > 0 ? "\n\n" : "")
					+ Messages.get(this, "cell",
					cell, cell % Dungeon.level.width(), cell / Dungeon.level.width());
		}

		info.text( desc.length() == 0 ? Messages.get(this, "nothing") : desc );
		info.maxWidth(WIDTH);
		info.setPos(titlebar.left(), titlebar.bottom() + 2*GAP);

		float btnY = info.bottom() + GAP;
		boolean anyButton = false;

		boolean adjacent = cell == Dungeon.hero.pos || Dungeon.level.adjacent(cell, Dungeon.hero.pos);

		if (Dungeon.level.water[cell]) {
			RedButton btnWet = new RedButton(Messages.get(this, "get_wet")) {
				@Override
				protected void onClick() {
					super.onClick();
					if (!adjacent) {
						GLog.w(Messages.get(WndInfoCell.class, "too_far_water"));
						return;
					}
					float currentDiff = TileTemperature.tileTemp(cell) - Dungeon.hero.bodyTemp;
					float before = Dungeon.hero.bodyTemp;
					Buff.affect(Dungeon.hero, Drenched.class, Drenched.DURATION);
					Dungeon.hero.bodyTemp += currentDiff * 0.20f;
					float after = Dungeon.hero.bodyTemp;
					GLog.i(Messages.get(WndInfoCell.class, "soak",
							Messages.decimalFormat("#.#", before),
							Messages.decimalFormat("#.#", after)));
					Dungeon.hero.spendAndNext(5f);
					hide();
				}
			};
			btnWet.setRect(0, btnY, WIDTH, 16);
			add(btnWet);
			btnY += 16 + GAP;
			anyButton = true;
		}

		if (Dungeon.level.map[cell] == Terrain.EMBERS) {
			RedButton btnLie = new RedButton(Messages.get(this, "warm_up")) {
				@Override
				protected void onClick() {
					super.onClick();
					if (!adjacent) {
						GLog.w(Messages.get(WndInfoCell.class, "too_far_embers"));
						return;
					}
					float emberTemp = TileTemperature.tileTemp(cell);
					float before = Dungeon.hero.bodyTemp;
					float diff = emberTemp - before;
					float gain = diff * (0.10f + com.watabou.utils.Random.Float(0.15f));
					Dungeon.hero.bodyTemp += gain;
					float after = Dungeon.hero.bodyTemp;

					if (after >= 45f) {
						GLog.w(Messages.get(WndInfoCell.class, "scorch",
								Messages.decimalFormat("#.#", before),
								Messages.decimalFormat("#.#", after)));
						Buff.affect(Dungeon.hero, xyz.gabriwar.warpedpixeldungeon.actors.buffs.Burning.class)
								.reignite(Dungeon.hero);
					} else if (gain > 0.5f) {
						GLog.i(Messages.get(WndInfoCell.class, "warm_on_embers",
								Messages.decimalFormat("#.#", before),
								Messages.decimalFormat("#.#", after)));
					} else {
						GLog.i(Messages.get(WndInfoCell.class, "barely_warm",
								Messages.decimalFormat("#.#", after)));
					}
					Dungeon.hero.spendAndNext(3f);
					hide();
				}
			};
			btnLie.setRect(0, btnY, WIDTH, 16);
			add(btnLie);
			btnY += 16 + GAP;
			anyButton = true;
		}

		resize( WIDTH, (int)(anyButton ? btnY : info.bottom()+2) );
	}
}
