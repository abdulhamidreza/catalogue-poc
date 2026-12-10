import { readFile } from "node:fs/promises";
import path from "node:path";
import { fileURLToPath } from "node:url";
import type { Product } from "../types.js";
import type { ProductSource } from "./ProductSource.js";

const defaultPath = path.join(
  path.dirname(fileURLToPath(import.meta.url)),
  "../../data/products.json",
);

export class FixtureSource implements ProductSource {
  readonly name = "fixture" as const;

  constructor(private readonly filePath: string = defaultPath) {}

  async listProducts(): Promise<Product[]> {
    const raw = await readFile(this.filePath, "utf8");
    const parsed: unknown = JSON.parse(raw);
    if (!Array.isArray(parsed)) {
      throw new Error("Fixture catalogue is not a list");
    }
    return parsed as Product[];
  }
}
