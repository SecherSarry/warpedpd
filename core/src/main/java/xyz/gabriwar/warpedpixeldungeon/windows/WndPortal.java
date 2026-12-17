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

package xyz.gabriwar.warpedpixeldungeon.windows;

import xyz.gabriwar.warpedpixeldungeon.Assets;
import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.Portals;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Hunger;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.Mob;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.npcs.PortalGate;
import xyz.gabriwar.warpedpixeldungeon.items.scrolls.ScrollOfTeleportation;
import xyz.gabriwar.warpedpixeldungeon.levels.Level;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldStructures;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.net.NetManager;
import xyz.gabriwar.warpedpixeldungeon.scenes.GameScene;
import xyz.gabriwar.warpedpixeldungeon.scenes.InterlevelScene;
import xyz.gabriwar.warpedpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

import java.util.List;

public class WndPortal extends WndOptions {

	private static final float TELEPORT_HUNGER = 150f;

	private final PortalGate portal;

	public WndPortal(PortalGate portal) {
		super(portalIcon(),
				title(portal),
				message(portal),
				options(portal));
		this.portal = portal;
	}

	private static Image portalIcon() {
		return new Image(Assets.Interfaces.PORTAL_ICON);
	}

	private static String title(PortalGate p) {
		switch (p.state) {
			case ACTIVE: return Messages.get(WndPortal.class, "title_active");
			case DEAD:   return Messages.get(WndPortal.class, "title_dead");
			case LOCKED:
			default:     return Messages.get(WndPortal.class, "title_locked");
		}
	}

	private static String message(PortalGate p) {
		switch (p.state) {
			case ACTIVE:
				List<Integer> dests = Portals.travelable(Portals.keyHere());
				if (dests.isEmpty()) {
					return Messages.get(WndPortal.class, "msg_active_no_dest");
				}
				return Messages.get(WndPortal.class, "msg_active");
			case DEAD:
				return Messages.get(WndPortal.class, "msg_dead");
			case LOCKED:
			default:
				int cost = Portals.costForDepth(Dungeon.depth);
				return Messages.get(WndPortal.class, "msg_locked", cost);
		}
	}

	private static String[] options(PortalGate p) {
		switch (p.state) {
			case ACTIVE: {
				List<Integer> dests = Portals.travelable(Portals.keyHere());
				if (dests.isEmpty()) {
					return new String[]{ Messages.get(WndPortal.class, "leave") };
				}
				String[] out = new String[dests.size() + 1];
				for (int i = 0; i < dests.size(); i++) {
					out[i] = depthLabel(dests.get(i));
				}
				out[dests.size()] = Messages.get(WndPortal.class, "leave");
				return out;
			}
			case DEAD:
				return new String[]{ Messages.get(WndPortal.class, "leave") };
			case LOCKED:
			default: {
				int cost = Portals.costForDepth(Dungeon.depth);
				boolean canAfford = Dungeon.gold >= cost;
				return new String[]{
						canAfford
								? Messages.get(WndPortal.class, "pay", cost)
								: Messages.get(WndPortal.class, "pay_no_gold", cost),
						Messages.get(WndPortal.class, "leave")
				};
			}
		}
	}

	public static String depthLabel(int key) {
		if (key == Portals.TOWN) {
			return Messages.get(xyz.gabriwar.warpedpixeldungeon.homestead.travel.Waystones.class, "town");
		}
		int depth = Portals.depthOf(key);
		if (Portals.branchOf(key) == xyz.gabriwar.warpedpixeldungeon.levels.SpiderNestLevel.SPIDER_BRANCH) {
			return Messages.get(WndPortal.class, "spider_nest", depth);
		}
		String region;
		switch ((depth - 1) / 5) {
			case 0: region = Messages.get(WndPortal.class, "region_sewers");  break;
			case 1: region = Messages.get(WndPortal.class, "region_prison");  break;
			case 2: region = Messages.get(WndPortal.class, "region_caves");   break;
			case 3: region = Messages.get(WndPortal.class, "region_city");    break;
			case 4: region = Messages.get(WndPortal.class, "region_halls");   break;
			default: region = Messages.get(WndPortal.class, "region_floor");  break;
		}
		return Messages.get(WndPortal.class, "floor_label", region, depth);
	}

	// Read state from registry rather than this.portal — these callbacks fire
	// inside WndOptions super-ctor before the instance field assignment runs.
	private static PortalGate.State currentState() {
		return Portals.getState(Portals.keyHere());
	}

	@Override
	protected boolean hasIcon(int index) {
		return currentState() == PortalGate.State.ACTIVE
				&& index < Portals.travelable(Portals.keyHere()).size();
	}

	@Override
	protected Image getIcon(int index) {
		return new Image(Assets.Interfaces.PORTAL_ICON);
	}

	@Override
	protected boolean enabled(int index) {
		if (currentState() == PortalGate.State.LOCKED && index == 0) {
			return Dungeon.gold >= Portals.costForDepth(Dungeon.depth);
		}
		return true;
	}

	@Override
	protected void onSelect(int index) {
		switch (portal.state) {
			case LOCKED: handlePay(index); break;
			case ACTIVE: handleTravel(index); break;
			default:     /* close */     break;
		}
	}

	private void handlePay(int index) {
		if (index != 0) return; // "Leave"
		// Client: route to host, which owns gold + portal state and broadcasts back.
		if (NetManager.isPlayer()) {
			NetManager.sendPlayerActionTyped("portal_pay");
			return;
		}
		int cost = Portals.costForDepth(Dungeon.depth);
		if (Dungeon.gold < cost) return;
		Dungeon.gold -= cost;
		Portals.discover(Portals.keyHere());
		portal.setState(PortalGate.State.ACTIVE);
	}

