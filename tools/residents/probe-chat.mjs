// Probe: say one ordinary player-chat line and print what the client hears back.
//
// This is a witness session, not a mind: it connects as an ordinary player, sends one chat packet
// through mineflayer's normal chat path, and exits. It proves the line traveled as Minecraft chat,
// not as an RCON/system message.
//
//   node tools/residents/probe-chat.mjs [--name Probe] [--message "Ash, what are you doing?"]
import mineflayer from "mineflayer";

const args = Object.fromEntries(
	process.argv.slice(2).reduce((pairs, arg, index, argv) => {
		if (arg.startsWith("--")) {
			const value = argv[index + 1] && !argv[index + 1].startsWith("--") ? argv[index + 1] : "true";
			pairs.push([arg.slice(2), value]);
		}
		return pairs;
	}, []),
);
const name = args.name ?? "Probe";
const message = args.message ?? "Ash, what are you doing?";
const seconds = Number(args.seconds ?? 18);
const bot = mineflayer.createBot({
	host: args.host ?? "127.0.0.1",
	port: Number(args.port ?? 25565),
	username: name,
	auth: "offline",
	version: args.version ?? "1.20.1",
});

bot.once("spawn", () => {
	console.log(`[probe] ${name} spawned; sending ordinary chat: ${message}`);
	setTimeout(() => bot.chat(message), 1000);
});
bot.on("chat", (username, text) => {
	console.log(`[probe] chat <${username}> ${text}`);
});
bot.on("message", (jsonMsg) => {
	const line = jsonMsg?.toString?.() ?? "";
	if (line.toLowerCase().includes("ash")) {
		console.log(`[probe] message ${line}`);
	}
});
bot.on("error", (error) => console.error(`[probe] error ${error.message}`));
bot.on("end", (reason) => {
	console.log(`[probe] end ${reason ?? ""}`);
	process.exit(0);
});
setTimeout(() => {
	bot.quit("probe complete");
	setTimeout(() => process.exit(0), 500);
}, seconds * 1000);
