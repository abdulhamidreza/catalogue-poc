import type { Product, ProductSourceName } from "../types.js";
import type { ProductSource } from "./ProductSource.js";

export class ResilientProductSource implements ProductSource {
  lastName: ProductSourceName = "live";

  constructor(
    private readonly live: ProductSource,
    private readonly fixture: ProductSource,
  ) {}

  get name(): ProductSourceName {
    return this.lastName;
  }

  async listProducts(): Promise<Product[]> {
    try {
      const products = await this.live.listProducts();
      this.lastName = "live";
      return products;
    } catch {
      const products = await this.fixture.listProducts();
      this.lastName = "fixture";
      return products;
    }
  }
}