	private void handleTravel(int index) {
		List<Integer> dests = Portals.travelable(Portals.keyHere());
		if (index >= dests.size()) return; // "Leave"
		final int destDepth = dests.get(index);

		// Client: host applies hunger/starve + relocates the party. Skip the local
		// starve prompt (it'd read the host hero's hunger, not the client's).
		if (NetManager.isPlayer()) {
			doTravel(destDepth);
			return;
		}

		Hunger h = Dungeon.hero.buff(Hunger.class);
		boolean wouldStarve = h != null && (h.hunger() + TELEPORT_HUNGER >= Hunger.STARVING);
		if (wouldStarve) {
			GameScene.show(new WndOptions(
					Messages.get(WndPortal.class, "starve_title"),
					Messages.get(WndPortal.class, "starve_msg"),
					Messages.get(WndPortal.class, "starve_yes"),
					Messages.get(WndPortal.class, "starve_no")
			) {
				@Override
				protected void onSelect(int index) {
					if (index == 0) doTravel(destDepth);
				}
			});
			return;
		}
		doTravel(destDepth);
	}

	private void doTravel(int destDepth) {
		// Client: ask the host to relocate the whole party.
		if (NetManager.isPlayer()) {
			NetManager.sendPlayerActionTyped("portal_travel", destDepth);
			return;
		}
		travel(destDepth, Dungeon.hero);
	}

	// Shared host/single-player travel: applies hunger to the traveling hero, then
	// transitions the floor (whole party — depth is shared in MP).
	private static void travel(int destDepth, Hero traveler) {
		Portals.Record r = Portals.get(destDepth);
		if (r == null || r.state != PortalGate.State.ACTIVE) {
			return; // sanity
		}
		if (!tripAllowed()) return;

		Hunger h = traveler.buff(Hunger.class);
		if (h != null) h.affectHunger(-TELEPORT_HUNGER, true);

		switchTo(destDepth, r);
	}

	/** Whether a gate may carry the party off this floor, by the rule every other trip between floors
	 *  keeps (Dungeon.interfloorTeleportAllowed): not with the Amulet carried on the dungeon's floors,
	 *  nor off a sealed floor. When not it says so, as they do, before any hunger is paid. The gates
	 *  never asked, and since the shopkeepers stay through the climb (and their gates with them) a lit
	 *  one carried the hero between floors all the way up. */
	public static boolean tripAllowed() {
		if (Dungeon.interfloorTeleportAllowed()) return true;
		GLog.w(Messages.get(ScrollOfTeleportation.class, "no_tele"));
		return false;
	}

	/** Takes the whole party through to a lit gate, on the render thread (host and single player;
	 *  NetDialogs routes a remote hero's pick here too). */
	public static void switchTo(int destKey, Portals.Record r) {
		Game.runOnRenderThread(() -> leaveFor(destKey, r));
	}

	// The town's gate is on the surface, which is reached the way every trip there is: an arrival
	// on its world cell (OverworldLevel.arriveInTown), where the hero lands beside the gate and
	// the other heroes gather round him (NetManager, with no anchor). A shop's floor is entered at
	// its gate, and in MP the netHeroes land beside it instead of at the floor's entrance.
	static void leaveFor(int destKey, Portals.Record r) {
		if (destKey == Portals.TOWN) {
			NetManager.setPendingRelocationAnchor(-1);
			OverworldLevel.arriveInTown(WorldStructures.TOWN_PORTAL);
			OverworldLevel.travelToSurface();
			return;
		}
		Level.beforeTransition();
		NetManager.setPendingRelocationAnchor(r.cell);
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = Portals.depthOf(destKey);
		InterlevelScene.returnBranch = Portals.branchOf(destKey);
		InterlevelScene.returnPos = r.cell;
		Game.switchScene(InterlevelScene.class);
	}

	// --- Host-side handlers for client-routed portal actions (run on actor thread) ---

	private static PortalGate findGate() {
		if (Dungeon.level == null) return null;
		for (Mob m : Dungeon.level.mobs) {
			if (m instanceof PortalGate) return (PortalGate) m;
		}
		return null;
	}

	/** A client opened the gate UI — register discovery so it shows in travel lists. */
	public static void hostOpen(Hero h) {
		Portals.discover(Portals.keyHere());
	}

	// Anti-cheese: a routed pay/travel is only honored if the hero is standing next to
	// (or on) the gate, mirroring how the local UI only opens via adjacent interaction.
	private static boolean atGate(Hero h) {
		Portals.Record r = Portals.get(Portals.keyHere());
		if (r == null || r.cell < 0 || Dungeon.level == null) return false;
		return h.pos == r.cell || Dungeon.level.adjacent(h.pos, r.cell);
	}

	/** A client paid to activate the gate at their current (shared) depth. */
	public static void hostPay(Hero h) {
		if (!atGate(h)) return;
		int cost = Portals.costForDepth(Dungeon.depth);
		if (Dungeon.gold < cost) return;
		if (Portals.getState(Portals.keyHere()) != PortalGate.State.LOCKED) return;
		Dungeon.gold -= cost;
		Portals.discover(Portals.keyHere());
		Portals.setState(Portals.keyHere(), PortalGate.State.ACTIVE);
		// flip the live gate NPC (and its sprite) on the render thread
		final PortalGate gate = findGate();
		if (gate != null) {
			Game.runOnRenderThread(() -> gate.setState(PortalGate.State.ACTIVE));
		}
	}

	/** A client chose a travel destination — relocate the whole party. */
	public static void hostTravel(Hero h, int destDepth) {
		if (!atGate(h)) return;
		travel(destDepth, h);
	}
}