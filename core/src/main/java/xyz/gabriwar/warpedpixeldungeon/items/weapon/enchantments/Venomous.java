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
 * Poison is the live one (it kept the same name all along); this was its stronger twin under
 * the very same name, so it was taken out of every pool and Weapon.restoreFromBundle drops it
 * on load, leaving the weapon unenchanted rather than carrying a dead effect.
 */
@Deprecated
public class Venomous extends Weapon.Enchantment {

	private static final ItemSprite.Glowing PURPLE = new ItemSprite.Glowing( 0x4400AA );

	@Override
	public int proc( Weapon weapon, Char attacker, Char defender, int damage ) {
		return damage;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return PURPLE;
	}
}