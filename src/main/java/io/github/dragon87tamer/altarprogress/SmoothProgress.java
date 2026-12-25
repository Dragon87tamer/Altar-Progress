package io.github.dragon87tamer.altarprogress;

/**
 * The altar only tells your game its progress about once a second, so a bar drawn straight from
 * that number would jump. This guesses the progress in between updates and glides towards it.
 */
public final class SmoothProgress
{
	private static final int MAX_GUESS_TICKS = 20;

	private Object key;
	private int lastSynced;
	private long lastSyncTime;
	private long lastFrameTime;
	private double shown;

	/**
	 * @param key       identifies this craft; when it changes the bar snaps instead of gliding
	 * @param synced    the last progress number the server sent
	 * @param rate      LP per tick
	 * @param available LP the altar can still spend; 0 means it is not moving forward
	 */
	public int update(Object key, int synced, int total, int rate, int available, long now)
	{
		boolean newCraft = !key.equals(this.key);
		if (newCraft || synced != lastSynced)
		{
			lastSynced = synced;
			lastSyncTime = now;
		}

		double ticks = Math.min(MAX_GUESS_TICKS, (now - lastSyncTime) / 50.0);
		double guess = Math.min(total, synced + Math.min(ticks * rate, available));

		if (newCraft || now - lastFrameTime > 1000)
			shown = guess;
		else
			shown += (guess - shown) * (1 - Math.exp(-(now - lastFrameTime) / 120.0));

		this.key = key;
		lastFrameTime = now;
		return (int) Math.round(shown);
	}
}
