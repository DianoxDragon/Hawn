package fr.dianox.hawn.modules.music;

import com.cryptomorin.xseries.XMaterial;

/**
 * A song (since 1.9.0): the notes of a .nbs file, or one sound of the game or of a resource pack. Never changed once read:
 * the notes are played outside the main thread.
 */
final class Song {

	final String id;
	String name;
	String author = "";
	// The icon of the menu, null: one of the discs
	String material;
	// Only with hawn.music.song.<id>
	boolean permission;
	int seconds;

	/* the notes, in the order they are played */
	// Milliseconds from the start
	int[] at = new int[0];
	// The sound: a number of Instruments, or a number of custom, below zero
	short[] instrument = new short[0];
	float[] volume = new float[0];
	float[] pitch = new float[0];
	// From -1 (left) to 1 (right)
	float[] pan = new float[0];
	String[] custom = new String[0];
	int length;

	/* or one sound */
	String sound;
	XMaterial disc;

	Song(String id) {
		this.id = id;
	}

	String permission() {
		return "hawn.music.song." + id;
	}
}
