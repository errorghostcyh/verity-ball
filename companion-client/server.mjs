import http from "node:http";
import { readFile, writeFile, mkdir } from "node:fs/promises";
import { existsSync } from "node:fs";
import { homedir, platform } from "node:os";
import { dirname, join, resolve } from "node:path";
import { fileURLToPath } from "node:url";

const currentDir = dirname(fileURLToPath(import.meta.url));
const publicDir = join(currentDir, "public");
const developmentRunDir = resolve(currentDir, "../run");

const officialMinecraftDir = () => {
  if (platform() === "darwin") return join(homedir(), "Library/Application Support/minecraft");
  if (platform() === "win32") return join(process.env.APPDATA || homedir(), ".minecraft");
  return join(homedir(), ".minecraft");
};

const defaultCharacterDir = existsSync(developmentRunDir)
  ? join(developmentRunDir, "config/verity_ball/characters/default")
  : join(officialMinecraftDir(), "config/verity_ball/characters/default");
const characterDir = process.env.VERITY_BALL_CHARACTERS_DIR
  ? resolve(process.env.VERITY_BALL_CHARACTERS_DIR)
  : defaultCharacterDir;
const port = Number(process.env.PORT || 4173);
const maxBodyBytes = 8 * 1024 * 1024;

const sendJson = (response, status, body) => {
  response.writeHead(status, { "Content-Type": "application/json; charset=utf-8" });
  response.end(JSON.stringify(body));
};

const readBody = (request) => new Promise((resolveBody, rejectBody) => {
  const chunks = [];
  let size = 0;
  request.on("data", (chunk) => {
    size += chunk.length;
    if (size > maxBodyBytes) {
      rejectBody(new Error("图片数据超过 8 MB"));
      request.destroy();
      return;
    }
    chunks.push(chunk);
  });
  request.on("end", () => resolveBody(Buffer.concat(chunks).toString("utf8")));
  request.on("error", rejectBody);
});

const server = http.createServer(async (request, response) => {
  try {
    if (request.method === "GET" && request.url === "/") {
      const html = await readFile(join(publicDir, "index.html"));
      response.writeHead(200, { "Content-Type": "text/html; charset=utf-8" });
      response.end(html);
      return;
    }

    if (request.method === "GET" && request.url === "/api/status") {
      sendJson(response, 200, { ready: true, characterDir });
      return;
    }

    if (request.method === "POST" && request.url === "/api/save") {
      const body = JSON.parse(await readBody(request));
      if (typeof body.name !== "string" || body.name.trim().length < 1 || body.name.length > 40) {
        sendJson(response, 400, { error: "球灵名称需要 1–40 个字符" });
        return;
      }
      if (typeof body.image !== "string" || !body.image.startsWith("data:image/png;base64,")) {
        sendJson(response, 400, { error: "只能保存客户端生成的 PNG 图片" });
        return;
      }

      const png = Buffer.from(body.image.slice("data:image/png;base64,".length), "base64");
      const pngSignature = "89504e470d0a1a0a";
      if (png.length < 32 || png.subarray(0, 8).toString("hex") !== pngSignature) {
        sendJson(response, 400, { error: "PNG 文件校验失败" });
        return;
      }

      await mkdir(characterDir, { recursive: true });
      await writeFile(join(characterDir, "texture.png"), png);
      await writeFile(
        join(characterDir, "manifest.json"),
        JSON.stringify({
          id: "default",
          name: body.name.trim(),
          texture: "texture.png",
          width: 1024,
          height: 512,
          updatedAt: new Date().toISOString()
        }, null, 2)
      );

      sendJson(response, 200, { saved: true, characterDir });
      return;
    }

    sendJson(response, 404, { error: "Not found" });
  } catch (error) {
    sendJson(response, 500, { error: error.message || "保存失败" });
  }
});

server.listen(port, "127.0.0.1", () => {
  console.log(`Verity Ball Studio: http://127.0.0.1:${port}`);
  console.log(`角色目录: ${characterDir}`);
});
