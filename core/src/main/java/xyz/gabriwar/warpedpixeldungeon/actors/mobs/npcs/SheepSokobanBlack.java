/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Sprouted Pixel Dungeon
 * Copyright (C) 2015 dachhack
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

package xyz.gabriwar.warpedpixeldungeon.actors.mobs.npcs;

import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.Actor;
import xyz.gabriwar.warpedpixeldungeon.actors.Char;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Buff;
import xyz.gabriwar.warpedpixeldungeon.effects.CellEmitter;
import xyz.gabriwar.warpedpixeldungeon.effects.Speck;
import xyz.gabriwar.warpedpixeldungeon.effects.particles.ShadowParticle;
import xyz.gabriwar.warpedpixeldungeon.levels.Terrain;
import xyz.gabriwar.warpedpixeldungeon.sprites.SokobanBlackSheepSprite;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class SheepSokobanBlack extends NPC {

	private static final String[] QUOTES = { "Baa!", "Baa?", "Baa.", "Baa..." };

	{
		spriteClass = SokobanBlackSheepSprite.class;
	}

	@Override
	protected boolean act() {
		throwItems();
		return super.act();
	}

	@Override
	public void damage( int dmg, Object src ) {
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}

	/** The farthest fleecing trap the sheep can reach in five steps, or -1 when the floor has none
	 *  that near. The reachable cells are walked out from the sheep (five steps in any of the eight
	 *  directions over passable ground, walls stop the walk), every trap among them is a candidate,
	 *  and the one farthest from the sheep wins - at random among equals. Replaces the old probe of
	 *  100 random cells over the whole floor, which on a sparse floor often found nothing at all and
	 *  left the sheep to vanish with a trap well in reach. */
	private int fleeceCell( int start ) {
		final int RANGE = 5;
		int width = Dungeon.level.width();
		int size = Dungeon.level.length();

		int[] steps = new int[size];
		java.util.Arrays.fill( steps, -1 );
		steps[start] = 0;

		java.util.ArrayDeque<Integer> open = new java.util.ArrayDeque<>();
		open.add( start );

		java.util.ArrayList<Integer> best = new java.util.ArrayList<>();
		int bestSteps = -1;

		while (!open.isEmpty()) {
			int cell = open.poll();

			if (steps[cell] > 0 && Dungeon.level.map[cell] == Terrain.FLEECING_TRAP
					&& Actor.findChar( cell ) == null) {
				if (steps[cell] > bestSteps) {
					bestSteps = steps[cell];
					best.clear();
					best.add( cell );
				} else if (steps[cell] == bestSteps) {
					best.add( cell );
				}
			}

			if (steps[cell] >= RANGE) continue;

			int cx = cell % width;
			int cy = cell / width;

			for (int dir : PathFinder.NEIGHBOURS8) {
				int next = cell + dir;
				if (next < 0 || next >= size) continue;
				//wrap-proof: a step lands on a neighbour of the cell, never on another row's end
				if (Math.abs( next % width - cx ) > 1 || Math.abs( next / width - cy ) > 1) continue;
				if (steps[next] != -1) continue;
				if (!Dungeon.level.passable[next] && !Dungeon.level.avoid[next]) continue;
				steps[next] = steps[cell] + 1;
				open.add( next );
			}
		}

		return best.isEmpty() ? -1 : best.get( Random.Int( best.size() ) );
	}

	@Override
	public boolean interact( Char c ) {
		int newPos = fleeceCell( pos );
		int curPos = pos;
		boolean moved = false;

		if (newPos == -1) {
			yell( Random.element( QUOTES ) );
			destroy();
			sprite.killAndErase();
			sprite.emitter().burst( ShadowParticle.UP, 5 );
			moved = true;
		} else {
			yell( "BAA!" );
			CellEmitter.get( pos ).start( Speck.factory( Speck.LIGHT ), 0.2f, 3 );
			//the hop has to be walked, not assigned: setting pos first left the sprite behind, so
			//the sheep vanished where it stood instead of jumping onto the trap it fleeced
			moveSprite( curPos, newPos );
			move( newPos );
			moved = true;
		}

		if (moved) {
			c.sprite.move( c.pos, curPos );
			c.move( curPos );
		}

		Dungeon.hero.spend( 1 / Dungeon.hero.speed() );
		Dungeon.hero.busy();

		return true;
	}

	@Override
	public boolean reset() {
		return true;
	}
}
