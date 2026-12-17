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

package xyz.gabriwar.warpedpixeldungeon.items.armor.glyphs;

import xyz.gabriwar.warpedpixeldungeon.actors.Char;
import xyz.gabriwar.warpedpixeldungeon.items.armor.Armor;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSprite;

/**
 * Retired glyph: an empty shell that exists only so a save naming it can still be read.
 * It does nothing when it procs, and Armor.restoreFromBundle drops it on load, so armour
 * carrying it comes back uninscribed instead of carrying a dead effect. Its live replacement
 * is Mirroring, which now sits in the common glyph pool.
 */
@Deprecated
public class Mirrorimage extends Armor.Glyph {

    private static final ItemSprite.Glowing ORANGE = new ItemSprite.Glowing( 0xE0AD2F );

    @Override
    public int proc( Armor armor, Char attacker, Char defender, int damage ) {
        return damage;
    }

    @Override
    public ItemSprite.Glowing glowing() {
        return ORANGE;
    }
}
