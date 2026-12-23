package fr.dianox.hawn.modules.moderation;

import java.util.UUID;

/**
 * A line of the history of a player (since 1.8.0): a mute, a kick or a warning. Never deleted: a mute lifted or a warning
 * removed keeps its line, with who ended it.
 */
public final class Sanction {

	public enum Type { MUTE, KICK, WARN }

	// The same id in the file and in MySQL
	final String id;
	final Type type;
	final UUID player;
	final String name;
	final String reason;
	final String staff;
	final long at;
	// 0: without an end
	final long until;
	// 0: not ended by the staff
	volatile long endedAt;
	volatile String endedBy;

	Sanction(String id, Type type, UUID player, String name, String reason, String staff, long at, long until, long endedAt, String endedBy) {
		this.id = id;
		this.type = type;
		this.player = player;
		this.name = name;
		this.reason = reason;
		this.staff = staff;
		this.at = at;
		this.until = until;
		this.endedAt = endedAt;
		this.endedBy = endedBy;
	}

	/**
	 * Neither ended by the staff nor over.
	 */
	boolean active() {
		return endedAt == 0 && (until == 0 || until > System.currentTimeMillis());
	}
}
