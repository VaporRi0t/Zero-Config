package net.riotzero.zero_config.demo;

import net.riotzero.zero_config.api.annotation.Category;
import net.riotzero.zero_config.api.annotation.Collapsible;
import net.riotzero.zero_config.api.annotation.ColorPicker;
import net.riotzero.zero_config.api.annotation.Exclude;
import net.riotzero.zero_config.api.annotation.Range;
import net.riotzero.zero_config.api.annotation.RequiresRestart;
import net.riotzero.zero_config.api.annotation.Slider;
import net.riotzero.zero_config.api.annotation.Tooltip;

/** Shows every annotation; saved to run/config/zero_config_demo.json. */
public class DemoConfig {
	@Tooltip("Turns the whole feature on or off.")
	public boolean enabled = true;

	@Range(min = 1, max = 64)
	public int maxCount = 16;

	@Slider
	@Range(min = 0, max = 1)
	public double volume = 0.75;

	public String greeting = "Hello!";

	public Mode mode = Mode.BALANCED;

	@Category("visuals")
	@ColorPicker
	public int highlightColor = 0x55FFAA;

	@Category("visuals")
	@Slider
	@Range(min = 0, max = 100)
	public int opacity = 80;

	@Category("advanced")
	@RequiresRestart
	public boolean experimentalRenderer = false;

	@Category("advanced")
	@Collapsible
	public Network network = new Network();

	@Exclude
	public int fileVersion = 1;

	public enum Mode {
		FAST, BALANCED, QUALITY
	}

	public static class Network {
		@Range(min = 1, max = 65535)
		public int port = 25565;

		@Range(min = 0.5, max = 60)
		public float timeoutSeconds = 10f;

		public boolean retry = true;
	}
}
