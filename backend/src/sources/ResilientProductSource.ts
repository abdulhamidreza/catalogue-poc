import type { Product, ProductSourceName } from "../types.js";
import type { ProductSource } from "./ProductSource.js";

/**
 * Fake Store's product list takes several seconds and every image request needs it, so a live
 * answer is reused for `ttlMs` and concurrent callers share one upstream request. After that the
 * old list is still returned at once while a fresh one loads in the background.
 */
export class ResilientProductSource implements ProductSource {
  lastName: ProductSourceName = "live";
  private cached: { products: Product[]; at: number } | null = null;
  private inFlight: Promise<Product[]> | null = null;

  constructor(
    private readonly live: ProductSource,
    private readonly fixture: ProductSource,
    private readonly ttlMs = 5 * 60_000,
    private readonly now: () => number = Date.now,
  ) {}

  get name(): ProductSourceName {
    return this.lastName;
  }

  async listProducts(): Promise<Product[]> {
    const cached = this.cached;
    if (cached) {
      if (this.now() - cached.at >= this.ttlMs) {
        void this.refresh().catch(() => undefined);
      }
      this.lastName = "live";
      return cached.products;
    }
    return this.refresh();
  }

  private refresh(): Promise<Product[]> {
    this.inFlight ??= this.load().finally(() => {
      this.inFlight = null;
    });
    return this.inFlight;
  }

  private async load(): Promise<Product[]> {
    try {
      const products = await this.live.listProducts();
      this.cached = { products, at: this.now() };
      this.lastName = "live";
      return products;
    } catch (error) {
      if (this.cached) throw error;
      const products = await this.fixture.listProducts();
      this.lastName = "fixture";
      return products;
    }
  }
}
