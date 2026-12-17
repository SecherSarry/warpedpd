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

package xyz.gabriwar.warpedpixeldungeon.items.weapon.enchantments;

import xyz.gabriwar.warpedpixeldungeon.actors.Char;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.Weapon;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSprite;

/**
 * Retired enchantment: an empty shell that exists only so a save naming it can still be read.
 * It does nothing when it procs, and Weapon.restoreFromBundle drops it on load, so a weapon
 * carrying it comes back unenchanted instead of carrying a dead effect.
 */
@Deprecated
public class Slashing extends Weapon.Enchantment {

	private static final ItemSprite.Glowing GREEN = new ItemSprite.Glowing( 0xAAFF00 );

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return GREEN;
	}
}
