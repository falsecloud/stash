// Stash categorizer worker.
// Holds the Anthropic key as a secret. The app only ever calls this URL.
//
//   wrangler secret put ANTHROPIC_API_KEY
//   wrangler deploy
//
// POST /categorize  { "caption": "...", "url": "..." }
// -> { "category": "recipes" | "fitness" | "travel" | "fashion"
//                 | "tech" | "memes" | "ideas" | "other" }

const CATEGORIES = [
  "recipes",
  "fitness",
  "travel",
  "fashion",
  "tech",
  "memes",
  "ideas",
  "other",
];

const SYSTEM = `You sort saved social media posts and videos into one category.
Reply with exactly one lowercase word from this list and nothing else:
recipes, fitness, travel, fashion, tech, memes, ideas, other.
If you are not sure, reply other.`;

export default {
  async fetch(request, env) {
    const url = new URL(request.url);

    // Quick health check from a browser.
    if (request.method === "GET") {
      return new Response("Stash worker is up\n", { status: 200 });
    }

    if (request.method !== "POST" || !url.pathname.endsWith("/categorize")) {
      return json({ error: "not found" }, 404);
    }

    let body;
    try {
      body = await request.json();
    } catch {
      return json({ error: "bad json" }, 400);
    }

    const text = `${body.caption || ""}\n${body.url || ""}`.trim().slice(0, 2000);
    if (!text) return json({ category: "other" });

    try {
      const response = await fetch("https://api.anthropic.com/v1/messages", {
        method: "POST",
        headers: {
          "content-type": "application/json",
          "x-api-key": env.ANTHROPIC_API_KEY,
          "anthropic-version": "2023-06-01",
        },
        body: JSON.stringify({
          model: env.MODEL || "claude-haiku-5-5",
          max_tokens: 8,
          system: SYSTEM,
          messages: [{ role: "user", content: text }],
        }),
      });

      if (!response.ok) {
        return json({ category: "other", error: "upstream" }, 502);
      }

      const data = await response.json();
      const answer = (data.content?.[0]?.text || "").toLowerCase();
      const category = CATEGORIES.find((c) => answer.includes(c)) || "other";
      return json({ category });
    } catch {
      return json({ category: "other", error: "request failed" }, 502);
    }
  },
};

function json(data, status = 200) {
  return new Response(JSON.stringify(data), {
    status,
    headers: { "content-type": "application/json" },
  });
}
