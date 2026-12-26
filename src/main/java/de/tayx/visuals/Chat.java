package de.tayx.visuals;

import com.google.gson.Gson;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Set;

/**
 * Chat zwischen Tayx-Nutzern ueber den oeffentlichen Dienst ntfy.sh.
 * Oeffentlich: wer die Mod hat, kann mitlesen, und Namen sind nicht geprueft.
 */
public class Chat {
	private static final String URL = "https://ntfy.sh/tayxvisuals-chat-dc39ee0378590585";
	private static final Gson GSON = new Gson();
	private static final Set<String> MUTED = ConcurrentHashMap.newKeySet();
	/** erhoeht sich bei jedem An/Aus, alte Lese-Threads hoeren dann auf */
	private static volatile int session;
	private static volatile HttpURLConnection stream;
	private static boolean running, explained;
	private static long lastSent;

	private static class Event {
		String event;
		String message;
	}

	private static class Payload {
		String n;
		String m;
	}

	public static void tick(MinecraftClient client) {
		boolean wanted = Config.on("chat") && client.player != null;
		if (wanted == running) return;
		running = wanted;
		int mine = ++session;
		if (!wanted) {
			HttpURLConnection open = stream;
			if (open != null) daemon(open::disconnect);
			return;
		}
		if (!explained) {
			explained = true;
			local("§7Write §f#hello§7 to chat with Tayx users. §f#mute name§7 hides someone.");
			local("§7Public chat via ntfy.sh: anyone with the mod can read it, names can be faked.");
		}
		daemon(() -> listen(mine));
	}

	/** true = die Nachricht gehoert der Mod und geht NICHT an den Server */
	public static boolean intercept(String text) {
		if (!text.startsWith("#")) return false;
		String body = text.substring(1).trim();
		if (body.equalsIgnoreCase("scan") && (Config.on("chat") || Config.on("border"))) {
			Scan.report(MinecraftClient.getInstance());
			return true;
		}
		if (!Config.on("chat")) return false;
		String lower = body.toLowerCase();
		if (lower.startsWith("mute ")) {
			MUTED.add(lower.substring(5).trim());
			local("§7Muted " + clean(lower.substring(5), 16));
		} else if (lower.startsWith("unmute ")) {
			MUTED.remove(lower.substring(7).trim());
			local("§7Unmuted " + clean(lower.substring(7), 16));
		} else if (!body.isEmpty()) {
			send(body);
		}
		return true;
	}

	private static void send(String body) {
		long now = System.currentTimeMillis();
		if (now - lastSent < 3000) {
			local("§cSlow down - one message every 3 seconds.");
			return;
		}
		lastSent = now;
		Payload payload = new Payload();
		payload.n = MinecraftClient.getInstance().getSession().getUsername();
		payload.m = clean(body, 200);
		byte[] data = GSON.toJson(payload).getBytes(StandardCharsets.UTF_8);
		daemon(() -> {
			try {
				HttpURLConnection c = open(URL);
				c.setRequestMethod("POST");
				c.setDoOutput(true);
				c.setReadTimeout(10000);
				c.setRequestProperty("Cache", "no");
				c.setRequestProperty("Firebase", "no");
				try (OutputStream out = c.getOutputStream()) {
					out.write(data);
				}
				int code = c.getResponseCode();
				if (code != 200) local("§cMessage not sent (" + (code == 429 ? "limit reached, try later" : "error " + code) + ").");
				c.disconnect();
			} catch (Exception e) {
				local("§cMessage not sent: no connection.");
			}
		});
	}

	private static void listen(int mine) {
		long wait = 5000;
		while (mine == session) {
			try {
				HttpURLConnection c = open(URL + "/json");
				c.setReadTimeout(100000); // der Server meldet sich etwa alle 45 s
				stream = c;
				try (BufferedReader in = new BufferedReader(new InputStreamReader(c.getInputStream(), StandardCharsets.UTF_8))) {
					String line;
					while (mine == session && (line = in.readLine()) != null) {
						wait = 5000;
						receive(line);
					}
				}
			} catch (Exception e) {
				if (mine == session) System.err.println("[Tayx Visuals] Chat connection lost: " + e);
			}
			if (mine != session) return;
			try {
				Thread.sleep(wait);
			} catch (InterruptedException e) {
				return;
			}
			wait = Math.min(wait * 2, 60000);
		}
	}

	private static void receive(String line) {
		try {
			Event event = GSON.fromJson(line, Event.class);
			if (event == null || !"message".equals(event.event) || event.message == null) return;
			Payload p = GSON.fromJson(event.message, Payload.class);
			if (p == null || p.n == null || p.m == null || !p.n.matches("[A-Za-z0-9_]{1,16}")) return;
			if (MUTED.contains(p.n.toLowerCase())) return;
			String text = clean(p.m, 200);
			if (text.isEmpty()) return;
			String role = Modules.role(p.n);
			String tag = role == null ? "" : ("OWNER".equals(role) ? "§6" : "DEV".equals(role) ? "§b" : "§a") + "[" + role + "] ";
			local(tag + "§f" + p.n + "§7: §f" + text);
		} catch (RuntimeException e) {
			// kaputte oder fremde Nachricht: ignorieren
		}
	}

	/** Farbcodes und Steuerzeichen raus, Laenge begrenzen */
	private static String clean(String text, int max) {
		String s = text.replaceAll("[§\\p{Cntrl}\\p{Cf}]", "").trim();
		return s.length() > max ? s.substring(0, max) : s;
	}

	static void local(String message) {
		MinecraftClient client = MinecraftClient.getInstance();
		client.execute(() -> {
			if (client.player != null) client.inGameHud.getChatHud().addMessage(Text.literal("§d[Tayx] §r" + message));
		});
	}

	private static HttpURLConnection open(String url) throws java.io.IOException {
		HttpURLConnection c = (HttpURLConnection) URI.create(url).toURL().openConnection();
		c.setConnectTimeout(10000);
		return c;
	}

	private static void daemon(Runnable task) {
		Thread thread = new Thread(task, "Tayx Chat");
		thread.setDaemon(true);
		thread.start();
	}
}
