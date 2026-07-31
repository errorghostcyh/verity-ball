import { readFile } from "node:fs/promises";
import { resolve } from "node:path";

const texturePath = resolve("../examples/default-texture.png");
const texture = await readFile(texturePath);
const response = await fetch("http://127.0.0.1:4173/api/save", {
  method: "POST",
  headers: { "Content-Type": "application/json" },
  body: JSON.stringify({
    name: "接口验证球灵",
    image: `data:image/png;base64,${texture.toString("base64")}`
  })
});

const result = await response.json();
if (!response.ok || result.saved !== true) {
  throw new Error(result.error || "保存接口验证失败");
}

console.log(`保存接口验证成功：${result.characterDir}`);
